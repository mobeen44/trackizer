package com.example.trackizer.view.ui.settings

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.example.trackizer.R
import com.example.trackizer.auth.DriveServiceHelper
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.databinding.ActivityAddSubscriptionBinding
import com.example.trackizer.databinding.ActivitySettingsBinding
import com.example.trackizer.model.ExchangeRateResponse
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.retrofit.RetrofitClient
import com.example.trackizer.utils.AppUtil
import com.example.trackizer.utils.DataManager
import com.example.trackizer.utils.firestore.OnCompleteListener
import com.example.trackizer.utils.firestore.OnSuccessListener
import com.example.trackizer.view.ui.activity.about_us.AboutUsActivity
import com.example.trackizer.view.ui.activity.about_us.AboutUsViewModel
import com.example.trackizer.view.ui.activity.settings.SettingsViewModel
import com.example.trackizer.view.ui.activity.terms_and_conditions.TermsAndConditionsActivity
import com.github.nkuppan.country.utils.openCountrySelectionDialog
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.AndroidEntryPoint
import pk.pitb.gov.cnn_hrm.utils.callback_listeners.AlertDialogCallback
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Objects

@AndroidEntryPoint
class SettingsActivity : BaseActivity(),OnSuccessListener<Objects>, OnCompleteListener<Objects> {
    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels()
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var driveServiceHelper: DriveServiceHelper
    private var fileId:String = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel.initGoogleSignIN()
        firebaseAuth = FirebaseAuth.getInstance()
        binding.ivCurrency.text = viewModel.getCurrency()?:"USD"

        initClickListeners()
        initObserveLiveData()
    }

    private fun initObserveLiveData() {
        viewModel.conversionRatesLiveData.observe(this){
            if(it != null){
                var currency:String? = viewModel.getCurrency()
                if(currency == null){
                    currency = "USD"
                }
                var value:Float = 0f
                if(it.get(currency) != null){
                    value = it.get(currency)!!.toFloat()
                }
                viewModel.setCurrencyValue(value)

            }
        }
        viewModel.subscriptionsLiveData.observe(this){
            if(it != null){
                saveFile(it)
                viewModel.deleteAllSubscriptions()
                viewModel.addAllSubscriptions(it)
            }
        }

        viewModel.googleDriveLiveData.observe(this){
            val gson = Gson()
            val type = object: TypeToken<Map<String, Any>>(){}.type
            val outputMap: Map<String, Any> =  gson.fromJson(it, type)
            val subscriptionType = object : TypeToken<List<ProductSubscription>>() {}.type
            val notificationType = object : TypeToken<List<NotificationModel>>() {}.type
//                var dataJson = gson.toJson(outputMap.get("data"))
            var data:List<ProductSubscription> = gson.fromJson(outputMap.get("data").toString(),subscriptionType)
            var notificationData:List<NotificationModel> = gson.fromJson(outputMap.get("notifications").toString(),notificationType)
            Log.d("TAG", "retrieveData: ${outputMap}")
            Log.d("TAG", "retrieveData: ${data}")
            viewModel.getAllNotificationsAndSyncWithDB(notificationData)
            viewModel.getAllDataAndSyncWithDB(data)
        }
    }

    private fun initClickListeners() {
        binding.llSelectCurrency.setOnClickListener {
            supportFragmentManager.openCountrySelectionDialog {
                binding.ivCurrency.text = it.currency!!.code
                viewModel.setCurrency(it.currency!!.code!!)
                viewModel.fetchExchangeRates()
                Log.d("TAG", "countryCode: ${it.countryCode}")
                Log.d("TAG", "name: ${it.name}")
                Log.d("TAG", "continent: ${it.continent}")
                Log.d("TAG", "currency: ${it.currency!!.code}")
                Log.d("TAG", "countryStates: ${it.countryStates}")
                Log.d("TAG", "name: ${it.name}")
                Log.d("TAG", "dialCode: ${it.dialCode}")
            }
        }
        binding.llTermsAndConditions.setOnClickListener {
            val intent: Intent = Intent(this, TermsAndConditionsActivity::class.java)
            startActivity(intent)
        }
        binding.llAboutUs.setOnClickListener {
            val intent: Intent = Intent(this, AboutUsActivity::class.java)
            startActivity(intent)
        }
        binding.llSyncGoogleAccount.setOnClickListener {
            if(firebaseAuth.currentUser == null){
                Toast.makeText(this, "Logging In", Toast.LENGTH_SHORT).show()
                viewModel.signInGoogle(this@SettingsActivity)
            }else{
                showToast("Already logged in")
                viewModel.initDriveClient()
//                viewModel.getAllData()
                viewModel.getFileId(this)

            }
        }
        binding.llDeleteAccount.setOnClickListener {
            deleteAccountDialog(this, object :
                AlertDialogCallback {
                override fun clickOnClose(messageBoxInstance: AlertDialog) {
                }

                override fun clickOnBtnBack(messageBoxInstance: AlertDialog) {
                }

            })
        }
        binding.ivBack.setOnClickListener{
            finish()
        }
    }

    private fun handleResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account: GoogleSignInAccount? = completedTask.getResult(ApiException::class.java)
            if (account != null) {
                syncWithGoogle(account)
            }
        } catch (e: ApiException) {
            Log.e("Signin Exception", e.stackTraceToString())
            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show()
        }
    }

    private fun syncWithGoogle(account: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("TAG", "UpdateUI: ${account.displayName}")
                viewModel.initDriveClient()
                viewModel.getFileId(this)
            }
        }
    }

    fun saveFile(subscriptions: List<ProductSubscription>){
        val file = java.io.File(getExternalFilesDir(null), "text.json")
        val gson = Gson()
//        val type = object: TypeToken<Map<String, Any>>(){}.type
//        val outputMap: MutableMap<String, Any> = HashMap()
//        outputMap["one"] = "value"
        var data:HashMap<String, Any> = HashMap()
        val jsonString = gson.toJson(subscriptions)
        data.put("currency", (viewModel.getCurrency()?:"USD"))
        data.put("data", jsonString)
        data.put("notifications", viewModel.getNotificationList()?:"")
        Log.d("TAG", "saveFile: ${data}")
        file.writeText(gson.toJson(data))

        if (!fileId.isEmpty()) {
            // If the file ID exists, update the existing file
            viewModel.driveServiceHelper.updateFile(fileId, file, "text/plain")
                .addOnSuccessListener {
                    showToast("File updated with ID: $fileId")
                    viewModel.storeFileId(fileId, this)
                    Log.d("Drive", "File updated with ID: $fileId")
                }
                .addOnFailureListener {
                    showToast("Failed to update file: $it")
                    Log.e("Drive", "Failed to update file", it)
                }
        } else {
            // If the file ID does not exist, upload as a new file
            viewModel.driveServiceHelper.uploadFile(file, "text/plain")
                .addOnSuccessListener { newFileId ->
                    showToast("File uploaded with ID: $newFileId")
                    viewModel.storeFileId(newFileId, this) // Store the new file ID
                    Log.d("Drive", "File uploaded with ID: $newFileId")
                }
                .addOnFailureListener {
                    showToast("Failed to upload file: $it")
                    Log.e("Drive", "Failed to upload file", it)
                }
        }
    }

    fun retrieveData(fileId: String){
//        val fileId = "1xLAGTYw3TxIsMUEN718mAvKZsOLNc7Dd"
        viewModel.driveServiceHelper.fetchFile(fileId, this)
            .addOnSuccessListener { file ->
                Log.d("Drive", "File downloaded: ${file.name}")
                val content = file.readText()
                viewModel.googleDriveLiveData.value = content


            }
            .addOnFailureListener {
                showToast("Failed to fetch file: $it")
                Log.e("Drive", "Failed to fetch file", it)
            }
    }

    fun getListOfFiles(){
        driveServiceHelper.listFiles()
            .addOnSuccessListener { files ->
                for (file in files) {
                    Log.d("Drive", "File: ${file.name} (${file.id})")
                }
            }
            .addOnFailureListener {
                Log.e("Drive", "Failed to list files", it)
            }
    }

    fun deleteAccountDialog(
        context: Activity,
        alertDialogCallback: AlertDialogCallback
    ) {

        val messageBoxView = LayoutInflater.from(context).inflate(
            R.layout.delete_account_dialog,
            null
        )
        val messageBoxBuilder = AlertDialog.Builder(context, R.style.CustomAlertDialog).setView(
            messageBoxView
        )
        //show dialog
        val messageBoxInstance = messageBoxBuilder.show()
        //set Listener
        val noButton = messageBoxView.findViewById<View>(R.id.btn_no)
        val yesButton = messageBoxView.findViewById<View>(R.id.btn_yes)
        yesButton.setOnClickListener {
//            alertDialogCallback.clickOnBtnBack(messageBoxInstance)
            messageBoxInstance.dismiss()
        }
        noButton.setOnClickListener {
//            alertDialogCallback.clickOnBtnBack(messageBoxInstance)
            messageBoxInstance.dismiss()
        }
        /*val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.add_subscription_success_dialog)

        val dialogButton = dialog.findViewById<View>(R.id.btnGetBack)
        dialogButton.setOnClickListener { dialog.dismiss() }

        dialog.show()*/

    }



    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == viewModel.Req_Code) {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleResult(task)
        }
    }

    override fun onSuccess() {
        Log.d("TAG", "onSuccess: ")
    }

    override fun onComplete(task: Task<DocumentSnapshot>) {
        task.result.data
        if(task.result.data == null){
            viewModel.getAllData()
        }else{
            fileId = (task.result.data as HashMap).get("fileId").toString()
            if(fileId == "null" || fileId == ""){
                fileId = ""
                viewModel.getAllData()
            }else {
                viewModel.setFileId(fileId)
                retrieveData((task.result.data as HashMap).get("fileId").toString())
            }
        }
        Log.d("TAG", "onComplete: ${task.result.data}")
    }

    override fun onFailed(e: Exception) {
        Log.d("TAG", "onFailed: ${e.message}")
    }
}