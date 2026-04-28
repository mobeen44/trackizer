package com.example.trackizer.utils

import androidx.multidex.BuildConfig


/**
 * Constants used throughout the app.
 */

object AppConstants {
    val DEBUG = BuildConfig.DEBUG
    val STAGING = BuildConfig.FLAVOR == "staging"
    const val DATABASE_NAME = "aes-db"
    const val DATABASE_VERSION = 1



    val NETWORK_ERROR_MESSAGE: String =
        "No network available, please check your WiFi or data connection"
    val SERVER_ERROR: String = "Invalid Server Response"
    val NO_RECORD_FOUND: String = "No Record Found."
    val FILE_NOT_FOUND_ERROR: String = "File Not found"
    val UNKNOWN_ERROR: String = "Unknown Error"


}