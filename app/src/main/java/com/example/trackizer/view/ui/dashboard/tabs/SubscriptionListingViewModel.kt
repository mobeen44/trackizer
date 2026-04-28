package com.example.trackizer.view.ui.dashboard.tabs

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.repository.SubscriptionRepository
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SubscriptionListingViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {
    val productSubscriptionMonthlyLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val productSubscriptionQuarterlyLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val productSubscriptionYearlyLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val productSubscriptionAllLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    fun getAllSubscriptionsViaBillingType(billingType:String){
        if(billingType == "Monthly") {
            viewModelScope.launch{subscriptionRepository.getAllSubscriptionsViaBillingType(productSubscriptionMonthlyLiveData, billingType)}
        }
        else if(billingType == "Quarterly")  {
            viewModelScope.launch{subscriptionRepository.getAllSubscriptionsViaBillingType(productSubscriptionQuarterlyLiveData, billingType)}
        }
        else if(billingType == "Yearly")  {
            viewModelScope.launch{subscriptionRepository.getAllSubscriptionsViaBillingType(productSubscriptionYearlyLiveData, billingType)}
        }
        else {
            viewModelScope.launch{subscriptionRepository.getAllSubscriptions(productSubscriptionAllLiveData)}
        }
    }

    fun getCurrencyValue():Float{
        return subscriptionRepository.getCurrencyValue()
    }
    fun getCurrency():String?{
        return subscriptionRepository.getCurrency()
    }
}