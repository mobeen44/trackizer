package com.example.trackizer.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import com.example.trackizer.R
import com.example.trackizer.base.BaseActivity
import com.example.trackizer.databinding.ActivitySplashBinding
import com.example.trackizer.view.ui.activity.home.HomeActivity

class SplashActivity : BaseActivity() {
    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)
        animateSplashScreen()
        clickListeners()
    }

    private fun clickListeners() {
        binding.getStartedBtn.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }
//        binding.loginBtn.setOnClickListener{
//            val intent = Intent(this, HomeActivity::class.java)
//            startActivity(intent)
//        }
    }

    private fun animateSplashScreen() {
        val moveDownAnimation = AnimationUtils.loadAnimation(this, R.anim.move_down)
        val fadeInAnimation = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val moveUpAnimation = AnimationUtils.loadAnimation(this, R.anim.move_up)

        // Animate LinearLayout moving up
        binding.linearLayout.startAnimation(moveDownAnimation)

        // Set animation listener for LinearLayout
        moveDownAnimation.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                // Start fading in images
                binding.imageView.visibility = View.VISIBLE
                binding.imageView2.visibility = View.VISIBLE
                binding.imageView3.visibility = View.VISIBLE
                binding.imageView4.visibility = View.VISIBLE


                // Start fading in TextView and buttons
                binding.textView3.visibility = View.VISIBLE
                binding.signupBtnCv!!.visibility = View.VISIBLE
//                binding.loginBtn.visibility = View.VISIBLE

                // Start fade-in animation for these elements
                fadeInAnimation.setDuration(3500) // Adjust duration as needed
                binding.textView3.startAnimation(moveUpAnimation)
                binding.signupBtnCv!!.startAnimation(moveUpAnimation)
//                binding.loginBtn.startAnimation(moveUpAnimation)
                binding.imageView.startAnimation(fadeInAnimation)
                binding.imageView2.startAnimation(fadeInAnimation)
                binding.imageView3.startAnimation(fadeInAnimation)
                binding.imageView4.startAnimation(fadeInAnimation)
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })
    }

}