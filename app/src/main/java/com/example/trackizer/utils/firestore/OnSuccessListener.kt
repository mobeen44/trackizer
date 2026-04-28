package com.example.trackizer.utils.firestore

import com.google.firebase.firestore.DocumentReference

interface OnSuccessListener<TResult> {
        fun onSuccess()
        fun onFailed( e: Exception)
}