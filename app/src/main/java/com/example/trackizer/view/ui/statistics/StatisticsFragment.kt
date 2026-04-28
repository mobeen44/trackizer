package com.example.trackizer.view.ui.statistics

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trackizer.R
import com.example.trackizer.database.tables.MonthlySpending
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.databinding.FragmentStatisticsBinding
import com.example.trackizer.utils.AppUtil
import com.example.trackizer.view.adapters.AdapterClickListener
import com.example.trackizer.view.adapters.SubscriptionAdapter
import com.example.trackizer.view.ui.profile.ProfileViewModel
import com.github.mikephil.charting.components.AxisBase
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import dagger.hilt.android.AndroidEntryPoint
import java.util.Date

@AndroidEntryPoint
class StatisticsFragment : Fragment() {

    private var _binding: FragmentStatisticsBinding? = null
    private val viewModel: StatisticsViewModel by viewModels()
    lateinit var subscriptionAdapter: SubscriptionAdapter
    private val MAX_X_VALUE = 7
    private val GROUPS = 2
    private val GROUP_1_LABEL = "Orders"
    private val GROUP_2_LABEL = ""
    private val BAR_SPACE = 0.1f
    private val BAR_WIDTH = 0.8f

    // on below line we are creating
    // a variable for bar data
    lateinit var barData: BarData

    // on below line we are creating a
    // variable for bar data set
    lateinit var barDataSet: BarDataSet

    // on below line we are creating array list for bar data
    lateinit var barEntriesList: ArrayList<BarEntry>

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentStatisticsBinding.inflate(inflater, container, false)
        val root: View = binding.root
        initView()
        setUpAdapter()
//        setSpinner()
        return root
    }

    fun initView(){
        binding.include.ivBack.visibility = View.GONE
        binding.include.ivAction.visibility = View.GONE
        initObserveLiveData()
        setSpinner()
    }

    private fun initObserveLiveData() {
        viewModel.monthlySpendingLiveData.observe(viewLifecycleOwner) {
            Log.d("TAG", "monthlySpendingLiveData: $it")
            setBarchart(it)
        }
        viewModel.upcomingPaymentListLiveData.observe(viewLifecycleOwner) {
            subscriptionAdapter.addData(it)
        }
    }

    private fun setUpAdapter() {
        val list: List<ProductSubscription> = ArrayList<ProductSubscription>()
        subscriptionAdapter = SubscriptionAdapter(
            list,
            object : AdapterClickListener {
                override fun adapterItemClick(position: Int) {

                }
            }, requireContext(),viewModel.getCurrency(), viewModel.getCurrencyValue()
        )
        binding.rvSubscriptions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSubscriptions.adapter = subscriptionAdapter
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }

    override fun onResume() {
        super.onResume()
        viewModel.getUpcomingPaymentList()
    }

    fun setBarchart(monthlySpendings: List<MonthlySpending>){
        getBarChartData(monthlySpendings)
        // on below line we are initializing our bar data set
        barDataSet = BarDataSet(barEntriesList, "Bar Chart Data")

        // on below line we are initializing our bar data
        barData = BarData(barDataSet)
        barData.barWidth = 0.5f
        val xAxis: XAxis = binding.barChart.getXAxis()
        xAxis.setDrawGridLines(false) // Disable vertical grid lines
        xAxis.textColor = Color.WHITE // Set the X-axis labels to white
        xAxis.isEnabled = false


        // Set left Y-axis label color to white

        // Set left Y-axis label color to white
        val leftAxis: YAxis = binding.barChart.getAxisLeft()
        leftAxis.textColor = Color.WHITE // Set the left Y-axis labels to white


// Set right Y-axis label color to white (if you're using the right axis)

// Set right Y-axis label color to white (if you're using the right axis)
        val rightAxis: YAxis = binding.barChart.getAxisRight()
        rightAxis.textColor = Color.WHITE
        rightAxis.isEnabled = false
// Remove horizontal grid lines from both left and right Y axes

// Remove horizontal grid lines from both left and right Y axes
//        val leftAxis: YAxis = binding.barChart.getAxisLeft()
//        val rightAxis: YAxis = binding.barChart.getAxisRight()
//        leftAxis.setDrawGridLines(false) // Disable left Y-axis grid lines
//
//        rightAxis.setDrawGridLines(false)
        // on below line we are setting data to our bar chart
        binding.barChart.data = barData

        // on below line we are setting colors for our bar chart text
        barDataSet.valueTextColor = Color.WHITE
        val entries = monthlySpendings.mapIndexed { index, spending ->
            BarEntry(index.toFloat(), spending.totalSpendings.toFloat())
        }

        // Create a dataset
        val dataSet = BarDataSet(entries, "Monthly Spending").apply {
            color = Color.GRAY // Customize color
        }

//        // Create BarData
//        val barData = BarData(dataSet)
//
//        // Set data to the chart
//        binding.barChart.data = barData

        // Customize X-axis labels
        val monthNames = monthlySpendings.map { it.month }
        binding.barChart.xAxis.valueFormatter = object : ValueFormatter() {
            override fun getAxisLabel(value: Float, axis: AxisBase?): String {
                return monthNames.getOrNull(value.toInt()) ?: "Jan"
            }
        }

        // Set the X-axis position and text color
        binding.barChart.xAxis.position = XAxis.XAxisPosition.BOTTOM
        binding.barChart.xAxis.textColor = Color.WHITE // Set X-axis text color to white

        // Set Y-axis text color
        binding.barChart.axisLeft.textColor = Color.WHITE // Left Y-axis
        binding.barChart.axisRight.textColor = Color.WHITE // Right Y-axis (if used)
        binding.barChart.legend.textColor = Color.WHITE // Legend text color
        binding.barChart.description.textColor = Color.WHITE // Description text color

        binding.barChart.setOnChartValueSelectedListener(/* l = */ object : OnChartValueSelectedListener {
            override fun onValueSelected(e: Entry?, h: Highlight?) {
                // Get the index of the selected bar
                val index = h?.x?.toInt() ?: return
                val selectedSpending = monthlySpendings[index-1]

                // Show a message with the month name
                var date: Date? = AppUtil.convertMonthStringToDate(selectedSpending.month)
                var monthName:String = ""
                if(date != null) {
                    monthName = AppUtil.formatMonthDate(date)
                }
                Toast.makeText(context, "Spending in ${monthName}: ${"%.1f".format(selectedSpending.totalSpendings * viewModel.getCurrencyValue())}", Toast.LENGTH_LONG).show()

                // Highlight the selected bar
                binding.barChart.highlightValue(h)
            }

            override fun onNothingSelected() {
                // Optionally clear highlight
                binding.barChart.highlightValue(null)
            }
        })
        // on below line we are setting color for our bar data set
        barDataSet.setColor(resources.getColor(R.color.accentColor))

        // on below line we are setting text size
        barDataSet.valueTextSize = 16f
        barDataSet.valueTextColor = Color.WHITE

        // on below line we are enabling description as false
        binding.barChart.description.isEnabled = false
        binding.barChart.invalidate()
    }

    fun setSpinner(){
        val subscriptionCategories = resources.getStringArray(R.array.subscription_categories)

        // access the spinner
        val adapter = ArrayAdapter(requireContext(),
            R.layout.spinner_item, subscriptionCategories)
        binding.category.adapter = adapter

        binding.category.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                if (view != null) {
                    Toast.makeText(context, "Selected Item: ${subscriptionCategories[position]}", Toast.LENGTH_SHORT).show()
                    when (subscriptionCategories[position].toLowerCase()) {
                        "yearly" -> viewModel.getYearlySpending()
                        "quarterly" -> viewModel.getQuarterlySpending()
                        else -> viewModel.getMonthlySpending()
                    }
                } else {
                    // Handle the case where view is null
                    Log.e("Spinner", "Selected view is null")
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: handle when nothing is selected
            }
        }

       /* binding.category.onItemSelectedListener = object :
            AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>,
                                        view: View, position: Int, id: Long) {
                Toast.makeText(context,
                    "Selected Item:" + " " +
                            "" + subscriptionCategories[position], Toast.LENGTH_SHORT).show()
                if(subscriptionCategories[position].toLowerCase().equals("yearly")){
                    viewModel.getYearlySpending()
                }else if(subscriptionCategories[position].toLowerCase().equals("quarterly")){
                    viewModel.getQuarterlySpending()
                }else{
                    viewModel.getMonthlySpending()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // write code to perform some action
            }
        }*/
    }

    private fun getBarChartData(monthlySpendings: List<MonthlySpending>) {
        barEntriesList = ArrayList()

        // on below line we are adding data
        // to our bar entries list
        var i = 1f
        for (spendings in monthlySpendings){
            if(spendings.totalSpendings != 0.0) {
                barEntriesList.add(
                    BarEntry(
                        i,
                        ("%.1f".format(spendings.totalSpendings.toFloat() * viewModel.getCurrencyValue())).toFloat()
                    )
                )
            }
            i+=1;
        }

//        barEntriesList.add(BarEntry(2f, 2f))
//        barEntriesList.add(BarEntry(3f, 3f))
//        barEntriesList.add(BarEntry(4f, 4f))
//        barEntriesList.add(BarEntry(5f, 5f))

    }

    /*fun getBarStats() {
        val values1: ArrayList<BarEntry> = ArrayList()
        statValues.clear()

        for (i in 0 until MAX_X_VALUE) {
            values1.add(
                BarEntry(
                    i.toFloat(),
                    (Math.random() * 80).toFloat()
                )
            )
        }

//After preparing our data set, we need to display the data in our bar chart
        displayData(values1)

    }

    fun displayData(orderData: ArrayList<BarEntry>) {
        val data: BarData = CharacterData(orderData)
        configureBarChart()
        prepareChartData(data)
    }

    private fun prepareChartData(data: BarData) {
        binding.barChart.data = data
        binding.barChart.barData.barWidth = BAR_WIDTH
        val groupSpace = 1f - (BAR_SPACE + BAR_WIDTH)
        binding.barChart.groupBars(0f, groupSpace, BAR_SPACE)
        binding.barChart.invalidate()
    }

     private fun configureBarChart() {
        binding.barChart.setPinchZoom(false)
        binding.barChart.setDrawBarShadow(false)
        binding.barChart.setDrawGridBackground(false)

        binding.barChart.description.isEnabled = false
        val xAxis = binding.barChart.xAxis
        xAxis.granularity = 1f
        xAxis.setCenterAxisLabels(true)
        xAxis.setDrawGridLines(false)
        val leftAxis = binding.barChart.axisLeft
        leftAxis.setDrawGridLines(true)
        leftAxis.spaceTop = 35f
        leftAxis.axisMinimum = 0f
        binding.barChart.axisRight.isEnabled = false
        binding.barChart.xAxis.axisMinimum = 1f
        binding.barChart.xAxis.axisMaximum = 7.toFloat()
    }*/

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}