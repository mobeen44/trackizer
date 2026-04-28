package com.example.trackizer.view.ui.activity.new_subscription

import android.content.Context
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackizer.R
import com.example.trackizer.auth.DriveServiceHelper
import com.example.trackizer.database.AppDatabase
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.repository.SubscriptionRepository
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import com.example.trackizer.utils.firestore.OnCompleteListener
import com.example.trackizer.utils.firestore.OnSuccessListener
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.tasks.Task
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.QuerySnapshot
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import java.util.Objects
import javax.inject.Inject

@HiltViewModel
class AddSubscriptionViewModel @Inject constructor(
//    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
    private val subscriptionRepository: SubscriptionRepository,
    @ApplicationContext private val context: Context,
) : ViewModel()/*, OnCompleteListener<Objects>, OnSuccessListener<Objects>*/ {
    lateinit var mGoogleSignInClient: GoogleSignInClient
    val Req_Code: Int = 123
    lateinit var firebaseAuth: FirebaseAuth
    lateinit var driveServiceHelper: DriveServiceHelper

    val productSubscriptionDbLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val dialogDismissLiveData: MutableLiveData<String> = MutableLiveData()

    /*fun addSubscription(data:HashMap<String, Any>){
        firebaseFirestoreHelper.storeData(data,this)
    }

    override fun onComplete(task: Task<QuerySnapshot>) {
        Log.d("TAG", "onComplete: ${task.result.documents}")
    }

    override fun onSuccess(documentReference: DocumentReference) {
        Log.d("TAG", "onSuccess: ${documentReference.id}")
    }

    override fun onFailed(e: Exception) {
        Log.d("TAG", "onFailed: ${e.message}")
    }*/

    fun addSubscription(productSubscription: ProductSubscription){
        viewModelScope.launch {
            subscriptionRepository.addSubscription(productSubscription)
        }
    }
    fun addSubscriptionNotification(notification: NotificationModel){
        subscriptionRepository.addSubscriptionNotification(notification)
    }

    fun getAllSubscriptions(){
        viewModelScope.launch {
            subscriptionRepository.getAllSubscriptions(productSubscriptionDbLiveData)
        }
    }

    fun getCurrency():String?{
        return subscriptionRepository.getCurrency()
    }

    fun getCurrencyValue():Float{
        return subscriptionRepository.getCurrencyValue()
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

    fun getNotificationList():String?{
        return subscriptionRepository.getNotificationData()
    }

    fun saveFile(subscriptions: List<ProductSubscription>){
        val file = java.io.File(context.getExternalFilesDir(null), "text.json")
        val gson = Gson()
//        val type = object: TypeToken<Map<String, Any>>(){}.type
//        val outputMap: MutableMap<String, Any> = HashMap()
//        outputMap["one"] = "value"
        var data:HashMap<String, Any> = HashMap()
        val jsonString = gson.toJson(subscriptions)
        data.put("currency", (getCurrency()?:"USD"))
        data.put("data", jsonString)
        data.put("notifications", getNotificationList()?:"")
        Log.d("TAG", "saveFile: ${data}")
        file.writeText(gson.toJson(data))

        if (!subscriptionRepository.getFileId().isNullOrEmpty()) {
            // If the file ID exists, update the existing file
            driveServiceHelper.updateFile(subscriptionRepository.getFileId()!!, file, "text/plain")
                .addOnSuccessListener {
//                    showToast("File updated with ID: $fileId")
                    Log.d("Drive", "File updated with ID: $it")
                }
                .addOnFailureListener {
//                    showToast("Failed to update file: $it")
                    Log.e("Drive", "Failed to update file", it)
                }
        }
    }

}