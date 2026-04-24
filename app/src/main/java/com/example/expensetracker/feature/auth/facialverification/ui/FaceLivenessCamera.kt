package com.example.expensetracker.feature.auth.facialverification.ui

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.expensetracker.feature.auth.facialverification.data.LivenessFrameResult
import com.example.expensetracker.ui.theme.Ink
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.io.ByteArrayOutputStream
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

@Composable
fun FaceLivenessCamera(
    isActive: Boolean,
    onFrameAnalyzed: (LivenessFrameResult) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    val detector = remember { createFaceDetector() }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    DisposableEffect(isActive, lifecycleOwner) {
        if (!isActive) {
            onDispose { }
        } else {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            val mainExecutor = ContextCompat.getMainExecutor(context)
            val analyzer = MlKitFaceAnalyzer(
                detector = detector,
                onFrameAnalyzed = onFrameAnalyzed,
                onError = onError
            )

            val listener = Runnable {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also { preview ->
                        preview.surfaceProvider = previewView.surfaceProvider
                    }
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analysis ->
                            analysis.setAnalyzer(cameraExecutor, analyzer)
                        }

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_FRONT_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (error: Throwable) {
                    onError(error.message ?: "Could not start the front camera")
                }
            }

            cameraProviderFuture.addListener(listener, mainExecutor)

            onDispose {
                runCatching {
                    cameraProviderFuture.get().unbindAll()
                }
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            detector.close()
            cameraExecutor.shutdown()
        }
    }

    if (isActive) {
        AndroidView(
            factory = { previewView },
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier
                .background(androidx.compose.ui.graphics.Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Videocam,
                contentDescription = null,
                tint = Ink.copy(alpha = 0.18f),
                modifier = Modifier.size(54.dp)
            )
        }
    }
}

private class MlKitFaceAnalyzer(
    private val detector: FaceDetector,
    private val onFrameAnalyzed: (LivenessFrameResult) -> Unit,
    private val onError: (String) -> Unit
) : ImageAnalysis.Analyzer {
    private val isProcessing = AtomicBoolean(false)

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        if (!isProcessing.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            isProcessing.set(false)
            imageProxy.close()
            return
        }

        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        val inputImage = InputImage.fromMediaImage(mediaImage, rotationDegrees)
        val sourceBitmap = imageProxy.toBitmap(rotationDegrees)

        detector.process(inputImage)
            .addOnSuccessListener { faces ->
                if (faces.isEmpty()) {
                    onFrameAnalyzed(LivenessFrameResult(faceCount = 0))
                    return@addOnSuccessListener
                }

                val face = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }
                if (face == null) {
                    onFrameAnalyzed(LivenessFrameResult(faceCount = 0))
                    return@addOnSuccessListener
                }

                val frameWidth = sourceBitmap?.width ?: imageProxy.width
                val frameHeight = sourceBitmap?.height ?: imageProxy.height

                onFrameAnalyzed(
                    LivenessFrameResult(
                        faceCount = faces.size,
                        // Mirror yaw for the front camera so UI prompts match user movement.
                        yaw = -face.headEulerAngleY,
                        pitch = face.headEulerAngleX,
                        smileProbability = face.smilingProbability,
                        leftEyeOpenProbability = face.leftEyeOpenProbability,
                        rightEyeOpenProbability = face.rightEyeOpenProbability,
                        isFaceCentered = isFaceCentered(face.boundingBox, frameWidth, frameHeight),
                        isFaceLargeEnough = isFaceLargeEnough(face.boundingBox, frameWidth),
                        faceBitmap = sourceBitmap?.let { cropFace(it, face.boundingBox) }
                    )
                )
            }
            .addOnFailureListener { error ->
                onError(error.message ?: "Face detection failed")
            }
            .addOnCompleteListener {
                isProcessing.set(false)
                imageProxy.close()
            }
    }
}

private fun createFaceDetector(): FaceDetector {
    val options = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .enableTracking()
        .build()

    return FaceDetection.getClient(options)
}

private fun isFaceCentered(faceBounds: Rect, frameWidth: Int, frameHeight: Int): Boolean {
    val centerX = faceBounds.exactCenterX()
    val centerY = faceBounds.exactCenterY()
    val targetX = frameWidth / 2f
    val targetY = frameHeight / 2f

    return abs(centerX - targetX) <= frameWidth * 0.18f &&
        abs(centerY - targetY) <= frameHeight * 0.18f
}

private fun isFaceLargeEnough(faceBounds: Rect, frameWidth: Int): Boolean {
    return faceBounds.width() >= frameWidth * 0.24f
}

private fun cropFace(bitmap: Bitmap, bounds: Rect): Bitmap? {
    val safeBounds = Rect(
        bounds.left.coerceAtLeast(0),
        bounds.top.coerceAtLeast(0),
        bounds.right.coerceAtMost(bitmap.width),
        bounds.bottom.coerceAtMost(bitmap.height)
    )

    if (safeBounds.width() <= 0 || safeBounds.height() <= 0) {
        return null
    }

    return Bitmap.createBitmap(
        bitmap,
        safeBounds.left,
        safeBounds.top,
        safeBounds.width(),
        safeBounds.height()
    )
}

private fun ImageProxy.toBitmap(rotationDegrees: Int): Bitmap? {
    val nv21 = yuv420888ToNv21(this)
    val yuvImage = YuvImage(nv21, ImageFormat.NV21, width, height, null)
    val outputStream = ByteArrayOutputStream()
    yuvImage.compressToJpeg(Rect(0, 0, width, height), 90, outputStream)
    val jpegBytes = outputStream.toByteArray()
    val bitmap = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size) ?: return null

    if (rotationDegrees == 0) {
        return bitmap
    }

    val matrix = Matrix().apply {
        postRotate(rotationDegrees.toFloat())
    }
    return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
}

private fun yuv420888ToNv21(image: ImageProxy): ByteArray {
    val yBuffer = image.planes[0].buffer
    val uBuffer = image.planes[1].buffer
    val vBuffer = image.planes[2].buffer

    val ySize = yBuffer.remaining()
    val uSize = uBuffer.remaining()
    val vSize = vBuffer.remaining()

    val nv21 = ByteArray(ySize + uSize + vSize)
    yBuffer.get(nv21, 0, ySize)
    vBuffer.get(nv21, ySize, vSize)
    uBuffer.get(nv21, ySize + vSize, uSize)
    return nv21
}
