package com.example.trackizer.view.ui.home

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trackizer.database.tables.MonthlySpending
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.repository.SubscriptionRepository
import com.example.trackizer.utils.firestore.FirebaseFirestoreHelper
import com.example.trackizer.utils.firestore.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.QuerySnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.Objects
import javax.inject.Inject

@HiltViewModel
class HomeFragmentViewModel @Inject constructor(
//    private val firebaseFirestoreHelper: FirebaseFirestoreHelper
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() , OnCompleteListener<Objects> {
    val productSubscriptionLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    val currentMonthExpensesLiveData: MutableLiveData<Double> = MutableLiveData()
    val upcomingPaymentListLiveData: MutableLiveData<List<ProductSubscription>> = MutableLiveData()
    var productList: MutableList<ProductSubscription> = ArrayList<ProductSubscription>()

    fun getSubscriptionData(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getAllSubscriptions(productSubscriptionLiveData)
        }
    }

    fun getCurrentMonthPayment(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getCurrentMonthExpenses(currentMonthExpensesLiveData)
        }
    }

    fun getUpcomingPaymentList(){
//        firebaseFirestoreHelper.fetchData("Users", this)
        viewModelScope.launch {
            subscriptionRepository.getUpcomingPaymentList(upcomingPaymentListLiveData)
        }
    }
    fun getCurrencyValue():Float{
        return subscriptionRepository.getCurrencyValue()
    }
    fun getCurrency():String?{
        return subscriptionRepository.getCurrency()
    }

    override fun onComplete(task: Task<DocumentSnapshot>) {
        Log.d("TAG", "onComplete: ${task.result.data}")
        productList.clear()
        /*if (task.isSuccessful) {
            for (document in task.result) {
                productList.add(document.data as HashMap<String, Any>)
                Log.d("TAG", document.id + " => " + document.data)
            }
        } else {
            Log.w("TAG", "Error getting documents.", task.exception)
        }*/
        if (task.isSuccessful) {
                var productionSubscription: ProductSubscription? = task.result.toObject(
                    ProductSubscription::class.java)
                Log.d("TAG", task.result.id + " => " + task.result.data)
            if(productionSubscription != null) {
                productList.add(productionSubscription)
            }
        } else {
            Log.w("TAG", "Error getting documents.", task.exception)
        }
        productSubscriptionLiveData.value = productList
    }

    override fun onFailed(e: Exception) {
        Log.d("TAG", "onFailed: ${e.message}")
    }

    private val _text = MutableLiveData<String>().apply {
        value = "This is home Fragment"
    }
    val text: LiveData<String> = _text
}