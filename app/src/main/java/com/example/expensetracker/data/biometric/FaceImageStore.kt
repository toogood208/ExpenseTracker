package com.example.expensetracker.data.biometric

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.io.FileOutputStream

class FaceImageStore(
    private val context: Context
) {
    fun saveVerifiedFace(userId: Long, bitmap: Bitmap): String {
        val directory = File(context.filesDir, DIRECTORY_NAME).apply { mkdirs() }
        val file = File(directory, "user_${userId}_verified.jpg")

        FileOutputStream(file).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream)
            stream.flush()
        }

        return file.absolutePath
    }

    fun getVerifiedFacePath(userId: Long): String? {
        val file = File(verifiedFaceDirectory(), "user_${userId}_verified.jpg")
        return file.takeIf(File::exists)?.absolutePath
    }

    fun loadVerifiedFace(userId: Long): Bitmap? {
        val path = getVerifiedFacePath(userId) ?: return null
        return BitmapFactory.decodeFile(path)
    }

    fun hasVerifiedFace(userId: Long): Boolean = getVerifiedFacePath(userId) != null

    private fun verifiedFaceDirectory(): File {
        return File(context.filesDir, DIRECTORY_NAME).apply { mkdirs() }
    }

    private companion object {
        private const val DIRECTORY_NAME = "verified_faces"
        private const val JPEG_QUALITY = 92
    }
}
