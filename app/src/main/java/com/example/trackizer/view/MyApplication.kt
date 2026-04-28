package com.example.trackizer.view

import android.app.Activity
import android.os.Bundle
import android.util.Log
import androidx.multidex.MultiDexApplication
import com.google.android.gms.auth.api.phone.SmsRetriever
import com.google.android.gms.auth.api.phone.SmsRetrieverClient
import com.google.android.gms.tasks.Task
import com.google.firebase.FirebaseApp
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MyApplication : MultiDexApplication(){

    private var activeActivity: Activity? = null
    //Sms
    private lateinit var smsRetrieverClient: SmsRetrieverClient

    override fun onCreate() {
        super.onCreate()
        instance = this
        FirebaseApp.initializeApp(this)
        setupActivity()
//        ViewPump.init(
//            ViewPump.builder()
//                .addInterceptor(
//                    CalligraphyInterceptor(
//                        CalligraphyConfig.Builder()
//                            .setDefaultFontPath("fonts/Poppins-Regular.oft")
//                            .setFontAttrId(R.attr.fontPath)
//                            .build()
//                    )
//                )
//                .build()
//        )
//        Crypto.iv = crypto1()
//        Crypto.SecretKey = crypto2()
//        setInstance()
        initializeUrls()
        initSmsRetriever()
//        AppUtil.setSwipeCheckInApiInvoke(this, false)
    }

    private fun initializeUrls(){
//        BASE_URL_API = apiUrl()
//        BASE_URL = baseUrl()
//        X_API_KEY = apiKey()
//        APP_SEC_KEY = getAppSecret(this, packageName)!!.trim()
//        AUTH_USER = auth()
//        AUTH_PASSWORD = password()
//        Log.i("App_key", APP_SEC_KEY)
    }

    fun getSmsRetrieverClient(): SmsRetrieverClient {
        return smsRetrieverClient
    }

    private fun initSmsRetriever() {
        smsRetrieverClient = SmsRetriever.getClient(this)
        val task: Task<Void> = smsRetrieverClient.startSmsRetriever()
        task.addOnSuccessListener {
            Log.d(
                "SMS Retriever",
                "Successfully started retriever, expect broadcast intent"
            )
        }
        task.addOnFailureListener {
            Log.d(
                "SMS Retriever",
                "Failed to start retriever, inspect Exception for more details"
            )
        }
    }

    private fun setupActivity() {
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                activeActivity = activity
            }

            override fun onActivityStarted(activity: Activity) {
                activeActivity = activity
            }

            override fun onActivityResumed(activity: Activity) {
                activeActivity = activity
            }

            override fun onActivityPaused(activity: Activity) {
            }

            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

//    external fun apiUrl(): String
//    external fun baseUrl(): String
//    external fun crypto1(): String
//    external fun crypto2(): String
//    external fun apiKey(): String
//    external fun secKey(): String
//    external fun auth(): String
//    external fun password(): String

    companion object{
        private var instance: MyApplication? = null
        //Getter Setter
        fun getInstance(): MyApplication? {
            return instance
        }

//        init {
//            System.loadLibrary("native-lib")
//        }
    }


    fun getActiveActivity(): Activity? {
        return activeActivity
    }
}