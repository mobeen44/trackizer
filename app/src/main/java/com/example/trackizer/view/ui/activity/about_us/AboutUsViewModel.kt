package com.example.trackizer.view.ui.activity.about_us

import android.view.View
import androidx.lifecycle.ViewModel
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AboutUsViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
)  : ViewModel() {


}