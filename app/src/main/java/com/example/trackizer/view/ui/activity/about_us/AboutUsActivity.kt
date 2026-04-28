package com.example.trackizer.view.ui.activity.about_us

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import com.example.trackizer.R
import com.example.trackizer.databinding.ActivityAboutUsBinding
import com.example.trackizer.view.ui.home.HomeFragmentViewModel

class AboutUsActivity : AppCompatActivity() {

    private lateinit var binding : ActivityAboutUsBinding
    private val viewModel: AboutUsViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAboutUsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initClickListeners()
    }

    private fun initClickListeners() {
        binding.ivBack.setOnClickListener{
            finish()
        }
    }
}