package com.time.applauncher.myguide.presentation.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Matrix
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

sealed class FaceUploadState {
    data object Idle : FaceUploadState()
    data object Analyzing : FaceUploadState()
    data object NoFaceDetected : FaceUploadState()
    data object DuplicateImage : FaceUploadState()
    data object Uploading : FaceUploadState()
    data class Success(val downloadUrl: String) : FaceUploadState()
    data class Error(val message: String) : FaceUploadState()
}

@HiltViewModel
class FaceDetectionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val storage = FirebaseStorage.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _uploadState = MutableStateFlow<FaceUploadState>(FaceUploadState.Idle)
    val uploadState: StateFlow<FaceUploadState> = _uploadState

    private val _faceDetectedLive = MutableStateFlow(false)
    val faceDetectedLive: StateFlow<Boolean> = _faceDetectedLive

    /** Called by the camera analyzer on every preview frame */
    fun onLiveFaceResult(detected: Boolean) {
        _faceDetectedLive.value = detected
    }

    /**
     * Full pipeline:
     * 1. ML Kit face detection on captured bitmap
     * 2. Average-hash (aHash) computation
     * 3. Hamming-distance duplicate check against last 10 uploaded hashes (stored in Firestore)
     * 4. JPEG compression at 80 % quality
     * 5. Upload to Firebase Storage → faces/{uid}/{timestamp}.jpg
     * 6. Persist updated hash list in Firestore
     */
    fun processAndUpload(bitmap: Bitmap, rotationDegrees: Int = 0) {
        val userId = auth.currentUser?.uid ?: run {
            _uploadState.value = FaceUploadState.Error("User not logged in.")
            return
        }

        _uploadState.value = FaceUploadState.Analyzing

        viewModelScope.launch {
            try {
                val normalized = rotateBitmap(bitmap, rotationDegrees)

                // Step 1 – face detection (bitmap is already rotated, so pass 0)
                val hasFace = detectFace(normalized, 0)
                if (!hasFace) {
                    _uploadState.value = FaceUploadState.NoFaceDetected
                    return@launch
                }

                // Step 2 – perceptual hash
                val currentHash = computeAHash(normalized)

                // Step 3 – duplicate check
                val previousHashes = fetchPreviousHashes(userId)
                val isDuplicate = previousHashes.any { prev ->
                    hammingDistance(currentHash, prev) < DUPLICATE_THRESHOLD
                }
                if (isDuplicate) {
                    _uploadState.value = FaceUploadState.DuplicateImage
                    return@launch
                }

                // Step 4 – compress
                _uploadState.value = FaceUploadState.Uploading
                val bytes = compressBitmap(normalized, quality = 80)

                // Step 5 – upload to Storage
                val fileName = "face_${System.currentTimeMillis()}.jpg"
                val ref = storage.reference.child("faces/$userId/$fileName")
                ref.putBytes(bytes).await()
                val downloadUrl = ref.downloadUrl.await().toString()

                // Step 6 – save hash in Firestore
                saveHash(userId, currentHash, downloadUrl, previousHashes)

                _uploadState.value = FaceUploadState.Success(downloadUrl)
            } catch (e: Exception) {
                _uploadState.value = FaceUploadState.Error(e.message ?: "Upload failed.")
            }
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private suspend fun detectFace(bitmap: Bitmap, rotationDegrees: Int): Boolean =
        suspendCoroutine { cont ->
            val image = InputImage.fromBitmap(bitmap, rotationDegrees)
            val options = FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setMinFaceSize(0.1f)
                .build()
            FaceDetection.getClient(options).process(image)
                .addOnSuccessListener { faces -> cont.resume(faces.isNotEmpty()) }
                .addOnFailureListener { e -> cont.resumeWithException(e) }
        }

    /**
     * Average Hash (aHash):
     * • Resize to 8×8 greyscale
     * • Each bit = 1 if pixel ≥ mean, else 0
     * • Result: 64-bit Long
     */
    private fun computeAHash(bitmap: Bitmap): Long {
        val small = Bitmap.createScaledBitmap(bitmap, 8, 8, true)
        val pixels = LongArray(64) { i ->
            val c = small.getPixel(i % 8, i / 8)
            (Color.red(c) * 299L + Color.green(c) * 587L + Color.blue(c) * 114L) / 1000L
        }
        small.recycle()
        val avg = pixels.average()
        var hash = 0L
        pixels.forEachIndexed { i, v -> if (v >= avg) hash = hash or (1L shl i) }
        return hash
    }

    /** Number of differing bits between two hashes */
    private fun hammingDistance(a: Long, b: Long): Int =
        java.lang.Long.bitCount(a xor b)

    private fun compressBitmap(bitmap: Bitmap, quality: Int): ByteArray =
        ByteArrayOutputStream().also { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }.toByteArray()

    private fun rotateBitmap(bitmap: Bitmap, degrees: Int): Bitmap {
        if (degrees == 0) return bitmap
        val matrix = Matrix().apply { postRotate(degrees.toFloat()) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private suspend fun fetchPreviousHashes(userId: String): List<Long> =
        try {
            val doc = firestore
                .collection("users").document(userId)
                .collection("face_proof").document("data")
                .get().await()
            @Suppress("UNCHECKED_CAST")
            (doc.get("hashes") as? List<Long>) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

    private suspend fun saveHash(
        userId: String,
        hash: Long,
        downloadUrl: String,
        previous: List<Long>,
    ) {
        val updated = (previous + hash).takeLast(MAX_STORED_HASHES)
        firestore
            .collection("users").document(userId)
            .collection("face_proof").document("data")
            .set(
                mapOf(
                    "hashes" to updated,
                    "latestUrl" to downloadUrl,
                    "lastUpdated" to System.currentTimeMillis(),
                )
            ).await()
    }

    fun resetState() {
        _uploadState.value = FaceUploadState.Idle
    }

    companion object {
        /** Hamming distance below which two images are considered duplicates (out of 64 bits) */
        private const val DUPLICATE_THRESHOLD = 10
        /** Maximum number of hashes retained per user */
        private const val MAX_STORED_HASHES = 10
    }
}
