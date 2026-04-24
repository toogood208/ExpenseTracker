package com.example.expensetracker.data.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.expensetracker.R

class OtpNotificationManager(
    private val context: Context
) {
    fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESCRIPTION
        }

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager.createNotificationChannel(channel)
    }

    fun showSignupOtpNotification(email: String, code: String) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) return

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Signup verification code")
            .setContentText("Use $code to verify $email")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Use $code to complete signup verification for $email.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(SIGNUP_OTP_NOTIFICATION_ID, notification)
    }

    private companion object {
        private const val CHANNEL_ID = "signup_otp"
        private const val CHANNEL_NAME = "Signup OTP"
        private const val CHANNEL_DESCRIPTION = "Shows locally generated signup verification codes"
        private const val SIGNUP_OTP_NOTIFICATION_ID = 1001
    }
}
