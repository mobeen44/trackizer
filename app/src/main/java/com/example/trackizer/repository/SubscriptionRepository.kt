package com.example.trackizer.repository

import androidx.lifecycle.MutableLiveData
import com.example.trackizer.database.AppDatabase
import com.example.trackizer.database.tables.MonthlySpending
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.utils.DataManager
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject

class SubscriptionRepository @Inject constructor(
    private val appDatabase: AppDatabase,
    private val dataManager: DataManager,
) {
//    private lateinit var responseProductSubscriptionDbLiveData: MutableLiveData<List<ProductSubscription>>

//    HrLeavesRequestResponse

    /*fun apiGetLeaveDashboardData(
        leaveRequestModel: LeaveRequestModel,
        responseMutableLiveData: MutableLiveData<ServerResponse>
    ) {
        leaveRequestModel.accessToken = dataManager.getUserToken()!!
        responseMyLeave = responseMutableLiveData
        val call: Call<MyLeaveDashboard> = apiService.apiGetLeaveDashboardData(dataManager.getDefaultHeaders(true), leaveRequestModel)
        call.enqueue(RestCallback<MyLeaveDashboard>(this, ServerRequestCodes.REQUEST_CODE_MY_LEAVE))
    }*/

    suspend fun getAllSubscriptions(productSubscriptionLiveData: MutableLiveData<List<ProductSubscription>>){
        productSubscriptionLiveData.value = appDatabase.productSubscriptionDao().getProductSubscriptionList()
    }
    suspend fun deleteAllSubscriptions(){
        appDatabase.productSubscriptionDao().deleteAll()
    }
    suspend fun addAllSubscriptions(subscriptions:List<ProductSubscription>){
        appDatabase.productSubscriptionDao().insertAll(subscriptions)
    }

    suspend fun getAllSubscriptionsAndSyncWithDb(productSubscriptionLiveData: MutableLiveData<List<ProductSubscription>>, subscriptions:List<ProductSubscription>){
        var data:MutableList<ProductSubscription> = appDatabase.productSubscriptionDao().getProductSubscriptionList().toMutableList()
        data.addAll(subscriptions)
        productSubscriptionLiveData.value = data
    }

    fun getAllNotificationsAndSyncWithDb(subscriptionNotifications:List<NotificationModel>){
        var data:String? = dataManager.getNotification()
        var gson: Gson = Gson()
        if (data!=null) {

            val notificationType = object : TypeToken<List<NotificationModel>>() {}.type
//                var dataJson = gson.toJson(outputMap.get("data"))
            var notifications: MutableList<NotificationModel> =
                gson.fromJson<List<NotificationModel>?>(data, notificationType).toMutableList()
            notifications.addAll(subscriptionNotifications)
            dataManager.setNotification(gson.toJson(notifications))
        }else{
            dataManager.setNotification(gson.toJson(subscriptionNotifications))
        }
    }

    suspend fun addSubscription(productSubscription: ProductSubscription){
        appDatabase.productSubscriptionDao().insert(productSubscription=productSubscription)
    }
    fun addSubscriptionNotification(notification:NotificationModel){
        var data:String?= dataManager.getNotification()
        var gson: Gson = Gson()
        if (data!=null) {

            val notificationType = object : TypeToken<List<NotificationModel>>() {}.type
//                var dataJson = gson.toJson(outputMap.get("data"))
            var notifications: MutableList<NotificationModel> =
                gson.fromJson<List<NotificationModel>?>(data, notificationType).toMutableList()
            notifications.add(notification)
            dataManager.setNotification(gson.toJson(notifications))
        }else{
            var newList:ArrayList<NotificationModel> = ArrayList<NotificationModel>()
            newList.add(notification)
            dataManager.setNotification(gson.toJson(newList))
        }
    }
    fun getNotificationList(): List<NotificationModel>?{
        var data:String?= dataManager.getNotification()
        var gson: Gson = Gson()
        if (data!=null) {

            val notificationType = object : TypeToken<List<NotificationModel>>() {}.type
//                var dataJson = gson.toJson(outputMap.get("data"))
            var notifications: List<NotificationModel> =
                gson.fromJson<List<NotificationModel>?>(data, notificationType)
            return notifications
        }else{
            return null
        }
    }
    fun getNotificationData(): String?{
            return dataManager.getNotification()
    }

    suspend fun getAllSubscriptionsViaBillingType(productSubscriptionLiveData: MutableLiveData<List<ProductSubscription>>, billingType: String){
        productSubscriptionLiveData.value = appDatabase.productSubscriptionDao().getProductSubscriptionListViaBillingType(billingType = billingType)
    }

    suspend fun getCurrentMonthExpenses(currentMonthExpensesLiveData: MutableLiveData<Double>){
        currentMonthExpensesLiveData.value = appDatabase.productSubscriptionDao().getCurrentMonthTotalExpenses()
    }

    suspend fun getUpcomingPaymentList(upcomingPaymentListLiveData: MutableLiveData<List<ProductSubscription>>){
        upcomingPaymentListLiveData.value = appDatabase.productSubscriptionDao().getUpcomingPaymentList()
    }

    suspend fun getMonthlySpending(monthlySpendingLiveData: MutableLiveData<List<MonthlySpending>>){
        monthlySpendingLiveData.value = appDatabase.productSubscriptionDao().getMonthlySpending()
    }

    suspend fun getQuarterlySpending(monthlySpendingLiveData: MutableLiveData<List<MonthlySpending>>){
        monthlySpendingLiveData.value = appDatabase.productSubscriptionDao().getQuarterlySpending()
    }

    suspend fun getYearlySpending(monthlySpendingLiveData: MutableLiveData<List<MonthlySpending>>){
        monthlySpendingLiveData.value = appDatabase.productSubscriptionDao().getYearlySpending()
    }

    fun getCurrency():String?{
        return dataManager.getCurrency()
    }

    fun getCurrencyValue():Float{
        return dataManager.getCurrencyValue()
    }

    fun getFileId():String?{
        return dataManager.getFileId()
    }

    /*suspend fun getLeaveTypes(leaveTypeLiveData: MutableLiveData<List<LeaveType>>){
        leaveTypeLiveData.value = appDatabase.leaveTypeDao().getLeaveTypeList()
    }

    suspend fun updateLeaveBalance(leaveBalance: List<LeaveBalance>){
        appDatabase.leaveBalanceDao().insert(leaveBalance)
    }*/
}