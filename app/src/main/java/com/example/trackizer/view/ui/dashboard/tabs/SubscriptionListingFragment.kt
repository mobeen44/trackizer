package com.example.trackizer.view.ui.dashboard.tabs

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.trackizer.databinding.FragmentSubscriptionListingBinding
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.view.adapters.AdapterClickListener
import com.example.trackizer.view.adapters.SubscriptionAdapter
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SubscriptionListingFragment() : Fragment() {

    private val viewModel: SubscriptionListingViewModel by viewModels()
    private lateinit var binding: FragmentSubscriptionListingBinding
    lateinit var subscriptionAdapter: SubscriptionAdapter

    private var subscriptionList: ArrayList<ProductSubscription>? = null

    companion object {
        private const val ARG_SUBSCRIPTION_LIST = "subscription_list"

        // Use this method to create a new instance of the fragment with arguments
        fun newInstance(subscriptionList: List<ProductSubscription>): SubscriptionListingFragment {
            val fragment = SubscriptionListingFragment()
            val args = Bundle()
            args.putParcelableArrayList(ARG_SUBSCRIPTION_LIST, ArrayList(subscriptionList))
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentSubscriptionListingBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val list = ArrayList<ProductSubscription>()
        subscriptionList = arguments?.getParcelableArrayList(ARG_SUBSCRIPTION_LIST)

        subscriptionAdapter = SubscriptionAdapter(
            subscriptionList!!,
            object : AdapterClickListener {
                override fun adapterItemClick(position: Int) {

                }
            }, requireContext(),viewModel.getCurrency(),viewModel.getCurrencyValue()
        )
        binding.rvSubscriptions.layoutManager = LinearLayoutManager(requireContext())
        binding.rvSubscriptions.adapter = subscriptionAdapter

        initObserveLiveData()
    }

    private fun initObserveLiveData(){
        viewModel.productSubscriptionMonthlyLiveData.observe(viewLifecycleOwner){
            subscriptionAdapter.addData(it)
        }
        viewModel.productSubscriptionQuarterlyLiveData.observe(viewLifecycleOwner){
            subscriptionAdapter.addData(it)
        }
        viewModel.productSubscriptionYearlyLiveData.observe(viewLifecycleOwner){
            subscriptionAdapter.addData(it)
        }
        viewModel.productSubscriptionAllLiveData.observe(viewLifecycleOwner){
            subscriptionAdapter.addData(it)
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
    }

}