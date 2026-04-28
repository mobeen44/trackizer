package com.example.trackizer.view.ui.activity.my_profile

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.trackizer.databinding.ActivityMyProfileBinding
import com.google.firebase.auth.FirebaseAuth

class MyProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMyProfileBinding
    private val viewModel: MyProfileViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initView()
        initClickListeners()
    }

    private fun initClickListeners() {
//        val intent = Intent(this, NotificationsActivity::class.java)
//        startActivity(intent)
        binding.ivBack.setOnClickListener{
            finish()
        }
    }

    private fun initView() {
        binding.tvName.text = FirebaseAuth.getInstance().currentUser?.displayName?:""
        binding.tvEmail.text = FirebaseAuth.getInstance().currentUser?.email?:""
        binding.tvPhoneNumber.text = FirebaseAuth.getInstance().currentUser?.phoneNumber?:""

//                                        imageView.setScaleType(AppConstants.SCALE_TYPE);
        Glide.with(this).load(
            "" + FirebaseAuth.getInstance().currentUser?.photoUrl?:"" + ""
        ).centerCrop().into(binding.ivPhoto)
    }
}