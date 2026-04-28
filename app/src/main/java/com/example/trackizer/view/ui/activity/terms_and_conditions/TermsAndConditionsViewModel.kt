package com.example.trackizer.view.ui.activity.terms_and_conditions

import androidx.lifecycle.ViewModel
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class TermsAndConditionsViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
) : ViewModel() {
    // TODO: Implement the ViewModel
}