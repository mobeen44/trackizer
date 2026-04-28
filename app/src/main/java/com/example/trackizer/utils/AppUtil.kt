package com.example.trackizer.utils

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.provider.Settings
import android.util.Log
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import com.example.trackizer.broadcast_receivers.channelID
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.view.MyApplication
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.net.URI
import java.util.Date
import java.util.Locale


/**
 * Created by Saad on 11/26/2021.
 */
object AppUtil {
    val APP_DATE_FORMAT = "dd-MMM-yyyy"
    val APP_DATE_FORMAT_2 = "dd-MMM-yyyy hh:mm aa"
    private val TAG = "AppUtils"
    const val DATE_FORMAT_1 = "yyyy-MM-dd HH:mm:ss"
    const val DATE_FORMAT_2 = "dd-MM-yyyy"
    const val DATE_FORMAT_3 = "dd-MMM-yyyy"
    const val DATE_FORMAT_4 = "dd-MMM-yy HH:mm:ss"
    const val DATE_FORMAT_5 = "yyyy-MM"

    const val DATE_FORMAT_SERVER = "yyyy-MM-dd"
    const val VIEW_DATE_FORMAT = "dd/MM/yyyy"
    const val RECEIVED_DATE_FORMAT = "yyyy-MM-dd hh:mm:ss"
    const val VIEW_DATE_FORMAT2 = "MM/yyyy"

    const val TIME_FORMAT_SERVER = "yyyy-MM-dd HH:mm:ss"
    const val TIME_FORMAT = "dd-MMM-yyyy"

    val SECOND: Long = 1000
    val MINT: Long = 60 * SECOND
    val HOUR: Long = 60 * MINT
    val DAY: Long = 24 * HOUR
    val WEEK: Long = 7 * DAY
    val MONTH: Long = 30 * DAY

    fun copyFileToInternalStorage(uri: Uri, newDirName: String): String? {
        val returnCursor = MyApplication.getInstance()?.applicationContext?.contentResolver?.query(
            uri, arrayOf(
                OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE
            ), null, null, null
        )
        /*
         * Get the column indexes of the data in the Cursor,
         *     * move to the first row in the Cursor, get the data,
         *     * and display it.
         * */
        val nameIndex = returnCursor!!.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex = returnCursor.getColumnIndex(OpenableColumns.SIZE)
        returnCursor.moveToFirst()
        val name = returnCursor.getString(nameIndex)
        val size = java.lang.Long.toString(returnCursor.getLong(sizeIndex))
        val output: File
        output = if (newDirName != "") {
            val dir =
                File(MyApplication.getInstance()!!.applicationContext.filesDir.toString() + "/" + newDirName)
            if (!dir.exists()) {
                dir.mkdir()
            }
            File(MyApplication.getInstance()!!.applicationContext.filesDir.toString() + "/" + newDirName + "/" + name)
        } else {
            File(MyApplication.getInstance()!!.applicationContext.filesDir.toString() + "/" + name)
        }
        try {
            val inputStream =
                MyApplication.getInstance()!!.applicationContext.contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(output)
            var read = 0
            val bufferSize = 1024
            val buffers = ByteArray(bufferSize)
            while (inputStream!!.read(buffers).also { read = it } != -1) {
                outputStream.write(buffers, 0, read)
            }
            inputStream.close()
            outputStream.close()
        } catch (e: java.lang.Exception) {
            Log.e("Exception", e.message!!)
        }
        return output.path
    }

    fun setImage(filePath: String?, imageView: ImageView,topLeftCorner:Float, bottomLeftCorner:Float, topRightCorner:Float, bottomRightCorner:Float) {
        imageView.requestFocus()
        val bitmap: Bitmap? = decodeAdjustedFileHD(filePath,topLeftCorner, bottomLeftCorner, topRightCorner, bottomRightCorner)
        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
        imageView.setImageBitmap(bitmap)
    }

    fun decodeAdjustedFileHD(fileName: String?,topLeftCorner:Float, bottomLeftCorner:Float, topRightCorner:Float, bottomRightCorner:Float): Bitmap? {
        if (fileName != null) {
            val imageFile = File(fileName)
            return adjustOrientation(
                decodeFile(imageFile, 400),
                imageFile.toURI(),topLeftCorner, bottomLeftCorner, topRightCorner, bottomRightCorner,
            )
        }
        return null
    }

    fun adjustOrientation(bmp: Bitmap?, uri: URI, topLeftCorner:Float, bottomLeftCorner:Float, topRightCorner:Float, bottomRightCorner:Float): Bitmap? {
        try {
            val exif = ExifInterface(uri.path)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val matrix = Matrix()
            if (orientation == 6) {
                matrix.postRotate(90f)
            }
            val output = Bitmap.createBitmap(
                bmp!!, 0, 0, bmp.width,
                bmp.height, matrix, true
            )

//            val canvas = Canvas(output)
//
//            val color = Color.WHITE
//            val paint = Paint()
//            val rect = Rect(0, 0, bmp.width, bmp.height)
//            val rectF = RectF(rect)
//            val path = Path()
//            val radii = floatArrayOf(
//                topLeftCorner, bottomLeftCorner,
//                topRightCorner, topRightCorner,
//                bottomRightCorner, bottomRightCorner,
//                bottomLeftCorner, bottomLeftCorner
//            )
//
//            paint.isAntiAlias = true
//            canvas.drawARGB(0, 0, 0, 0)
//            paint.color = color
//            path.addRoundRect(rectF, radii, Path.Direction.CW)
//            canvas.drawPath(path, paint)
//            paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
//            canvas.drawBitmap(bmp, rect, rect, paint)
            return output

//            return Bitmap.createBitmap(
//                bmp!!, 0, 0, bmp.width,
//                bmp.height, matrix, true
//            )
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return null
    }

    fun decodeFile(f: File?, simpleSize: Int): Bitmap? {
        try {
            // decode image size
            val o = BitmapFactory.Options()
            o.inJustDecodeBounds = true
            BitmapFactory.decodeStream(FileInputStream(f), null, o)

            // Find the correct scale value. It should be the power of 2.
            val REQUIRED_SIZE = simpleSize
            var width_tmp = o.outWidth
            var height_tmp = o.outHeight
            var scale = 1
            while (true) {
                if (width_tmp / 2 < REQUIRED_SIZE
                    || height_tmp / 2 < REQUIRED_SIZE
                ) {
                    break
                }
                width_tmp /= 2
                height_tmp /= 2
                scale *= 2
            }

            // decode with inSampleSize
            val o2 = BitmapFactory.Options()
            o2.inSampleSize = scale
            return BitmapFactory.decodeStream(FileInputStream(f), null, o2)
        } catch (exception: FileNotFoundException) {
            DebugHelperUtility.trackException(TAG, exception)
        } catch (error: OutOfMemoryError) {
            DebugHelperUtility.trackError(error)
        }
        return null
    }

    fun formatDate(dateString: String): String {
        // Define the input date format
        val inputFormat = SimpleDateFormat(DATE_FORMAT_SERVER, Locale.getDefault())
        // Define the output date format
        val outputFormat = SimpleDateFormat("d MMM", Locale.getDefault())

        // Parse the input date string
        val date = inputFormat.parse(dateString)

        // Format the date to the desired output
        return outputFormat.format(date)
    }

    fun formatDate(date: Date): String {
        // Create a SimpleDateFormat instance with the desired pattern
        val format = SimpleDateFormat("d MMM", Locale.getDefault())
        return format.format(date)
    }

    fun formatMonthDate(date: Date): String {
        // Create a SimpleDateFormat instance with the desired pattern
        val format = SimpleDateFormat("MMMM", Locale.getDefault())
        return format.format(date)
    }

    fun convertStringToDate(dateString: String): Date? {
        // Create a SimpleDateFormat instance with the desired pattern
        val format = SimpleDateFormat(DATE_FORMAT_SERVER, Locale.getDefault())
        return try {
            // Parse the date string into a Date object
            format.parse(dateString)
        } catch (e: Exception) {
            // Handle parsing exceptions (e.g., if the format doesn't match)
            e.printStackTrace()
            null // Return null if parsing fails
        }
    }

    fun convertMonthStringToDate(dateString: String): Date? {
        // Create a SimpleDateFormat instance with the desired pattern
        val format = SimpleDateFormat(DATE_FORMAT_5, Locale.getDefault())
        return try {
            // Parse the date string into a Date object
            format.parse(dateString)
        } catch (e: Exception) {
            // Handle parsing exceptions (e.g., if the format doesn't match)
            e.printStackTrace()
            null // Return null if parsing fails
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createNotificationChannel(context: Context) {
        // Create a notification channel for devices running
        // Android Oreo (API level 26) and above
        val name = "Notify Channel"
        val desc = "A Description of the Channel"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(channelID, name, importance)
        channel.description = desc

        // Get the NotificationManager service and create the channel
        val notificationManager = context.getSystemService(AppCompatActivity.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    fun checkNotificationPermissions(context: Context): Boolean {
        // Check if notification permissions are granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val isEnabled = notificationManager.areNotificationsEnabled()

            if (!isEnabled) {
                // Open the app notification settings if notifications are not enabled
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(intent)

                return false
            }
        } else {
            val areEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()

            if (!areEnabled) {
                // Open the app notification settings if notifications are not enabled
                val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                context.startActivity(intent)

                return false
            }
        }

        // Permissions are granted
        return true
    }

    fun getCalendarFromDateString(dateString: String): Calendar {
        val dateFormat = SimpleDateFormat(DATE_FORMAT_SERVER, Locale.getDefault())
        val date: Date? = dateFormat.parse(dateString)

        val calendar = Calendar.getInstance()
        calendar.time = date

        return calendar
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