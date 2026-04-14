package com.tejas.assetreach.data.notification

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * Firebase Cloud Messaging service.
 * Handles incoming push messages and token refresh events.
 */
class AssetReachMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "AssetReachFCM"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "New FCM token: $token")
        // Store the token in Firestore for the current user
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .update("fcmToken", token)
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to update FCM token", e)
            }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: message.data["title"] ?: "AssetReach"
        val body = message.notification?.body ?: message.data["body"] ?: ""

        if (body.isNotBlank()) {
            // Create and show notification using Android's notification system
            val helper = NotificationHelper(applicationContext)
            helper.showClaimNotification(title, body)
        }
    }
}
