package com.example.trackizer.view.ui.profile

import android.content.Intent
import androidx.lifecycle.ViewModelProvider
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.example.trackizer.databinding.FragmentProfileBinding
import com.example.trackizer.ui.AlarmSetActivity
import com.example.trackizer.view.ui.activity.my_profile.MyProfileActivity
import com.example.trackizer.view.ui.activity.notifications.NotificationsActivity
import com.example.trackizer.view.ui.settings.SettingsActivity
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val viewModel: ProfileViewModel by viewModels()

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        val root: View = binding.root
        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initClickListeners()

    }

    override fun onResume() {
        super.onResume()
        checkIsUserLoggedIn()

    }

    fun checkIsUserLoggedIn(){
        if(FirebaseAuth.getInstance().uid == null){
            binding.ivPicture.visibility = View.GONE
            binding.tvName.visibility = View.GONE
            binding.tvEmail.visibility = View.GONE
            binding.llMyProfile.visibility = View.GONE
            binding.llLogout.visibility = View.GONE
        }else{
            binding.ivPicture.visibility = View.VISIBLE
            binding.tvName.visibility = View.VISIBLE
            binding.tvEmail.visibility = View.VISIBLE
            binding.llMyProfile.visibility = View.VISIBLE
            binding.llLogout.visibility = View.VISIBLE
            binding.tvName.text = FirebaseAuth.getInstance().currentUser?.displayName?:""
            binding.tvEmail.text = FirebaseAuth.getInstance().currentUser?.email?:""
            Glide.with(this).load(
                "" + FirebaseAuth.getInstance().currentUser?.photoUrl?:"" + ""
            ).centerCrop().into(binding.ivPicture)
        }
    }

    fun initView(){
        binding.include.ivBack.visibility = View.GONE
        binding.include.ivAction.visibility = View.GONE
//        binding.appbar.tvAppbarTitle.text = getString(R.string.my_profile)
    }

    fun initClickListeners(){

        binding.llNotifications.setOnClickListener {
            val intent = Intent(context, NotificationsActivity::class.java)
            startActivity(intent)
        }
        binding.llMyProfile.setOnClickListener {
            val intent = Intent(context, MyProfileActivity::class.java)
            startActivity(intent)
        }
        binding.llSettings.setOnClickListener {
            val intent = Intent(context, SettingsActivity::class.java)
            startActivity(intent)
        }
        binding.llPrivacyPolicy.setOnClickListener {
            val intent = Intent(context, AlarmSetActivity::class.java)
            startActivity(intent)
        }
        binding.llLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            checkIsUserLoggedIn()
        }
    }

}