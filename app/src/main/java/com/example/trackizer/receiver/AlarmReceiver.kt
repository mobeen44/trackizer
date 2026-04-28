package com.example.trackizer.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.trackizer.work_manager.NotificationWorkManager

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        // This will be triggered when the AlarmManager fires

        val requestCode = intent?.getIntExtra("notificationCode", 0) ?: 0
//        val notificationID = (0..99999999).random()
        // Create WorkRequest for each notification with unique data
        val data = Data.Builder()
            .putInt("notificationCode", requestCode)
            .putString("notificationTitle", "Scheduled Notification $requestCode")
            .putString("notificationMessage", "This is notification number $requestCode")
            .build()

        val workRequest = OneTimeWorkRequestBuilder<NotificationWorkManager>()
            .setInputData(data)
            .build()
        WorkManager.getInstance(context).enqueue(workRequest)
    }
}