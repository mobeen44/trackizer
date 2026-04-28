package com.example.trackizer.view.ui.activity.terms_and_conditions

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import com.example.trackizer.R
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.databinding.ActivityTermsAndConditionsBinding
import com.example.trackizer.view.ui.activity.about_us.AboutUsViewModel

class TermsAndConditionsActivity : BaseActivity() {
    private lateinit var binding: ActivityTermsAndConditionsBinding
    private val viewModel: TermsAndConditionsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTermsAndConditionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initClickListeners()
    }

    private fun initClickListeners() {
        binding.ivBack.setOnClickListener{
            finish()
        }
    }
}