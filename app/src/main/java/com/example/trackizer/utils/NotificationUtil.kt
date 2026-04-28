package com.example.trackizer.utils

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.widget.Toast
import com.example.trackizer.R
import com.example.trackizer.broadcast_receivers.Notification
import com.example.trackizer.broadcast_receivers.messageExtra
import com.example.trackizer.broadcast_receivers.notificationID
import com.example.trackizer.broadcast_receivers.titleExtra

object NotificationUtil {

    private fun scheduleNotification(context: Context, selectedCalendar: Calendar, billingType: String, title:String, price:String, currency: String) {
        // Create an intent for the Notification BroadcastReceiver
        val intent = Intent(context, Notification::class.java)

        // Extract title and message from user input
        val title = "Payment $title (${price} ${currency})"
        val message = "Your Upcoming Payment $title (${price} ${currency}), don't forget to pay"

        // Add title and message as extras to the intent
        var calendar = Calendar.getInstance()
//        val time = getTime()
        if(billingType == context.getString(R.string.yearly)){
            selectedCalendar.add(Calendar.YEAR, 1)
        }else if(billingType == context.getString(R.string.quarterly)){
            selectedCalendar.add(Calendar.MONTH, 3)
        }else{
            selectedCalendar.add(Calendar.MONTH, 1)
        }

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
        Toast.makeText(context, "${selectedCalendar.time.toString()}", Toast.LENGTH_LONG).show()

        // Get the AlarmManager service
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Get the selected time and schedule the notification
        try {
            if (AppUtil.canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    selectedCalendar.timeInMillis,
                    pendingIntent
                )
            } else {
                AppUtil.requestExactAlarmPermission(context)
            }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Exact alarm permission denied: ${e.message}", Toast.LENGTH_SHORT).show()
        }
        // Show an alert dialog with information
        // about the scheduled notification
//        showAlert(time, title, message)
    }

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleNotification(context: Context, time: Long, title:String, message:String) {
        // Create an intent for the Notification BroadcastReceiver
        val intent = Intent(context, Notification::class.java)

        // Extract title and message from user input
//        val title = binding.title.text.toString()
//        val message = binding.message.text.toString()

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
            time,
            pendingIntent
        )

        // Show an alert dialog with information
        // about the scheduled notification
//        showAlert(time, title, message)
    }


}