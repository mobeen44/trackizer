package com.example.trackizer.auth

import android.accounts.Account
import android.content.Context
import android.content.Intent
import android.content.IntentSender
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getString
import com.example.trackizer.R
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.Scope
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    @ApplicationContext context: Context
): AuthRepository {
    private val scopes = listOf(Scope(DriveScopes.DRIVE_FILE))
    private val googleIdToken: String = ""
    private val signInRequest = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken("862202633903-hvdb69jrfgu7vhe65d6q6v1v3295agoi.apps.googleusercontent.com")
        .requestEmail()
        .requestScopes(Scope(DriveScopes.DRIVE_FILE))
        .build()

    var mGoogleSignInClient: GoogleSignInClient = GoogleSignIn.getClient(context, signInRequest)
    var firebaseAuth = FirebaseAuth.getInstance()

    private val authorize = Identity.getAuthorizationClient(context)
    private val authorizationRequest = AuthorizationRequest.builder().setRequestedScopes(scopes).build()

    private  val credential = GoogleAccountCredential.usingOAuth2(context, listOf(DriveScopes.DRIVE_FILE))

    override fun signInGoogle(): Intent {
//        return oneTap.beginSignIn(signInRequest).await().pendingIntent.intentSender
       return mGoogleSignInClient.signInIntent
    }

    override suspend fun signOut() {
        mGoogleSignInClient.signOut()
        firebaseAuth.signOut()
    }

    override suspend fun isSignedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    override suspend fun getGoogleDrive(): Drive? {
        val currentUser = firebaseAuth.currentUser
        return if (currentUser!=null){
//            val googleAccount = GoogleSignIn.getLastSignedInAccount(this)
//            if (googleAccount != null) {
//                val credential = GoogleAccountCredential.usingOAuth2(
//                    this, listOf(DriveScopes.DRIVE_FILE)
//                )
//                credential.selectedAccount = googleAccount.account
//
//                // Build the Drive service object
//                val googleDriveService = Drive.Builder(
//                    NetHttpTransport(),
//                    GsonFactory(),
//                    credential
//                ).setApplicationName(getString(R.string.app_name))
//                    .build()
//
//                // Initialize a helper class
//                driveServiceHelper = DriveServiceHelper(googleDriveService)
//            }
            credential.selectedAccount = Account(currentUser.email,"google.com")
            Drive.Builder(
                NetHttpTransport(), GsonFactory.getDefaultInstance(),
                credential
            ).build()
        }else{
            null
        }
    }

    override suspend fun authorizeGoogleDrive(): AuthorizationResult {
        return authorize.authorize(authorizationRequest).await()
    }

    override fun observeUserStatus(): Flow<UserInfoResult?> {
        return callbackFlow {
            val authListener = FirebaseAuth.AuthStateListener {
                val currentUser = it.currentUser
                if(currentUser != null){
                    trySend(UserInfoResult(currentUser.displayName!!,currentUser.email!!,currentUser.phoneNumber!!, currentUser.photoUrl!!))
                }else{
                    trySend(null)
                }
            }

            firebaseAuth.addAuthStateListener (authListener)
            awaitClose()
        }
    }

    override suspend fun authorizeGoogleDriveResult(intent: Intent): AuthorizationResult {
        return authorize.getAuthorizationResultFromIntent(intent)
    }

    override suspend fun getSignInResult(intent: Intent): UserInfoResult {
//        val credential = oneTap.getSignInCredentialFromIntent(intent)
//        val googleIdToken = credential.googleIdToken
        val googleCredential = GoogleAuthProvider.getCredential(googleIdToken,null)
        val authResult = firebaseAuth.signInWithCredential(googleCredential).await()
        return UserInfoResult(authResult.user!!.displayName!!,authResult.user!!.email!!,authResult.user!!.phoneNumber!!, authResult.user!!.photoUrl!!)
    }

    override suspend fun getUserInfo(): UserInfoResult? {
        val currentUser = firebaseAuth.currentUser
        return if (currentUser != null){
            UserInfoResult(currentUser.displayName!!,currentUser.email!!,currentUser.phoneNumber!!, currentUser.photoUrl!!)
        }else{
            null
        }
    }
}