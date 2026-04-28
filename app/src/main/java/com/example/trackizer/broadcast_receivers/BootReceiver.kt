package com.example.trackizer.broadcast_receivers

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.app.Activity
import android.content.Context.ALARM_SERVICE
import android.os.Build
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat.getSystemService
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.repository.SubscriptionRepository
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject
    lateinit var subscriptionRepository: SubscriptionRepository
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("BOOTRECEIVER:", "onReceive: Working")
        if (Intent.ACTION_BOOT_COMPLETED == intent.action) {
            // This method is called when the boot is completed
            scheduleWork(context)
        }
    }

    private fun scheduleWork(context: Context) {
        // Schedule your WorkManager tasks here
        // For example:
        // val workRequest = OneTimeWorkRequestBuilder<MyWorker>().build()
        // WorkManager.getInstance(context).enqueue(workRequest)

        // Create an intent for the Notification BroadcastReceiver
        val intent = Intent(context, Notification::class.java)

        // Extract title and message from user input
        var notifications: List<NotificationModel>? = subscriptionRepository.getNotificationList()
        if(!notifications.isNullOrEmpty()) {
            for (notification in notifications){
                val title = notification.title
                val message = notification.body

                intent.putExtra(titleExtra, title)
                intent.putExtra(messageExtra, message)

                notificationID = notification.id!!

                // Create a PendingIntent for the broadcast
                val pendingIntent = PendingIntent.getBroadcast(
                    context,
                    notificationID,
                    intent,
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )

                // Get the AlarmManager service
                val alarmManager = context.getSystemService(ALARM_SERVICE) as AlarmManager

                // Get the selected time and schedule the notification
//        try {
//            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    notification.time!!,
                    pendingIntent
                )
            }
            // Add title and message as extras to the intent

            Toast.makeText(context, "Alarm scheduled", Toast.LENGTH_SHORT).show()
        }
//            } else {
//                requestExactAlarmPermission(context)
//            }
//        } catch (e: SecurityException) {
//            Toast.makeText(context, "Exact alarm permission denied: ${e.message}", Toast.LENGTH_SHORT).show()
//        }
        // Show an alert dialog with information
        // about the scheduled notification
    }



    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true // Below Android 12, exact alarms are allowed
        }
    }

    fun requestExactAlarmPermission(context: Context) {
        if (!canScheduleExactAlarms(context)) {
            Toast.makeText(context, "Exact alarms permission not granted. Please enable it in the app settings.", Toast.LENGTH_LONG).show()

            // Open the settings page to request the user to grant this permission
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
            context.startActivity(intent)
        }
    }
}