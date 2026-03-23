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
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

// ── State ─────────────────────────────────────────────────────────────────────
data class CameraUiState(
    val uploadStatus: UploadStatus = UploadStatus.Idle,
    val faceDetectedLive: Boolean = false,
)

sealed class UploadStatus {
    data object Idle : UploadStatus()
    data object Analyzing : UploadStatus()
    data object NoFaceDetected : UploadStatus()
    data object DuplicateImage : UploadStatus()
    data object Uploading : UploadStatus()
    data class Success(val downloadUrl: String) : UploadStatus()
    data class Error(val message: String) : UploadStatus()
}

// ── Intent ────────────────────────────────────────────────────────────────────
sealed class CameraIntent {
    data class LiveFaceResult(val detected: Boolean) : CameraIntent()
    data class ProcessAndUpload(val bitmap: Bitmap, val rotationDegrees: Int = 0) : CameraIntent()
    data class CaptureError(val message: String) : CameraIntent()
    data object Reset : CameraIntent()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────
@HiltViewModel
class FaceDetectionViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val storage  = FirebaseStorage.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val auth      = FirebaseAuth.getInstance()

    // Single shared detector – created once, closed in onCleared()
    private val faceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setMinFaceSize(0.1f)
            .build()
    )

    private val _state = MutableStateFlow(CameraUiState())
    val state: StateFlow<CameraUiState> = _state.asStateFlow()

    fun onIntent(intent: CameraIntent) {
        when (intent) {
            is CameraIntent.LiveFaceResult  -> _state.update { it.copy(faceDetectedLive = intent.detected) }
            is CameraIntent.ProcessAndUpload -> processAndUpload(intent.bitmap, intent.rotationDegrees)
            is CameraIntent.CaptureError    -> _state.update { it.copy(uploadStatus = UploadStatus.Error(intent.message)) }
            is CameraIntent.Reset           -> _state.update { it.copy(uploadStatus = UploadStatus.Idle) }
        }
    }

    /**
     * Full pipeline:
     * 1. ML Kit face detection on captured bitmap
     * 2. Average-hash (aHash) computation
     * 3. Hamming-distance duplicate check against last 10 uploaded hashes (Firestore)
     * 4. JPEG compression at 80 % quality
     * 5. Upload to Firebase Storage → faces/{uid}/{timestamp}.jpg
     * 6. Persist updated hash list in Firestore
     */
    private fun processAndUpload(bitmap: Bitmap, rotationDegrees: Int) {
        val userId = auth.currentUser?.uid ?: run {
            _state.update { it.copy(uploadStatus = UploadStatus.Error("User not logged in.")) }
            return
        }

        _state.update { it.copy(uploadStatus = UploadStatus.Analyzing) }

        viewModelScope.launch {
            try {
                val normalized = rotateBitmap(bitmap, rotationDegrees)

                // Step 1 – face detection
                val hasFace = detectFace(normalized)
                if (!hasFace) {
                    _state.update { it.copy(uploadStatus = UploadStatus.NoFaceDetected) }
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
                    _state.update { it.copy(uploadStatus = UploadStatus.DuplicateImage) }
                    return@launch
                }

                // Step 4 – compress
                _state.update { it.copy(uploadStatus = UploadStatus.Uploading) }
                val bytes = compressBitmap(normalized, quality = 80)
                if (bytes.isEmpty()) {
                    _state.update { it.copy(uploadStatus = UploadStatus.Error("Image compression failed.")) }
                    return@launch
                }

                // Step 5 – upload to Storage
                val fileName = "face_${System.currentTimeMillis()}.jpg"
                val ref      = storage.reference.child("faces/$userId/$fileName")
                val snapshot = ref.putBytes(bytes).await()

                if (snapshot.bytesTransferred == 0L) {
                    _state.update {
                        it.copy(
                            uploadStatus = UploadStatus.Error(
                                "Upload completed but no bytes were transferred. " +
                                "Check Firebase Storage rules and bucket configuration."
                            )
                        )
                    }
                    return@launch
                }

                val downloadUrl = ref.downloadUrl.await().toString()

                // Step 6 – save hash in Firestore
                saveHash(userId, currentHash, downloadUrl, previousHashes)

                _state.update { it.copy(uploadStatus = UploadStatus.Success(downloadUrl)) }
            } catch (e: Exception) {
                _state.update { it.copy(uploadStatus = UploadStatus.Error(e.message ?: "Upload failed.")) }
            }
        }
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private suspend fun detectFace(bitmap: Bitmap): Boolean =
        suspendCoroutine { cont ->
            val image = InputImage.fromBitmap(bitmap, 0)
            faceDetector.process(image)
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
            val rawList = doc.get("hashes") as? List<*>
            rawList?.mapNotNull { (it as? Number)?.toLong() } ?: emptyList()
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
                    "hashes"      to updated,
                    "latestUrl"   to downloadUrl,
                    "lastUpdated" to System.currentTimeMillis(),
                )
            ).await()
    }

    override fun onCleared() {
        super.onCleared()
        faceDetector.close()
    }

    companion object {
        private const val DUPLICATE_THRESHOLD = 10
        private const val MAX_STORED_HASHES   = 10
    }
}
