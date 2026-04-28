package com.example.trackizer.services

import android.content.Context
import com.example.trackizer.services.FirebaseMessagingService.Companion.TOKEN_KEY

class FirebaseMessagingService : com.google.firebase.messaging.FirebaseMessagingService() {

    companion object {
        const val TOKEN_KEY = "fcm_token"

        fun getToken(context: Context): String? {
            val sharedPreferences = context.getSharedPreferences(TOKEN_KEY, Context.MODE_PRIVATE)
            return sharedPreferences.getString(TOKEN_KEY, null)
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        saveToken(token)
    }

    private fun saveToken(token: String) {
        val sharedPreferences = getSharedPreferences(TOKEN_KEY, Context.MODE_PRIVATE)
        sharedPreferences.edit().putString(TOKEN_KEY, token).apply()
    }
}


