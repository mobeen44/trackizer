package com.example.trackizer.view.ui.activity.notifications

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.viewModels
import com.example.trackizer.R
import com.example.trackizer.databinding.ActivityNotificationsBinding
import com.example.trackizer.view.ui.activity.about_us.AboutUsViewModel

class NotificationsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNotificationsBinding
    private val viewModel: NotificationViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initClickListeners()
    }

    private fun initClickListeners() {
        binding.ivBack.setOnClickListener{
            finish()
        }
    }
}