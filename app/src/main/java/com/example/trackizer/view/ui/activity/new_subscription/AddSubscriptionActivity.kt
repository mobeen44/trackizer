package com.example.trackizer.view.ui.activity.new_subscription

import android.app.Activity
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import com.example.trackizer.R
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.broadcast_receivers.Notification
import com.example.trackizer.broadcast_receivers.messageExtra
import com.example.trackizer.broadcast_receivers.notificationID
import com.example.trackizer.broadcast_receivers.titleExtra
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.databinding.ActivityAddSubscriptionBinding
import com.example.trackizer.model.NotificationModel
import com.example.trackizer.utils.AppUtil
import com.example.trackizer.utils.DatePickerDialogFragment
import com.github.nkuppan.country.utils.openCountrySelectionDialog
import dagger.hilt.android.AndroidEntryPoint
import pk.pitb.gov.cnn_hrm.utils.callback_listeners.AlertDialogCallback
import pk.pitb.gov.cnn_hrm.utils.imagepicker.ImagePickerUtility


@AndroidEntryPoint
class AddSubscriptionActivity : BaseActivity(),ImagePickerUtility.ImagePickerListener {
    private lateinit var binding: ActivityAddSubscriptionBinding
    val pickerUtility = ImagePickerUtility(this,cameraRequest = null,listener = this, modeType = ImagePickerUtility.MODE_TAKE_IMAGE_GALLERY_ONLY)
    val viewModel: AddSubscriptionViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddSubscriptionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initFields()
        initClickListeners()
        initObserveLiveData()
    }

    private fun initObserveLiveData() {
    }

    fun initFields(){

        val billingTypeList = resources.getStringArray(R.array.subscription_categories).toList()

        if(!(viewModel.getCurrency().isNullOrEmpty())){
            binding.autoComplete.setText(viewModel.getCurrency()!!)
        }else{
            binding.autoComplete.setText("USD")
        }

        //                dropDownDataArrayList = titleArrayList;
        val dropDownDataArrayAdapter: ArrayAdapter<String> = ArrayAdapter<String>(
            this,
            R.layout.spinner_item,
            R.id.tv_title,
            billingTypeList

        )
        binding.autoCompleteBillingType.setAdapter<ArrayAdapter<String>>(dropDownDataArrayAdapter)
        binding.autoCompleteBillingType.setCompoundDrawablesWithIntrinsicBounds(
            0,
            0,
            R.drawable.ic_arrow_drop_down,
            0
        )
        spinnerView(binding.autoCompleteBillingType, dropDownDataArrayAdapter, billingTypeList.size)
        binding.autoCompleteBillingType.setOnItemClickListener { adapterView, view, i, l ->
            if (billingTypeList != null && billingTypeList.size > i) {
                binding.autoCompleteBillingType.setText(billingTypeList.get(i))
            }
        }
        viewModel.initDriveClient()
        viewModel.dialogDismissLiveData.observe(this){
//            finish()
        }
        viewModel.productSubscriptionDbLiveData.observe(this){
            if(it != null) {
                viewModel.saveFile(it)
                successDialog(this, object :
                    AlertDialogCallback {
                    override fun clickOnClose(messageBoxInstance: AlertDialog) {
                        messageBoxInstance.dismiss()
//                        viewModel.dialogDismissLiveData.value = "Dismiss"
                        finish()
                    }

                    override fun clickOnBtnBack(messageBoxInstance: AlertDialog) {
                        messageBoxInstance.dismiss()
//                        viewModel.dialogDismissLiveData.value = "Dismiss"
                        finish()
                    }

                })
            }
        }
    }

    fun initClickListeners(){

        binding.ivBack.setOnClickListener{
            finish()
        }
        binding.llAddImage.setOnClickListener {
            pickerUtility.methodRequiresPermission()
        }

        binding.btn.setOnClickListener {
//            val data: HashMap<String, Any> = HashMap<String, Any>()
            if(binding.etPrice.text.isNullOrEmpty()){
                Toast.makeText(this, "Price Must not be empty",Toast.LENGTH_LONG).show()
            }else if(binding.autoCompleteBillingType.text.isNullOrEmpty()){
                Toast.makeText(this, "Billing Type not be empty",Toast.LENGTH_LONG).show()
            }else if(binding.etDate.text.isNullOrEmpty()){
                Toast.makeText(this, "Date Must not be empty",Toast.LENGTH_LONG).show()
            }else {
                val productSubscription: ProductSubscription = ProductSubscription()

                productSubscription.price = (binding.etPrice.text.toString().toDoubleOrNull()
                    ?.div(viewModel.getCurrencyValue())).toString().toDouble()
//            data["price"] = "binding.etPrice.text"
                productSubscription.currency = "USD"
//            data["currency"] = "binding.autoComplete.text"
                productSubscription.name = binding.etName.text.toString()
//            data["name"] = "binding.etName.text"
                productSubscription.description = binding.etDescription.text.toString()
//            data["Description"] = "binding.etDescription.text"
                productSubscription.billingType = binding.autoCompleteBillingType.text.toString()
//            data["billing_type"] = "binding.autoCompleteBillingType.text"
                productSubscription.paymentDate =
                    AppUtil.convertStringToDate(binding.etDate.text.toString())
//            data["payment_date"] = "binding.etDate.text"
                val calendar: Calendar =
                    AppUtil.getCalendarFromDateString(binding.etDate.text.toString())

                viewModel.addSubscription(productSubscription)
                scheduleNotification(
                    calendar,
                    productSubscription.billingType!!,
                    productSubscription.name!!,
                    productSubscription.price!!.toString(),
                    productSubscription.currency!!
                )
                viewModel.getAllSubscriptions()
            }
        }

        binding.etDate.setOnClickListener{
            val datePickerDialogFragment: DatePickerDialogFragment = DatePickerDialogFragment(this,true,binding.etDate)

            datePickerDialogFragment.show(supportFragmentManager,"")
        }

        binding.autoComplete.setOnClickListener{
            /*supportFragmentManager.openCountrySelectionDialog {
                binding.autoComplete.setText(it.currency!!.code)
                Log.d("TAG", "countryCode: ${it.countryCode}")
                Log.d("TAG", "name: ${it.name}")
                Log.d("TAG", "continent: ${it.continent}")
                Log.d("TAG", "currency: ${it.currency!!.code}")
                Log.d("TAG", "countryStates: ${it.countryStates}")
                Log.d("TAG", "name: ${it.name}")
                Log.d("TAG", "dialCode: ${it.dialCode}")
            }*/

//            picker.show(picker.fragmentManager,"CURRENCY_PICKER")

//            picker.show(this, "CURRENCY_PICKER")

            /*val pickerDialog = CountryCurrencyPicker.newInstance(
                PickerType.CURRENCY,
                object : CountryCurrencyPickerListener {
                    override fun onSelectCountry(country: Country) {}
                    override fun onSelectCurrency(currency: Currency) {
                        if (currency.getCountries() == null) {
                            Toast.makeText(
                                this@AddSubscriptionActivity,
                                String.format(
                                    "name: %s\nsymbol: %s",
                                    currency.getName(),
                                    currency.getSymbol()
                                ), Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this@AddSubscriptionActivity,
                                String.format(
                                    "name: %s\ncurrencySymbol: %s\ncountries: %s",
                                    currency.getName(),
                                    currency.getSymbol(),
                                    currency.getCountriesNames()?.let { it1 ->
                                        TextUtils.join(", ",
                                            it1
                                        )
                                    }
                                ), Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                })

            pickerDialog.show(pickerDialog.fragmentManager, CountryCurrencyPicker.DIALOG_NAME)*/
        }
    }

    private fun scheduleNotification(selectedCalendar: Calendar, billingType: String, title:String, price:String, currency: String) {
        // Create an intent for the Notification BroadcastReceiver
        val intent = Intent(applicationContext, Notification::class.java)

        // Extract title and message from user input
        val title = "Payment $title (${price} ${currency})"
        val message = "Your Upcoming Payment $title (${price} ${currency}), don't forget to pay"

        // Add title and message as extras to the intent
//        var calendar = Calendar.getInstance()
//        val time = getTime()
        if(billingType == getString(R.string.yearly)){
            selectedCalendar.add(Calendar.YEAR, 1)
        }else if(billingType == getString(R.string.quarterly)){
            selectedCalendar.add(Calendar.MONTH, 3)
        }else{
            selectedCalendar.add(Calendar.MONTH, 1)
        }
        selectedCalendar.set(Calendar.HOUR_OF_DAY, 9) // Set hour to 9 AM
        selectedCalendar.set(Calendar.MINUTE, 0) // Optional: Set minutes to 0
        selectedCalendar.set(Calendar.SECOND, 0) // Optional: Set seconds to 0
        selectedCalendar.set(Calendar.MILLISECOND, 0)

        intent.putExtra(titleExtra, title)
        intent.putExtra(messageExtra, message)

        notificationID = (0..99999999).random()

        // Create a PendingIntent for the broadcast
        val pendingIntent = PendingIntent.getBroadcast(
            applicationContext,
            notificationID,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        Toast.makeText(this, "${selectedCalendar.time.toString()}", Toast.LENGTH_LONG).show()
        var notification = NotificationModel(notificationID, title,message,selectedCalendar.timeInMillis)

        // Get the AlarmManager service
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Get the selected time and schedule the notification
        try {
            if (AppUtil.canScheduleExactAlarms(this)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    selectedCalendar.timeInMillis,
                    pendingIntent
                )
                viewModel.addSubscriptionNotification(notification)
            } else {
                    AppUtil.requestExactAlarmPermission(this)
            }

        } catch (e: SecurityException) {
            Toast.makeText(this, "Exact alarm permission denied: ${e.message}", Toast.LENGTH_SHORT).show()
        }
        // Show an alert dialog with information
        // about the scheduled notification
//        showAlert(time, title, message)
    }

    fun spinnerView(
        autoCompleteTextView: AutoCompleteTextView,
        adapter: ArrayAdapter<*>,
        size: Int
    ) {
        autoCompleteTextView.setOnClickListener {
            if (size > 0) {
                if (autoCompleteTextView.text.toString() != "") {
                    adapter.filter.filter(null)
                }
                autoCompleteTextView.showDropDown()
            }
        }
    }


    fun successDialog(
        context: Activity,
        alertDialogCallback: AlertDialogCallback
    ) {

        val messageBoxView = LayoutInflater.from(context).inflate(
            R.layout.add_subscription_success_dialog,
            null
        )
        val messageBoxBuilder = AlertDialog.Builder(context, R.style.CustomAlertDialog).setView(
            messageBoxView
        )
        //show dialog
        val messageBoxInstance = messageBoxBuilder.show()
        messageBoxBuilder.setCancelable(false)
        //set Listener
        val homeButton = messageBoxView.findViewById<View>(R.id.btnGetBack)
        val homeBackButton = messageBoxView.findViewById<View>(R.id.getStartedBtn)
        homeButton.setOnClickListener {
            alertDialogCallback.clickOnBtnBack(messageBoxInstance)
        }
        homeBackButton.setOnClickListener {
            alertDialogCallback.clickOnBtnBack(messageBoxInstance)
        }
        /*val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.add_subscription_success_dialog)

        val dialogButton = dialog.findViewById<View>(R.id.btnGetBack)
        dialogButton.setOnClickListener { dialog.dismiss() }

        dialog.show()*/

    }

    override fun onImageRequestCompleted(filePath: String?, resultCode: Int, imageUri: Uri?) {
        if(filePath != null){
            val corners: Float = getResources().getDimension(R.dimen.value_15)
            AppUtil.setImage(filePath,binding.ivImage,corners,corners,corners,corners)
//            val fileName = file!!.name
//            binding.tvFileName.text = fileName
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        pickerUtility.onActivityResult(this, requestCode, resultCode, data)
    }
}