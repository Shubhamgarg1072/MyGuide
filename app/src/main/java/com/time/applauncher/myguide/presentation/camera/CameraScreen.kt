package com.time.applauncher.myguide.presentation.camera

import android.Manifest
import android.graphics.Bitmap
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.time.applauncher.myguide.ui.theme.LocalDimens
import java.util.concurrent.Executors
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraScreen(
    onBack: () -> Unit,
    viewModel: FaceDetectionViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val dimens = LocalDimens.current

    val uploadState by viewModel.uploadState.collectAsStateWithLifecycle()
    val faceDetectedLive by viewModel.faceDetectedLive.collectAsStateWithLifecycle()

    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    LaunchedEffect(Unit) {
        if (!cameraPermission.status.isGranted) cameraPermission.launchPermissionRequest()
    }

    // CameraX use cases
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // PreviewView created once and reused by AndroidView
    val previewView = remember { PreviewView(context) }

    // Dedicated detector for the live preview overlay (separate from ViewModel's detector)
    val previewFaceDetector = remember {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setMinFaceSize(0.15f)
                .build()
        )
    }

    // Live face bounding boxes for the overlay
    var detectedFaces by remember { mutableStateOf<List<Face>>(emptyList()) }
    var imageWidth by remember { mutableIntStateOf(1) }
    var imageHeight by remember { mutableIntStateOf(1) }

    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            previewFaceDetector.close()
            viewModel.resetState()
        }
    }

    // Bind camera use cases using the suspend API – no ListenableFuture on the call site
    LaunchedEffect(cameraPermission.status.isGranted, lifecycleOwner) {
        if (!cameraPermission.status.isGranted) return@LaunchedEffect

        val mainExecutor = ContextCompat.getMainExecutor(context)

        val analyzer = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { analysis ->
                analysis.setAnalyzer(cameraExecutor) { proxy ->
                    val mediaImage = proxy.image
                    if (mediaImage != null) {
                        val w = proxy.width
                        val h = proxy.height
                        val input = InputImage.fromMediaImage(
                            mediaImage,
                            proxy.imageInfo.rotationDegrees,
                        )
                        previewFaceDetector.process(input)
                            .addOnSuccessListener(mainExecutor) { faces ->
                                imageWidth = w
                                imageHeight = h
                                detectedFaces = faces
                                viewModel.onLiveFaceResult(faces.isNotEmpty())
                            }
                            .addOnCompleteListener { proxy.close() }
                    } else {
                        proxy.close()
                    }
                }
            }

        val preview = Preview.Builder().build()
        preview.setSurfaceProvider(previewView.surfaceProvider)

        val provider = suspendCancellableCoroutine<ProcessCameraProvider> { cont ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                { cont.resume(future.get()) },
                ContextCompat.getMainExecutor(context),
            )
        }
        try {
            provider.unbindAll()
            provider.bindToLifecycle(
                lifecycleOwner,
                CameraSelector.DEFAULT_FRONT_CAMERA,
                preview,
                imageCapture,
                analyzer,
            )
        } catch (_: Exception) { /* camera unavailable */ }
    }

    if (!cameraPermission.status.isGranted) {
        PermissionDeniedContent(
            onBack = onBack,
            onRequest = { cameraPermission.launchPermissionRequest() },
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        // ── Camera Preview ────────────────────────────────────────────────
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize(),
        )

        // ── Face bounding-box overlay ────────────────────────────────────
        if (detectedFaces.isNotEmpty() &&
            uploadState == FaceUploadState.Idle
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val scaleX = size.width / imageWidth.toFloat()
                val scaleY = size.height / imageHeight.toFloat()
                detectedFaces.forEach { face ->
                    val box = face.boundingBox
                    // Mirror X because front camera preview is mirrored
                    val left = size.width - box.right * scaleX
                    val top = box.top * scaleY
                    val w = box.width() * scaleX
                    val h = box.height() * scaleY
                    // Outer glow
                    drawRect(
                        color = Color(0xFF00E5FF).copy(alpha = 0.25f),
                        topLeft = Offset(left - 4.dp.toPx(), top - 4.dp.toPx()),
                        size = Size(w + 8.dp.toPx(), h + 8.dp.toPx()),
                        style = Stroke(width = 6.dp.toPx()),
                    )
                    // Main rect
                    drawRect(
                        color = Color(0xFF00E5FF),
                        topLeft = Offset(left, top),
                        size = Size(w, h),
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                    // Corner accents
                    val corner = minOf(w, h) * 0.18f
                    val accentColor = Color.White
                    // top-left
                    drawLine(accentColor, Offset(left, top), Offset(left + corner, top), strokeWidth = 4.dp.toPx())
                    drawLine(accentColor, Offset(left, top), Offset(left, top + corner), strokeWidth = 4.dp.toPx())
                    // top-right
                    drawLine(accentColor, Offset(left + w, top), Offset(left + w - corner, top), strokeWidth = 4.dp.toPx())
                    drawLine(accentColor, Offset(left + w, top), Offset(left + w, top + corner), strokeWidth = 4.dp.toPx())
                    // bottom-left
                    drawLine(accentColor, Offset(left, top + h), Offset(left + corner, top + h), strokeWidth = 4.dp.toPx())
                    drawLine(accentColor, Offset(left, top + h), Offset(left, top + h - corner), strokeWidth = 4.dp.toPx())
                    // bottom-right
                    drawLine(accentColor, Offset(left + w, top + h), Offset(left + w - corner, top + h), strokeWidth = 4.dp.toPx())
                    drawLine(accentColor, Offset(left + w, top + h), Offset(left + w, top + h - corner), strokeWidth = 4.dp.toPx())
                }
            }
        }

        // ── Top bar ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = dimens.spaceMd, vertical = dimens.spaceSm),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                )
            }
            Text(
                text = "Daily Proof",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        // ── Live face status badge ────────────────────────────────────────
        if (uploadState == FaceUploadState.Idle || uploadState == FaceUploadState.NoFaceDetected) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 56.dp, end = dimens.spaceMd),
                shape = MaterialTheme.shapes.extraSmall,
                color = if (faceDetectedLive) Color(0xFF00C853).copy(alpha = 0.88f)
                        else Color(0xFFD50000).copy(alpha = 0.88f),
            ) {
                Text(
                    text = if (faceDetectedLive) "Face Detected ✓" else "No Face",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                )
            }
        }

        // ── Bottom controls ───────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            when (val state = uploadState) {
                is FaceUploadState.Idle,
                is FaceUploadState.NoFaceDetected,
                is FaceUploadState.DuplicateImage,
                -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (state is FaceUploadState.NoFaceDetected) {
                            StatusLabel(
                                text = "No face detected — position your face in the frame",
                                color = Color(0xFFFFD600),
                            )
                            Spacer(modifier = Modifier.height(dimens.spaceLg))
                        }
                        if (state is FaceUploadState.DuplicateImage) {
                            StatusLabel(
                                text = "Too similar to a previous upload — try a different pose or expression",
                                color = Color(0xFFFFD600),
                            )
                            Spacer(modifier = Modifier.height(dimens.spaceLg))
                        }
                        CaptureButton(
                            enabled = faceDetectedLive,
                            onClick = {
                                captureImage(
                                    imageCapture = imageCapture,
                                    executor = cameraExecutor,
                                    onError = { viewModel.onCaptureError(it) },
                                    onResult = { bitmap, rotation ->
                                        viewModel.processAndUpload(bitmap, rotation)
                                    },
                                )
                            },
                        )
                    }
                }

                is FaceUploadState.Analyzing,
                is FaceUploadState.Uploading,
                -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(modifier = Modifier.height(dimens.spaceSm))
                        Text(
                            text = if (state is FaceUploadState.Analyzing) "Detecting face…"
                                   else "Compressing & uploading…",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }

                is FaceUploadState.Success -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF00C853),
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(modifier = Modifier.height(dimens.spaceSm))
                        Text(
                            text = "Proof uploaded! +50 XP",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Spacer(modifier = Modifier.height(dimens.spaceLg))
                        Button(onClick = onBack) { Text("Done") }
                    }
                }

                is FaceUploadState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        StatusLabel(text = state.message, color = Color(0xFFFF5252))
                        Spacer(modifier = Modifier.height(dimens.spaceMd))
                        Button(onClick = { viewModel.resetState() }) { Text("Retry") }
                    }
                }
            }
        }
    }
}

// ── Private composables ───────────────────────────────────────────────────────

@Composable
private fun CaptureButton(enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(76.dp)
            .background(
                color = if (enabled) Color.White else Color.Gray,
                shape = CircleShape,
            ),
    ) {
        Icon(
            imageVector = Icons.Default.CameraAlt,
            contentDescription = "Capture",
            tint = if (enabled) Color.Black else Color.DarkGray,
            modifier = Modifier.size(36.dp),
        )
    }
}

@Composable
private fun StatusLabel(text: String, color: Color) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = Color.Black.copy(alpha = 0.55f),
        modifier = Modifier.padding(horizontal = 24.dp),
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun PermissionDeniedContent(onBack: () -> Unit, onRequest: () -> Unit) {
    val dimens = LocalDimens.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(dimens.screenPadding),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Camera permission is required to capture your daily proof.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(dimens.space2Xl))
            Button(onClick = onRequest, modifier = Modifier.fillMaxWidth()) {
                Text("Grant Permission")
            }
            Spacer(modifier = Modifier.height(dimens.spaceLg))
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Go Back")
            }
        }
    }
}

// ── Capture helper ────────────────────────────────────────────────────────────

private fun captureImage(
    imageCapture: ImageCapture,
    executor: java.util.concurrent.Executor,
    onError: (String) -> Unit,
    onResult: (bitmap: Bitmap, rotationDegrees: Int) -> Unit,
) {
    imageCapture.takePicture(
        executor,
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = image.toBitmap()
                val rotation = image.imageInfo.rotationDegrees
                image.close()
                onResult(bitmap, rotation)
            }

            override fun onError(exception: ImageCaptureException) {
                onError(exception.message ?: "Image capture failed (code ${exception.imageCaptureError})")
            }
        },
    )
}
