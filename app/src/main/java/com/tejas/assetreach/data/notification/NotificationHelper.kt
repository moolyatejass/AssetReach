package com.tejas.assetreach.data.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.tejas.assetreach.MainActivity
import com.tejas.assetreach.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CHANNEL_ID_CLAIMS = "claim_updates"
        const val CHANNEL_NAME_CLAIMS = "Claim Updates"
        const val CHANNEL_DESC_CLAIMS = "Notifications about claim approvals and rejections"

        const val CHANNEL_ID_ITEMS = "new_items"
        const val CHANNEL_NAME_ITEMS = "New Items"
        const val CHANNEL_DESC_ITEMS = "Notifications about new lost or found items in your organization"
    }

    /**
     * Create all notification channels — must be called at app startup.
     */
    fun createNotificationChannels() {
        val claimChannel = NotificationChannel(
            CHANNEL_ID_CLAIMS,
            CHANNEL_NAME_CLAIMS,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = CHANNEL_DESC_CLAIMS
        }

        val itemChannel = NotificationChannel(
            CHANNEL_ID_ITEMS,
            CHANNEL_NAME_ITEMS,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = CHANNEL_DESC_ITEMS
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(claimChannel)
        manager.createNotificationChannel(itemChannel)
    }

    /**
     * Show a notification for claim status updates (approved/rejected).
     */
    fun showClaimNotification(title: String, message: String, notificationId: Int = System.currentTimeMillis().toInt()) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_CLAIMS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(notificationId, notification)
    }

    /**
     * Show a notification for new item reports.
     */
    fun showItemNotification(title: String, message: String, notificationId: Int = System.currentTimeMillis().toInt()) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID_ITEMS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(notificationId, notification)
    }
}
