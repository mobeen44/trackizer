package com.example.trackizer.view.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import com.example.trackizer.R
import com.example.trackizer.view.adapters.ListPageAdapter
import com.example.trackizer.databinding.FragmentSubscriptionBinding
import com.example.trackizer.database.tables.ProductSubscription
import com.example.trackizer.view.ui.dashboard.tabs.SubscriptionListingFragment
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SubscriptionFragment : Fragment() {

    private lateinit var binding: FragmentSubscriptionBinding
    private lateinit var pagerAdapter: ListPageAdapter
    private val viewModel: SubscriptionViewModel by viewModels()
    // This property is only valid between onCreateView and
    // onDestroyView.

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = FragmentSubscriptionBinding.inflate(inflater, container, false)
        val root: View = binding.root
//        val textView: TextView = binding.textDashboard
//        subscriptionViewModel.text.observe(viewLifecycleOwner) {
//            textView.text = it
//        }
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?)  {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getAllSubscriptionsViaBillingType("All")
        initView()
        initObserverListData()
    }

    private fun initObserverListData() {
        viewModel.productSubscriptionAllLiveData.observe(viewLifecycleOwner){
            if(!(it.isNullOrEmpty())) {
                val monthlySubscriptions = it.filter { it.billingType == "Monthly" }
                val quarterlySubscriptions = it.filter { it.billingType == "Quarterly" }
                val yearlySubscriptions = it.filter { it.billingType == "Yearly" }
                setupTabLayout(it, monthlySubscriptions, quarterlySubscriptions, yearlySubscriptions)
            }
        }

    }

    private fun initView() {
        binding.include.ivBack.visibility = View.GONE
        binding.include.ivAction.visibility = View.GONE
        binding.include.tvAppbarTitle.text = getString(R.string.title_subscription)
    }

    private fun setupTabLayout(allSubscriptions: List<ProductSubscription>, monthlySubscriptions: List<ProductSubscription>,quarterlySubscriptions: List<ProductSubscription>,yearlySubscriptions: List<ProductSubscription>){
        binding.viewPager.visibility = View.VISIBLE
        childFragmentManager.let {
            pagerAdapter = ListPageAdapter(it)
        }
        val list = ArrayList<ProductSubscription>()
        pagerAdapter.apply {
            addFragment(SubscriptionListingFragment.newInstance(allSubscriptions), getString(R.string.all))
            addFragment(SubscriptionListingFragment.newInstance(monthlySubscriptions), getString(R.string.monthly))
            addFragment(SubscriptionListingFragment.newInstance(quarterlySubscriptions), getString(R.string.quarterly))
            addFragment(SubscriptionListingFragment.newInstance(yearlySubscriptions), getString(R.string.yearly))
        }
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener{
            override fun onTabUnselected(tab: TabLayout.Tab?) {

            }

            override fun onTabReselected(tab: TabLayout.Tab?) {

            }

            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.viewPager.setCurrentItem(tab!!.position, true)
            }

        })

        binding.viewPager.adapter = pagerAdapter
        binding.tabLayout.setupWithViewPager(binding.viewPager)
//        checkArgsNotification()
    }
}