package com.example.trackizer.view.ui.home

import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trackizer.databinding.FragmentHomeBinding
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.view.adapters.AdapterClickListener
import com.example.trackizer.view.adapters.SubscriptionAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    lateinit var subscriptionAdapter: SubscriptionAdapter
    private val viewModel: HomeFragmentViewModel by viewModels()

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root
        binding.tvHighestSubs.text = "\$0"
        binding.tvLowestSubs.text = "\$0"
        setUpAdapter()
        initObserveLiveData()

        binding.tvViewAll.setOnClickListener{
            var calendar = Calendar.getInstance()
            calendar.set(Calendar.YEAR, calendar.get(Calendar.YEAR))
            calendar.set(Calendar.MONTH, calendar.get(Calendar.MONTH)) // Note: Months are 0-based (January is 0)
            calendar.set(Calendar.DAY_OF_MONTH, calendar.get(Calendar.DAY_OF_MONTH))
            calendar.set(Calendar.HOUR_OF_DAY, calendar.get(Calendar.HOUR_OF_DAY))
            calendar.set(Calendar.MINUTE, (calendar.get(Calendar.MINUTE) + 1))
            calendar.set(Calendar.SECOND, calendar.get(Calendar.SECOND))

            Toast.makeText(context, "${calendar.time.toString()}", Toast.LENGTH_LONG).show()
        }


        return root
    }

    override fun onResume() {
        super.onResume()
        viewModel.getUpcomingPaymentList()
        viewModel.getCurrentMonthPayment()
        viewModel.getSubscriptionData()
    }

    private fun initObserveLiveData() {
        viewModel.upcomingPaymentListLiveData.observe(viewLifecycleOwner) {
            subscriptionAdapter.addData(it)
        }
        viewModel.productSubscriptionLiveData.observe(viewLifecycleOwner) {
            binding.tvActiveSubs.text = it.size.toString()
        }

        viewModel.currentMonthExpensesLiveData.observe(viewLifecycleOwner){
            if(it == null || it == 0.0) {
                binding.tvCurrentBalance.text = "${if (viewModel.getCurrency().isNullOrEmpty()) "USD" else viewModel.getCurrency()}"
            } else {
                binding.tvCurrentBalance.text = "${if (viewModel.getCurrency().isNullOrEmpty()) "USD" else viewModel.getCurrency()} ${"%.1f".format(it * viewModel.getCurrencyValue())}"
            }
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}