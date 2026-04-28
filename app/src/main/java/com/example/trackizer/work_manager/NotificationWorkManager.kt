package com.example.trackizer.work_manager

import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.activity.result.IntentSenderRequest
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.trackizer.broadcast_receivers.notificationID


class NotificationWorkManager(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        // Call the method to show the notification
        val notificationCode = inputData.getInt("notificationCode", 0)

        showNotification("Notification", "WorkManager notification with id ${notificationCode}", notificationCode)

        // Return success when the work is complete
        return Result.success()
    }

    private fun showNotification(title: String, message: String, notificationCode: Int) {
        val notificationManager =
            getApplicationContext().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "channel_id"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Channel human readable title",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager?.createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
        notificationManager?.notify(notificationCode, notification)
    }
}