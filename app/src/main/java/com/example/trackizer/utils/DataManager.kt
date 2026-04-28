package com.example.trackizer.utils

import android.content.Context
import android.util.Base64
import com.example.trackizer.model.NotificationModel
import com.google.gson.GsonBuilder
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Created by Saad on 12/17/2021.
 */
class DataManager @Inject constructor(
    @ApplicationContext val context: Context
){
    private val KEY_USER = "user_data"
    private val KEY_USER_LOGIN = "user_login"
    private val KEY_USER_NAME = "user_name"
    private val KEY_USER_PASSWORD = "user_password"
    private val KEY_USER_TOKEN = "user_token"
    private val KEY_USER_FCM_TOKEN = "fcm_user_token"
    private val KEY_LAST_NOTIFICATION_SCHEDULED = "last_notification_scheduled"
    private val KEY_CURRENCY = "currency"
    private val KEY_CURRENCY_VALUE = "currency_value"
    private val NOTIFICATION = "notification"
    private val FILE_ID = "file_id"

//    private var userInfo: UserInfo? = null

    fun setUserLogin(isLoggedIn: Boolean) {
        PreferencesUtils.setBooleanPreference(context,  KEY_USER_LOGIN, isLoggedIn)
    }

    fun isUserLoggedIn(): Boolean {
        return PreferencesUtils.getBooleanPreference(context, KEY_USER_LOGIN, false)
    }

    fun getUserFCMToken(): String? {
        return PreferencesUtils.getStringPreference(context, KEY_USER_FCM_TOKEN)
    }

    fun setUserFCMToken(token: String?) {
        PreferencesUtils.setStringPreference(context, KEY_USER_FCM_TOKEN, token)
    }

    fun getUserToken(): String? {
        return PreferencesUtils.getStringPreference(context, KEY_USER_TOKEN)
    }

    fun setUserToken(token: String?) {
        PreferencesUtils.setStringPreference(context, KEY_USER_TOKEN, token)
    }

    fun getUserName(): String? {
        return PreferencesUtils.getStringPreference(context, KEY_USER_NAME)
    }

    fun setUserName(name: String?) {
        PreferencesUtils.setStringPreference(context, KEY_USER_NAME, name)
    }

    fun getUserPassword(): String? {
        return PreferencesUtils.getStringPreference(context, KEY_USER_PASSWORD)
    }

    fun setUserPassword(pass: String?) {
        PreferencesUtils.setStringPreference(context, KEY_USER_PASSWORD, pass)
    }

    fun getLastNotificationScheduled(): String? {
        return PreferencesUtils.getStringPreference(context, KEY_LAST_NOTIFICATION_SCHEDULED)
    }

    fun setLastNotificationScheduled(pass: String?) {
        PreferencesUtils.setStringPreference(context, KEY_LAST_NOTIFICATION_SCHEDULED, pass)
    }

    fun getCurrency(): String? {
        return PreferencesUtils.getStringPreference(context, KEY_CURRENCY)
    }

    fun setCurrency(currency: String?) {
        PreferencesUtils.setStringPreference(context, KEY_CURRENCY, currency)
    }

    fun getCurrencyValue(): Float {
        return PreferencesUtils.getFloatPreference(context, KEY_CURRENCY_VALUE, defaultValue = 1f)
    }

    fun setCurrencyValue(value: Float) {
        PreferencesUtils.setFloatPreference(context, KEY_CURRENCY_VALUE, value)
    }

    fun getNotification(): String? {
        return PreferencesUtils.getStringPreference(context, NOTIFICATION)
    }

    fun setNotification(value: String) {
        PreferencesUtils.setStringPreference(context, NOTIFICATION, value)
    }

    fun getFileId(): String? {
        return PreferencesUtils.getStringPreference(context, FILE_ID)
    }

    fun setFileId(value: String) {
        PreferencesUtils.setStringPreference(context, FILE_ID, value)
    }

}