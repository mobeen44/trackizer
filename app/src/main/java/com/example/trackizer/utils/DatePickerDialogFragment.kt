package com.example.trackizer.utils


import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.app.Dialog
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.DatePicker
import android.widget.EditText
import androidx.appcompat.view.ContextThemeWrapper
import androidx.fragment.app.DialogFragment
import com.example.trackizer.utils.AppUtil.DATE_FORMAT_SERVER
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Created by Saad on 1/12/2022.
 */
class DatePickerDialogFragment(private var mContext: Context, private val maxDateToday: Boolean, private val editText: EditText) :
    DialogFragment(), OnDateSetListener {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        if (isBrokenSamsungDevice) {
            mContext = ContextThemeWrapper(activity, android.R.style.Theme_Holo_Light_Dialog)
        }
        val c = Calendar.getInstance()
        val year = c[Calendar.YEAR]
        val month = c[Calendar.MONTH]
        val day = c[Calendar.DAY_OF_MONTH]
        val dialog = DatePickerDialog(mContext, this, year, month, day)
        if(maxDateToday){
            dialog.datePicker.maxDate = c.timeInMillis
        }else{
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.YEAR, 2050)
            dialog.datePicker.maxDate = calendar.timeInMillis
        }
        try {
            if (!editText.text.toString().isEmpty()) {
                val out = editText.text.toString().split("/").toTypedArray()
                val selectedDay = out[0].toInt()
                val selectedMonth = out[1].toInt() - 1
                val selectedYear = out[2].toInt()
                dialog.updateDate(selectedYear, selectedMonth, selectedDay)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return dialog
    }

    override fun onDateSet(view: DatePicker?, year: Int, month: Int, day: Int) {
        val mSelectedDate = Calendar.getInstance()
        val sdf = SimpleDateFormat(DATE_FORMAT_SERVER, Locale.US)
        mSelectedDate[Calendar.YEAR] = year
        mSelectedDate[Calendar.MONTH] = month
        mSelectedDate[Calendar.DAY_OF_MONTH] = day
        editText.setText(sdf.format(mSelectedDate.time))
    }

    companion object {
        private val isBrokenSamsungDevice: Boolean
            private get() = (Build.MANUFACTURER.equals("samsung", ignoreCase = true)
                    && isBetweenAndroidVersions(
                Build.VERSION_CODES.LOLLIPOP,
                Build.VERSION_CODES.LOLLIPOP_MR1
            ))

        private fun isBetweenAndroidVersions(min: Int, max: Int): Boolean {
            return Build.VERSION.SDK_INT >= min && Build.VERSION.SDK_INT <= max
        }
    }
}