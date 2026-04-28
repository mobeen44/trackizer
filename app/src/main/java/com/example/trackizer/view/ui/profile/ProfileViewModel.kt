package com.example.trackizer.view.ui.profile

import androidx.lifecycle.ViewModel
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
): ViewModel() {
    // TODO: Implement the ViewModel
}