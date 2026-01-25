package com.example.engagepulse.notifications

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.example.engagepulse.MainActivity
import com.example.engagepulse.R
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FcmNotificationService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        FirebaseAnalytics.getInstance(this).logEvent(
            "fcm_token_refreshed",
            android.os.Bundle().apply { putString("token", token.take(16)) },
        )
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.notification?.title ?: "EngagePulse"
        val body = message.notification?.body ?: "Your daily brief is ready."
        val contentId = message.data["content_id"].orEmpty()
        val deepLink = message.data["deeplink"].orEmpty()

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        NotificationChannels.ensurePushChannel(manager)

        val intent =
            if (deepLink.isNotBlank() || contentId.isNotBlank()) {
                val uri =
                    if (deepLink.isNotBlank()) {
                        Uri.parse(deepLink)
                    } else {
                        Uri.parse("engagepulse://content/${Uri.encode(contentId)}")
                    }
                Intent(Intent.ACTION_VIEW, uri, this, MainActivity::class.java)
            } else {
                Intent(this, MainActivity::class.java)
            }
        val pendingIntent =
            PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val notification =
            NotificationCompat.Builder(this, NotificationChannels.PUSH_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(body)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()

        manager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
    }
}
