package com.example.trackizer.view.ui.dashboard

import android.widget.Switch
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.repository.SubscriptionRepository
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import com.google.api.Billing
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {
    val productSubscriptionMonthlyLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val productSubscriptionQuarterlyLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val productSubscriptionYearlyLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val productSubscriptionAllLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    fun getAllSubscriptionsViaBillingType(billingType:String){
        when(billingType){
            "Monthly" -> viewModelScope.launch{subscriptionRepository.getAllSubscriptionsViaBillingType(productSubscriptionMonthlyLiveData, billingType)}
            "Quarterly" -> viewModelScope.launch{subscriptionRepository.getAllSubscriptionsViaBillingType(productSubscriptionQuarterlyLiveData, billingType)}
            "Yearly" -> viewModelScope.launch{subscriptionRepository.getAllSubscriptionsViaBillingType(productSubscriptionYearlyLiveData, billingType)}
            "All" -> viewModelScope.launch{subscriptionRepository.getAllSubscriptions(productSubscriptionAllLiveData)}
        }
    }
}