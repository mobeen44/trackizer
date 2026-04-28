package com.example.trackizer.broadcast_receivers

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import androidx.core.app.NotificationCompat
import com.example.trackizer.R
import com.example.trackizer.utils.AppUtil

// Constants for notification
var notificationID = 121
const val channelID = "channel1"
const val titleExtra = "titleExtra"
const val messageExtra = "messageExtra"
const val timeMilliSecondsExtra = "timeMilliSecondsExtra"

// BroadcastReceiver for handling notifications
class Notification : BroadcastReceiver() {

    // Method called when the broadcast is received
    override fun onReceive(context: Context, intent: Intent) {

        // Build the notification using NotificationCompat.Builder
        val notification = NotificationCompat.Builder(context, channelID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(intent.getStringExtra(titleExtra)) // Set title from intent
            .setContentText(intent.getStringExtra(messageExtra))
            .setPriority(NotificationCompat.PRIORITY_MAX)// Set content text from intent
            .build()

        // Get the NotificationManager service
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationID = (0..99999999).random()
        // Show the notification using the manager
        manager.notify(notificationID, notification)


        scheduleNotification(context, intent)
    }

    @SuppressLint("ScheduleExactAlarm")
    private fun scheduleNotification(context: Context, notificationIntent: Intent) {
        // Create an intent for the Notification BroadcastReceiver
        val intent = Intent(context, Notification::class.java)

        // Extract title and message from user input
        val title = notificationIntent.getStringExtra(titleExtra)
        val message = notificationIntent.getStringExtra(messageExtra)

        // Add title and message as extras to the intent
        var calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, calendar.get(Calendar.YEAR))
        calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH)) // Note: Months are 0-based (January is 0)
        calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH))
        calendar.set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
        calendar.set(Calendar.MINUTE, (calendar.get(Calendar.MINUTE) + 1))
        calendar.set(Calendar.SECOND, calendar.get(Calendar.SECOND))

        intent.putExtra(titleExtra, title)
        intent.putExtra(messageExtra, message)

        notificationID = (0..99999999).random()

        // Create a PendingIntent for the broadcast
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Get the AlarmManager service
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Get the selected time and schedule the notification

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }
}