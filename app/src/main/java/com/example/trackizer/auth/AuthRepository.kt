package com.example.trackizer.auth

import android.content.Intent
import android.content.IntentSender
import android.net.Uri
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.api.services.drive.Drive
import com.google.firebase.auth.UserInfo

interface AuthRepository {
    fun signInGoogle(): Intent
    suspend fun signOut()
    suspend fun isSignedIn(): Boolean
    suspend fun getGoogleDrive(): Drive?
    suspend fun authorizeGoogleDrive(): AuthorizationResult
    fun observeUserStatus(): kotlinx.coroutines.flow.Flow<UserInfoResult?>
    suspend fun authorizeGoogleDriveResult(intent: Intent): AuthorizationResult
    suspend fun getSignInResult(intent: Intent): UserInfoResult
    suspend fun getUserInfo(): UserInfoResult?
}

data class UserInfoResult(
    val name: String,
    val email: String,
    val phoneNumber: String,
    val picture: Uri,
)