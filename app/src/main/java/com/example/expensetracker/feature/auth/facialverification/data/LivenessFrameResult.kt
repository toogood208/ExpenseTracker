package com.example.expensetracker.feature.auth.facialverification.data

import android.graphics.Bitmap

data class LivenessFrameResult(
    val faceCount: Int,
    val yaw: Float = 0f,
    val pitch: Float = 0f,
    val smileProbability: Float? = null,
    val leftEyeOpenProbability: Float? = null,
    val rightEyeOpenProbability: Float? = null,
    val isFaceCentered: Boolean = false,
    val isFaceLargeEnough: Boolean = false,
    val faceBitmap: Bitmap? = null
)
