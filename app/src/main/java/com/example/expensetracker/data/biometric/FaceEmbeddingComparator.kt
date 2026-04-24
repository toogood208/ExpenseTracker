package com.example.expensetracker.data.biometric

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PointF
import androidx.core.graphics.scale
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceContour
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.android.gms.tasks.Tasks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel
import java.io.FileInputStream
import kotlin.math.atan2
import kotlin.math.pow
import kotlin.math.sqrt

class FaceEmbeddingComparator(
    private val context: Context
) {
    private val faceDetector: FaceDetector by lazy {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
                .setContourMode(FaceDetectorOptions.CONTOUR_MODE_ALL)
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
                .build()
        )
    }

    private val interpreters = mutableMapOf<FaceModelType, Interpreter>()

    fun isAvailable(): Boolean = availableModels().isNotEmpty()

    fun availableModels(): List<FaceModelType> {
        return FaceModelType.entries.filter { model ->
            model.assetCandidates.any(::assetExists)
        }
    }

    suspend fun compare(
        referenceBitmap: Bitmap,
        candidateBitmap: Bitmap
    ): FaceComparisonResult<AggregateFaceComparison> {
        return withContext(Dispatchers.Default) {
            val models = availableModels()
            if (models.isEmpty()) {
                return@withContext FaceComparisonResult.Failure(
                    "Add at least one face model to app/src/main/assets or app/src/main/assets/models"
                )
            }

            try {
                val qualityReference = analyzeFaceQuality(referenceBitmap)
                val qualityCandidate = analyzeFaceQuality(candidateBitmap)

                val results = models.map { model ->
                    compareWithModel(
                        model = model,
                        referenceBitmap = referenceBitmap,
                        candidateBitmap = candidateBitmap,
                        referenceQuality = qualityReference,
                        candidateQuality = qualityCandidate
                    )
                }

                val averageScore = results.map { it.score }.average().toFloat()
                val averageConfidence = results.map { it.confidence }.average().toFloat()

                FaceComparisonResult.Success(
                    AggregateFaceComparison(
                        averageScore = averageScore,
                        averageConfidence = averageConfidence,
                        results = results
                    )
                )
            } catch (error: Throwable) {
                FaceComparisonResult.Failure(error.message ?: "Face comparison failed")
            }
        }
    }

    fun close() {
        interpreters.values.forEach { interpreter ->
            runCatching { interpreter.close() }
        }
        interpreters.clear()
        runCatching { faceDetector.close() }
    }

    private suspend fun compareWithModel(
        model: FaceModelType,
        referenceBitmap: Bitmap,
        candidateBitmap: Bitmap,
        referenceQuality: FaceQualityMetrics,
        candidateQuality: FaceQualityMetrics
    ): EnhancedComparisonResult {
        val interpreter = interpreterFor(model)
        val referenceEmbedding = embeddingFor(referenceBitmap, interpreter)
        val candidateEmbedding = embeddingFor(candidateBitmap, interpreter)

        val cosine = cosineSimilarity(referenceEmbedding, candidateEmbedding)
        val distance = euclideanDistance(referenceEmbedding, candidateEmbedding)

        val cosineNorm = ((cosine - 0.5f) / 0.5f).coerceIn(0f, 1f)
        val distanceNorm = ((1.2f - distance) / 1.2f).coerceIn(0f, 1f)
        val lightingScore = compareLighting(
            referenceQuality.lighting,
            candidateQuality.lighting
        )
        val jawScore = compareJawShape(referenceQuality.jaw, candidateQuality.jaw)

        val hybridScore = (
            0.5f * cosineNorm +
                0.3f * distanceNorm +
                0.1f * lightingScore +
                0.1f * jawScore
            ).coerceIn(0f, 1f)

        val confidence = (
            0.6f * cosineNorm +
                0.25f * distanceNorm +
                0.1f * lightingScore +
                0.05f * jawScore
            ).coerceIn(0f, 1f)

        return EnhancedComparisonResult(
            score = hybridScore,
            confidence = confidence,
            explanation = explanationFor(distance, cosine, lightingScore, jawScore),
            cosine = cosine,
            distance = distance,
            lightingReference = referenceQuality.lighting,
            lightingCandidate = candidateQuality.lighting,
            jawReference = referenceQuality.jaw,
            jawCandidate = candidateQuality.jaw,
            lightingScore = lightingScore,
            jawScore = jawScore,
            modelUsed = model
        )
    }

    private fun interpreterFor(model: FaceModelType): Interpreter {
        return interpreters.getOrPut(model) {
            val assetPath = model.assetCandidates.firstOrNull(::assetExists)
                ?: error("Missing model asset for ${model.displayName}")
            Interpreter(loadModelFile(assetPath))
        }
    }

    private suspend fun analyzeFaceQuality(bitmap: Bitmap): FaceQualityMetrics {
        val face = detectPrimaryFace(bitmap)
        val lighting = analyzeLighting(bitmap, face)
        val jaw = analyzeJawShape(face)
        return FaceQualityMetrics(lighting = lighting, jaw = jaw)
    }

    private suspend fun detectPrimaryFace(bitmap: Bitmap): Face? {
        val faces = Tasks.await(faceDetector.process(InputImage.fromBitmap(bitmap, 0)))
        return faces.firstOrNull()
    }

    private fun analyzeLighting(bitmap: Bitmap, face: Face?): LightingMetrics {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        var brightnessSum = 0.0
        val luminances = DoubleArray(pixels.size)
        for (index in pixels.indices) {
            val pixel = pixels[index]
            val luminance = luminanceFor(pixel)
            luminances[index] = luminance
            brightnessSum += luminance
        }

        val averageBrightness = (brightnessSum / pixels.size).toFloat()
        var varianceSum = 0.0
        for (luminance in luminances) {
            varianceSum += (luminance - averageBrightness).pow(2)
        }
        val contrast = sqrt(varianceSum / pixels.size).toFloat()

        val faceBrightness = face?.let { calculateFaceRegionBrightness(bitmap, it) } ?: averageBrightness

        return LightingMetrics(
            brightness = averageBrightness,
            contrast = contrast,
            faceBrightness = faceBrightness,
            isWellLit = faceBrightness > 0.3f && faceBrightness < 0.8f && contrast > 0.1f
        )
    }

    private fun calculateFaceRegionBrightness(bitmap: Bitmap, face: Face): Float {
        val bounds = face.boundingBox
        val left = bounds.left.coerceAtLeast(0)
        val top = bounds.top.coerceAtLeast(0)
        val right = bounds.right.coerceAtMost(bitmap.width)
        val bottom = bounds.bottom.coerceAtMost(bitmap.height)
        if (left >= right || top >= bottom) return 0f

        var brightnessSum = 0.0
        var pixelCount = 0
        for (y in top until bottom) {
            for (x in left until right) {
                brightnessSum += luminanceFor(bitmap.getPixel(x, y))
                pixelCount += 1
            }
        }
        return if (pixelCount == 0) 0f else (brightnessSum / pixelCount).toFloat()
    }

    private fun analyzeJawShape(face: Face?): JawMetrics {
        val contour = face?.getContour(FaceContour.FACE)?.points.orEmpty()
        if (contour.isEmpty()) {
            return JawMetrics(
                jawWidth = 0f,
                jawAngle = 0f,
                chinPosition = 0f,
                hasJawline = false
            )
        }

        val leftJaw = contour.first()
        val rightJaw = contour.last()
        val jawWidth = distanceBetween(leftJaw, rightJaw)

        val jawAngle = if (contour.size >= 3) {
            val midpoint = contour[contour.size / 2]
            calculateAngle(leftJaw, midpoint, rightJaw)
        } else {
            0f
        }

        val faceHeight = face?.boundingBox?.height()?.takeIf { it > 0 } ?: 1
        val chinPosition = (contour.last().y / faceHeight).toFloat()

        return JawMetrics(
            jawWidth = jawWidth,
            jawAngle = jawAngle,
            chinPosition = chinPosition,
            hasJawline = jawWidth > 50f
        )
    }

    private fun embeddingFor(bitmap: Bitmap, interpreter: Interpreter): FloatArray {
        val inputShape = interpreter.getInputTensor(0).shape()
        val inputSize = if (inputShape.size >= 3) inputShape[1] else DEFAULT_INPUT_SIZE
        val resized = bitmap.scale(inputSize, inputSize, filter = true)
        val inputBuffer = ByteBuffer.allocateDirect(4 * inputSize * inputSize * 3)
            .order(ByteOrder.nativeOrder())

        for (y in 0 until inputSize) {
            for (x in 0 until inputSize) {
                val pixel = resized.getPixel(x, y)
                inputBuffer.putFloat(Color.red(pixel) / 255f)
                inputBuffer.putFloat(Color.green(pixel) / 255f)
                inputBuffer.putFloat(Color.blue(pixel) / 255f)
            }
        }
        inputBuffer.rewind()

        val outputShape = interpreter.getOutputTensor(0).shape()
        val embeddingSize = outputShape.last()
        return if (outputShape.size == 1) {
            val output = FloatArray(embeddingSize)
            interpreter.run(inputBuffer, output)
            l2Normalize(output)
        } else {
            val output = Array(1) { FloatArray(embeddingSize) }
            interpreter.run(inputBuffer, output)
            l2Normalize(output[0])
        }
    }

    private fun compareLighting(left: LightingMetrics, right: LightingMetrics): Float {
        val brightnessSimilarity = 1f - kotlin.math.abs(left.brightness - right.brightness)
        val contrastSimilarity = 1f - kotlin.math.abs(left.contrast - right.contrast)
        val faceBrightnessSimilarity = 1f - kotlin.math.abs(left.faceBrightness - right.faceBrightness)

        return ((brightnessSimilarity + contrastSimilarity + faceBrightnessSimilarity) / 3f)
            .coerceIn(0f, 1f)
    }

    private fun compareJawShape(left: JawMetrics, right: JawMetrics): Float {
        if (!left.hasJawline || !right.hasJawline) return 0.5f

        val widthSimilarity = 1f - (
            kotlin.math.abs(left.jawWidth - right.jawWidth) /
                maxOf(left.jawWidth, right.jawWidth).coerceAtLeast(1f)
            )
        val angleSimilarity = 1f - (kotlin.math.abs(left.jawAngle - right.jawAngle) / 180f)
        val chinSimilarity = 1f - kotlin.math.abs(left.chinPosition - right.chinPosition)

        return ((widthSimilarity + angleSimilarity + chinSimilarity) / 3f).coerceIn(0f, 1f)
    }

    private fun l2Normalize(values: FloatArray): FloatArray {
        var sum = 0f
        for (value in values) {
            sum += value * value
        }
        val norm = sqrt(sum)
        if (norm == 0f) return values

        return FloatArray(values.size) { index ->
            values[index] / norm
        }
    }

    private fun cosineSimilarity(left: FloatArray, right: FloatArray): Float {
        var dot = 0f
        for (index in left.indices) {
            dot += left[index] * right[index]
        }
        return dot
    }

    private fun euclideanDistance(left: FloatArray, right: FloatArray): Float {
        var sum = 0f
        for (index in left.indices) {
            val delta = left[index] - right[index]
            sum += delta * delta
        }
        return sqrt(sum)
    }

    private fun explanationFor(
        distance: Float,
        cosine: Float,
        lightingScore: Float,
        jawScore: Float
    ): String {
        return when {
            distance < SAME_DISTANCE_THRESHOLD &&
                cosine > SAME_COSINE_THRESHOLD &&
                lightingScore > 0.7f &&
                jawScore > 0.7f -> {
                "High confidence: Very likely the same person"
            }

            distance < 1.05f && cosine > 0.70f -> {
                "Moderate confidence: Likely the same person"
            }

            distance < 1.2f && cosine > 0.65f -> {
                "Low confidence: Possibly the same person"
            }

            distance < 1.4f && cosine > 0.60f -> {
                "Uncertain: Environmental factors may affect the comparison"
            }

            else -> "High confidence: Very likely different persons"
        }
    }

    private fun assetExists(assetPath: String): Boolean {
        return runCatching {
            context.assets.open(assetPath).close()
            true
        }.getOrDefault(false)
    }

    private fun loadModelFile(assetPath: String) = context.assets.openFd(assetPath).use { descriptor ->
        FileInputStream(descriptor.fileDescriptor).channel.use { channel ->
            channel.map(
                FileChannel.MapMode.READ_ONLY,
                descriptor.startOffset,
                descriptor.declaredLength
            )
        }
    }

    private fun luminanceFor(pixel: Int): Double {
        return (
            0.299 * Color.red(pixel) +
                0.587 * Color.green(pixel) +
                0.114 * Color.blue(pixel)
            ) / 255.0
    }

    private fun calculateAngle(left: PointF, center: PointF, right: PointF): Float {
        val leftVectorX = left.x - center.x
        val leftVectorY = left.y - center.y
        val rightVectorX = right.x - center.x
        val rightVectorY = right.y - center.y

        val dot = leftVectorX * rightVectorX + leftVectorY * rightVectorY
        val determinant = leftVectorX * rightVectorY - leftVectorY * rightVectorX
        return (atan2(determinant, dot) * 180f / Math.PI).toFloat()
    }

    private fun distanceBetween(left: PointF, right: PointF): Float {
        return sqrt((right.x - left.x).pow(2) + (right.y - left.y).pow(2))
    }

    private companion object {
        private const val DEFAULT_INPUT_SIZE = 112
        private const val SAME_DISTANCE_THRESHOLD = 0.9f
        private const val SAME_COSINE_THRESHOLD = 0.75f
    }
}

data class AggregateFaceComparison(
    val averageScore: Float,
    val averageConfidence: Float,
    val results: List<EnhancedComparisonResult>
)

data class EnhancedComparisonResult(
    val score: Float,
    val confidence: Float,
    val explanation: String,
    val cosine: Float,
    val distance: Float,
    val lightingReference: LightingMetrics,
    val lightingCandidate: LightingMetrics,
    val jawReference: JawMetrics,
    val jawCandidate: JawMetrics,
    val lightingScore: Float,
    val jawScore: Float,
    val modelUsed: FaceModelType
)

data class LightingMetrics(
    val brightness: Float,
    val contrast: Float,
    val faceBrightness: Float,
    val isWellLit: Boolean
)

data class JawMetrics(
    val jawWidth: Float,
    val jawAngle: Float,
    val chinPosition: Float,
    val hasJawline: Boolean
)

private data class FaceQualityMetrics(
    val lighting: LightingMetrics,
    val jaw: JawMetrics
)

enum class FaceModelType(
    val assetFileName: String,
    val displayName: String
) {
    MODEL1("moble_face_two.tflite", "Model 1"),
    MODEL2("facenet_512.tflite", "Model 2"),
    MODEL3("facenet.tflite", "Model 3"),
    MODEL4("mobilefacenet.tflite", "Model 4");

    val assetCandidates: List<String>
        get() = listOf(assetFileName, "models/$assetFileName")
}

sealed interface FaceComparisonResult<out T> {
    data class Success<T>(val value: T) : FaceComparisonResult<T>
    data class Failure(val message: String) : FaceComparisonResult<Nothing>
}
