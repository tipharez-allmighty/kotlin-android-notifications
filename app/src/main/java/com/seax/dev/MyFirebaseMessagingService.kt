package com.seax.dev

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        // This method is called when a message is received.
        Log.d(TAG, "From: ${remoteMessage.from}")

        var notificationTitle: String? = null
        var notificationBody: String? = null

        // Case 1: Handle messages with a notification payload (typical from Firebase Console)
        // This part is called when the app is in the FOREGROUND.
        remoteMessage.notification?.let {
            Log.d(TAG, "Message has a Notification Payload: ${it.body}")
            notificationTitle = it.title
            notificationBody = it.body
        }

        // Case 2: Handle messages with a data payload (typical from a server like SNS)
        // This is ALWAYS called, regardless of app state (foreground or background).
        if (remoteMessage.data.isNotEmpty()) {
            Log.d(TAG, "Message has a Data Payload: " + remoteMessage.data)

            // If the notification content isn't already set, get it from the data payload.
            // IMPORTANT: Adjust the keys "title" and "body" to match what your SNS is sending.
            if (notificationTitle == null) {
                notificationTitle = remoteMessage.data["title"]
            }
            if (notificationBody == null) {
                notificationBody = remoteMessage.data["body"]
            }
        }

        // If we found content for a notification, display it.
        if (notificationTitle != null || notificationBody != null) {
            sendNotification(notificationTitle, notificationBody)
        }
    }

    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        sendRegistrationToServer(token)
    }

    private fun sendNotification(messageTitle: String?, messageBody: String?) {
        val channelId = "fcm_default_channel"
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(messageTitle)
            .setContentText(messageBody)
            .setAutoCancel(true)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Since android Oreo notification channel is needed.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Channel human readable title",
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        notificationManager.notify(0 /* ID of notification */, notificationBuilder.build())
    }

    private fun sendRegistrationToServer(token: String?) {
        // TODO: Implement this method to send token to your app server.
        Log.d(TAG, "sendRegistrationTokenToServer($token)")
    }

    companion object {
        private const val TAG = "MyFirebaseMsgService"
    }
}
