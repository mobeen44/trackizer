package com.example.trackizer.base

import android.app.AlertDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import com.example.trackizer.R

open class BaseActivity : AppCompatActivity() {

//    protected var alertDialogLoader: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        window.navigationBarColor = ContextCompat.getColor(this, R.color.bg_color)
    }
    fun showToast(message: String) {
        val layoutInflater = layoutInflater
        val layout = layoutInflater.inflate(R.layout.custom_toast_layout, findViewById(R.id.toast_text))

        val textView = layout.findViewById<TextView>(R.id.toast_text)
        textView.text = message

        val toast = Toast(applicationContext)
        toast.duration = Toast.LENGTH_SHORT
        toast.view = layout
        toast.setGravity(Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, 0, 200)
        toast.show()
        Handler(Looper.getMainLooper()).postDelayed({
            toast.cancel()
        }, 1000) 
    }
//
//    open fun showLoader() {
//        if (alertDialogLoader == null) {
//            val view: View = layoutInflater.inflate(R.layout.layout_loader, null)
//            alertDialogLoader = AlertDialog.Builder(this@BaseActivity).create()
//            alertDialogLoader.setView(view)
//            alertDialogLoader.setCancelable(false)
//        }
//        alertDialogLoader.show()
//        alertDialogLoader.getWindow().setBackgroundDrawable(
//            BaseApplication.getInstance().getResources().getDrawable(R.drawable.db_bg_loader)
//        )
//    }
//
//    open fun hideLoader() {
//        if (alertDialogLoader != null) {
//            alertDialogLoader.dismiss()
//        }
//    }




}