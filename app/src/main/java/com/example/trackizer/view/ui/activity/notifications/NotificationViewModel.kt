package com.example.trackizer.view.ui.activity.notifications

import androidx.lifecycle.ViewModel
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
) : ViewModel() {
    // TODO: Implement the ViewModel
}