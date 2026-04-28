package com.example.trackizer.view.ui.activity.edit_profile

import android.view.View
import androidx.lifecycle.ViewModel
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
) : ViewModel() {
    fun onUpdateProfileButtonClick(view: View){

    }
}