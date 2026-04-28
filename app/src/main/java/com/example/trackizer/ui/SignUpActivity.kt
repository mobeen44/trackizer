package com.example.trackizer.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.databinding.ActivitySignUpBinding
import androidx.lifecycle.viewModelScope
import com.example.trackizer.R
import com.example.trackizer.auth.DriveServiceHelper
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import com.google.android.gms.tasks.Task
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SignUpActivity : BaseActivity() {
    private lateinit var binding: ActivitySignUpBinding
    private val viewModel: SignUpViewModel by viewModels()
    lateinit var mGoogleSignInClient: GoogleSignInClient
    val Req_Code: Int = 123
    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var driveServiceHelper: DriveServiceHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel.initGoogleSignIN()
        firebaseAuth = FirebaseAuth.getInstance()

        binding.signupBtnGoogle.setOnClickListener { view: View? ->
            if(firebaseAuth.currentUser == null){
                Toast.makeText(this, "Logging In", Toast.LENGTH_SHORT).show()
                viewModel.signInGoogle(this@SignUpActivity)
            }else{
                showToast("Already logged in")
                viewModel.initDriveClient()
            }
        }
        clickListeners()


    }

    private fun signInGoogle() {
        val signInIntent: Intent = mGoogleSignInClient.signInIntent
        startActivityForResult(signInIntent, Req_Code)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == Req_Code) {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            handleResult(task)
        }
    }
    private fun handleResult(completedTask: Task<GoogleSignInAccount>) {
        try {
            val account: GoogleSignInAccount? = completedTask.getResult(ApiException::class.java)
            if (account != null) {
                UpdateUI(account)
            }
        } catch (e: ApiException) {
            Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show()
        }
    }

    // this is where we update the UI after Google signin takes place
    private fun UpdateUI(account: GoogleSignInAccount) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        firebaseAuth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                Log.d("TAG", "UpdateUI: ${account.displayName}")
                viewModel.initDriveClient()
            }
        }
    }

    private fun clickListeners() {
        binding.signupWithPhone.setOnClickListener {
            retrieveData()
//            val intent = Intent(this, PhoneSignUpActivity::class.java)
//            startActivity(intent)
        }
        binding.signupBtnFb.setOnClickListener {
            saveFile()
        }
        binding.backArrow!!.setOnClickListener {
            onBackPressed()
        }
    }

    fun saveFile(){
        val file = java.io.File(getExternalFilesDir(null), "test.txt")
        val gson = Gson()
        val type = object: TypeToken<Map<String, Any>>(){}.type
        val outputMap: MutableMap<String, Any> = HashMap()
        outputMap["one"] = "value"
        val jsonString = gson.toJson(outputMap, type)
        Log.d("TAG", "saveFile: ${jsonString}")
        file.writeText(jsonString)

        viewModel.driveServiceHelper.uploadFile(file, "text/plain")
            .addOnSuccessListener {
                showToast("File uploaded with ID: $it")
                Log.d("Drive", "File uploaded with ID: $it")
            }
            .addOnFailureListener {
                showToast("Failed to upload file: $it")
                Log.e("Drive", "Failed to upload file", it)
            }
    }

    fun retrieveData(){
        val fileId = "1CewhPMDLkmSXu7XHjpO3PRZ7nnDHKhgT"
        viewModel.driveServiceHelper.fetchFile(fileId, this)
            .addOnSuccessListener { file ->
                Log.d("Drive", "File downloaded: ${file.name}")
                val content = file.readText()
                val gson = Gson()
                val type = object: TypeToken<Map<String, Any>>(){}.type
                val outputMap: Map<String, Any> =  gson.fromJson(content, type)
                Log.d("TAG", "retrieveData: ${outputMap}")
            }
            .addOnFailureListener {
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
}