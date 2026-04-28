package com.example.trackizer.utils.firestore

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot

interface OnCompleteListener<TResult> {
        fun onComplete(task: Task<DocumentSnapshot>)
        fun onFailed( e: Exception)
}