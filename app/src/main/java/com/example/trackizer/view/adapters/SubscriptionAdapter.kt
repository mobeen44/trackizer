package com.example.trackizer.view.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.RecyclerView
import com.example.trackizer.R
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.utils.AppUtil
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class SubscriptionAdapter (
    private var users: List<ProductSubscription>,
    private val clickListener: AdapterClickListener,
    private val context: Context,
    private val currency: String?,
    private val currencyValue: Float,
) : RecyclerView.Adapter<SubscriptionAdapter.DataViewHolder>() {

    inner class DataViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView), View.OnClickListener {

        init {
            itemView.setOnClickListener(this)
        }
        fun bind(productSubscription: ProductSubscription) {
            val picture:ImageView = itemView.findViewById(R.id.iv_picture)
            val subscriptionTitle:TextView = itemView.findViewById(R.id.tv_subscription_title)
            val subscriptionAmount:TextView = itemView.findViewById(R.id.tv_subscription_amount)
            val date:TextView = itemView.findViewById(R.id.tv_date)
            productSubscription.let {
                subscriptionTitle.text = productSubscription.name
//                ${if (viewModel.getCurrency().isNullOrEmpty()) "USD" else viewModel.getCurrency()} ${it * viewModel.getCurrencyValue()}
                subscriptionAmount.text = "${"%.1f".format(productSubscription.price?.times(currencyValue))} ${if (currency.isNullOrEmpty()) "USD" else currency}/${productSubscription.billingType}"
                date.text = productSubscription.paymentDate?.let { it1 -> AppUtil.formatDate(it1) }
            }
        }

        override fun onClick(p0: View?) {
            clickListener.adapterItemClick(bindingAdapterPosition)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DataViewHolder {
        return DataViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.subscription_item, parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: DataViewHolder, position: Int) =
        holder.bind(users[position])

    override fun getItemCount(): Int = users.size

    fun addData(list: List<ProductSubscription>) {
        users = list
        notifyDataSetChanged()
    }

    fun isAbsent(date: String): Boolean{
        val sdfFormatter = SimpleDateFormat(AppUtil.DATE_FORMAT_SERVER)
        try {

            val yourDate = sdfFormatter.parse(date)
            val currentDate = Calendar.getInstance()
            currentDate.set(Calendar.HOUR_OF_DAY, 0)
            currentDate.set(Calendar.MINUTE, 0)
            currentDate.set(Calendar.SECOND, 0)
            currentDate.set(Calendar.MILLISECOND, 0)

            if(yourDate != null){
                if(yourDate.before(currentDate.time)) {
                    return true
                }
                    return false
            }
            return true

//            return if(days in 1..7){
//                days.toString()
//            }else {
//                null
//            }
        } catch (parseException: ParseException) {
            parseException.printStackTrace()
            return true
        }
    }

    private fun checkLateCheckInOut(date: String, isCheckIn: Boolean): Boolean {
        val checkInDate = "09:00 AM"
        val checkOutDate = "05:30 PM"
        val dateToFormat: DateFormat =
            SimpleDateFormat("hh:mm a", Locale.getDefault())
        val formattedDate: Date = dateToFormat.parse(date) as Date
        if(isCheckIn) {
            val checkInDateFormat = dateToFormat.parse(checkInDate) as Date
            return formattedDate.after(checkInDateFormat)
        }else{
            val checkOutDateFormat = dateToFormat.parse(checkOutDate) as Date
            return formattedDate.before(checkOutDateFormat)
        }

    }
}