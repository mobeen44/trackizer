package com.example.trackizer.view.ui.activity.home

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import com.example.trackizer.utils.firestore.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.QuerySnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Objects
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
): ViewModel(){
}