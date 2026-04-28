package com.example.trackizer.view.ui.statistics

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackizer.database.tables.MonthlySpending
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.repository.SubscriptionRepository
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val firebaseFirestoreHelper: FirebaseFirestoreHelper,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {
    val monthlySpendingLiveData: MutableLiveData<List<MonthlySpending>> = MutableLiveData()
    val upcomingPaymentListLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    private val _text = MutableLiveData<String>().apply {
        value = "This is notifications Fragment"
    }
    val text: LiveData<String> = _text



    fun getUpcomingPaymentList(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getUpcomingPaymentList(upcomingPaymentListLiveData)
        }
    }
    fun getMonthlySpending(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getMonthlySpending(monthlySpendingLiveData)
        }
    }
    fun getQuarterlySpending(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getQuarterlySpending(monthlySpendingLiveData)
        }
    }
    fun getYearlySpending(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getYearlySpending(monthlySpendingLiveData)
        }
    }


    fun getCurrencyValue():Float{
        return subscriptionRepository.getCurrencyValue()
    }
    fun getCurrency():String?{
        return subscriptionRepository.getCurrency()
    }
}