package com.example.trackizer.view.ui.activity.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackizer.R
import com.example.trackizer.auth.DriveServiceHelper
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.model.ExchangeRateResponse
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.repository.SubscriptionRepository
import com.example.trackizer.retrofit.RetrofitClient
import com.example.trackizer.ui.SignUpActivity
import com.example.trackizer.utils.DataManager
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import com.example.trackizer.utils.firestore.OnCompleteListener
import com.example.trackizer.utils.firestore.OnSuccessListener
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Objects
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper,
    @ApplicationContext private val context: Context,
    private val dataManager: DataManager,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {
    lateinit var mGoogleSignInClient: GoogleSignInClient
    val Req_Code: Int = 123
    lateinit var firebaseAuth: FirebaseAuth
    lateinit var driveServiceHelper: DriveServiceHelper
    val conversionRatesLiveData: MutableLiveData<Map<String, Double>?> = MutableLiveData()
    val subscriptionsLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val googleDriveLiveData: MutableLiveData<String> = MutableLiveData()
    val errorLiveData: MutableLiveData<String> = MutableLiveData()
    fun initGoogleSignIN(){
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("862202633903-hvdb69jrfgu7vhe65d6q6v1v3295agoi.apps.googleusercontent.com")
            .requestEmail()
            .requestScopes(Scope(DriveScopes.DRIVE_FILE))
            .build()

        mGoogleSignInClient = GoogleSignIn.getClient(context, gso)
    }

    fun signInGoogle(activity: Activity) {
        val signInIntent: Intent = mGoogleSignInClient.signInIntent
        ActivityCompat.startActivityForResult(activity, signInIntent, Req_Code, null)
    }

    fun initDriveClient() {
        val googleAccount = GoogleSignIn.getLastSignedInAccount(context)
        if (googleAccount != null) {
            val credential = GoogleAccountCredential.usingOAuth2(
                context, listOf(DriveScopes.DRIVE_FILE)
            )
            credential.selectedAccount = googleAccount.account

            // Build the Drive service object
            val googleDriveService = Drive.Builder(
                NetHttpTransport(),
                GsonFactory(),
                credential
            ).setApplicationName(ContextCompat.getString(context, R.string.app_name))
                .build()

            // Initialize a helper class
            driveServiceHelper = DriveServiceHelper(googleDriveService)
        }
    }

    fun getCurrency():String?{
        return dataManager.getCurrency()
    }
    fun setCurrency(currency:String){
        dataManager.setCurrency(currency)
    }

    fun getCurrencyValue():Float{
        return dataManager.getCurrencyValue()
    }
    fun setCurrencyValue(currency:Float){
        dataManager.setCurrencyValue(currency)
    }
    fun getAllData(){
        viewModelScope.launch {
            subscriptionRepository.getAllSubscriptions(subscriptionsLiveData)
        }
    }
    fun getAllDataAndSyncWithDB(subscriptions:List<ProductSubscription>){
        viewModelScope.launch {
            subscriptionRepository.getAllSubscriptionsAndSyncWithDb(subscriptionsLiveData,subscriptions)
        }
    }
    fun getAllNotificationsAndSyncWithDB(subscriptionNotifications:List<NotificationModel>){
        subscriptionRepository.getAllNotificationsAndSyncWithDb(subscriptionNotifications)
    }
    fun deleteAllSubscriptions(){
        viewModelScope.launch {
            subscriptionRepository.deleteAllSubscriptions()
        }
    }
    fun addAllSubscriptions(subscriptions:List<ProductSubscription>){
        viewModelScope.launch {
            subscriptionRepository.addAllSubscriptions(subscriptions)
        }
    }

    fun storeFileId(fileId:String, onSuccessListener:OnSuccessListener<Objects>){
        var data:HashMap<String, Any> = HashMap()
        data.put("fileId", fileId);
        if(FirebaseAuth.getInstance().uid != null) {
            firebaseFirestoreHelper.storeFileId(FirebaseAuth.getInstance().uid!!,data,onSuccessListener)
        }
    }

    fun getFileId(onCompleteListener: OnCompleteListener<Objects>){
        if(FirebaseAuth.getInstance().uid != null) {
            firebaseFirestoreHelper.fetchFile(FirebaseAuth.getInstance().uid!!, onCompleteListener)
        }
    }

    fun fetchExchangeRates() {
        RetrofitClient.instance.getLatestRates().enqueue(object :
            Callback<ExchangeRateResponse> {
            override fun onResponse(call: Call<ExchangeRateResponse>, response: Response<ExchangeRateResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let { ratesResponse ->
                        // Handle the response here
                        Log.d("ExchangeRates", ratesResponse.conversionRates.toString())
                        conversionRatesLiveData.value = ratesResponse.conversionRates
                    }
                } else {
                    errorLiveData.value = "Error: ${response.code()}"
                    Log.e("ExchangeRates", "Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<ExchangeRateResponse>, t: Throwable) {
                errorLiveData.value = t.message
                Log.e("ExchangeRates", "Failure: ${t.message}")
            }
        })
    }

    fun getNotificationList():String?{
        return dataManager.getNotification()
    }

    fun setFileId(value:String){
        return dataManager.setFileId(value)
    }
}