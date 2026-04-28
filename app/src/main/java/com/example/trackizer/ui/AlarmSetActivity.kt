package com.example.trackizer.ui

import android.app.AlarmManager
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.broadcast_receivers.Notification
import com.example.trackizer.broadcast_receivers.channelID
import com.example.trackizer.broadcast_receivers.messageExtra
import com.example.trackizer.broadcast_receivers.notificationID
import com.example.trackizer.broadcast_receivers.timeMilliSecondsExtra
import com.example.trackizer.broadcast_receivers.titleExtra
import com.example.trackizer.databinding.ActivityAlarmSetBinding
import com.example.trackizer.receiver.AlarmReceiver
import com.example.trackizer.utils.AppUtil
import com.example.trackizer.utils.NotificationUtil
import com.example.trackizer.work_manager.NotificationWorkManager
import java.util.Date
import java.util.concurrent.TimeUnit

class AlarmSetActivity : BaseActivity() {
    private lateinit var binding: ActivityAlarmSetBinding
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAlarmSetBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppUtil.createNotificationChannel(this)

        binding.submitButton.setOnClickListener {
            // Check if notification permissions are granted
            if (AppUtil.checkNotificationPermissions(this)) {
                // Schedule a notification
//                val delayInMillis: Long = 24 * 60 * 60 * 1000 // 24 hours in milliseconds
//                val delayInMillis: Long = 60 * 1000 // 60 seconds in milliseconds
//                scheduleNotificationWithAlarmManager(this, getTime())
                val time = getTime()
                NotificationUtil.scheduleNotification(applicationContext, time, binding.title.toString(),binding.message.toString())
            }
        }
    }

    fun scheduleWork(context: Context, delayInMillis: Long) {
        // Create a WorkRequest for NotificationWorker
        val workRequest = OneTimeWorkRequestBuilder<NotificationWorkManager>()
            .setInitialDelay(delayInMillis, TimeUnit.MILLISECONDS)
            .build()

        // Schedule the work with WorkManager
        WorkManager.getInstance(context).enqueue(workRequest)
    }
//    @RequiresPermission(value = "android.permission.SCHEDULE_EXACT_ALARM", conditional = true)
    fun scheduleNotificationWithAlarmManager(context: Context, delayInMillis: Long) {
        // Create an intent to trigger the AlarmManager
        val intent = Intent(context, AlarmReceiver::class.java)
        val notificationCode = (0..99999999).random()
        intent.putExtra("notificationCode", notificationCode)
        val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        // Set the alarm
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
//            System.currentTimeMillis() + delayInMillis,
                    delayInMillis,
                    pendingIntent
                )
                Toast.makeText(context, "Alarm scheduled", Toast.LENGTH_SHORT).show()
            } else {
                requestExactAlarmPermission(context)
            }
        } catch (e: SecurityException) {
            Toast.makeText(context, "Exact alarm permission denied: ${e.message}", Toast.LENGTH_SHORT).show()
        }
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

    private fun scheduleNotification() {
        // Create an intent for the Notification BroadcastReceiver
        val intent = Intent(applicationContext, Notification::class.java)

        // Extract title and message from user input
        val title = binding.title.text.toString()
        val message = binding.message.text.toString()

        // Add title and message as extras to the intent
        var calendar = Calendar.getInstance()
        val time = getTime()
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
            applicationContext,
            notificationID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        // Get the AlarmManager service
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Get the selected time and schedule the notification

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            time,
            pendingIntent
        )

        // Show an alert dialog with information
        // about the scheduled notification
        showAlert(time, title, message)
    }

    private fun showAlert(time: Long, title: String, message: String) {
        // Format the time for display
        val date = Date(time)
        val dateFormat = android.text.format.DateFormat.getLongDateFormat(applicationContext)
        val timeFormat = android.text.format.DateFormat.getTimeFormat(applicationContext)

        // Create and show an alert dialog with notification details
        AlertDialog.Builder(this)
            .setTitle("Notification Scheduled")
            .setMessage(
                "Title: $title\nMessage: $message\nAt: ${dateFormat.format(date)} ${timeFormat.format(date)}"
            )
            .setPositiveButton("Okay") { _, _ -> }
            .show()
    }

    private fun getTime(): Long {
        // Get selected time from TimePicker and DatePicker
        val minute = binding.timePicker.minute
        val hour = binding.timePicker.hour
        val day = binding.datePicker.dayOfMonth
        val month = binding.datePicker.month
        val year = binding.datePicker.year

        // Create a Calendar instance and set the selected date and time
        val calendar = Calendar.getInstance()
        calendar.set(year, month, day, hour, minute)

        // Set the current year, month, day, hour, minute, second
//        calendar.set(Calendar.YEAR, calendar.get(Calendar.YEAR))
//        calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH)) // Note: Months are 0-based (January is 0)
//        calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH))
//        calendar.set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
//        calendar.set(Calendar.MINUTE, (calendar.get(Calendar.MINUTE) + 1))
//        calendar.set(Calendar.SECOND, calendar.get(Calendar.SECOND))


        return calendar.timeInMillis
    }

    /*fun showNotification(context: Context, title: String, message: String, notificationID: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "your_channel_id"  // Ensure that you have created a notification channel for Android O+

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.google_logo)  // Replace with your notification icon
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        // Show notification with unique notificationID to stack notifications
        notificationManager.notify(notificationID, notificationBuilder.build())
    }*/


}