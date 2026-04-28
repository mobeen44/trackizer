package com.example.trackizer.view.ui.activity.edit_profile

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import com.example.trackizer.R
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.databinding.ActivityEditProfileBinding
import com.example.trackizer.databinding.ActivityMyProfileBinding
import com.example.trackizer.view.ui.activity.about_us.AboutUsViewModel

class EditProfileActivity : BaseActivity() {
    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel: EditProfileViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initClickListeners()
    }

    private fun initClickListeners() {
        binding.ivBack.setOnClickListener{
            finish()
        }
    }
}