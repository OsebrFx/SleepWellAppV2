package com.sleepwell.ui.splash

import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.sleepwell.databinding.ActivitySplashBinding
import com.sleepwell.ui.auth.AuthActivity
import com.sleepwell.ui.main.MainActivity
import com.sleepwell.ui.onboarding.OnboardingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupAnimations()
        navigateToNextScreen()
    }

    private fun setupAnimations() {
        // Moon rotation animation
        ObjectAnimator.ofFloat(binding.ivMoon, "rotation", 0f, 360f).apply {
            duration = 3000
            interpolator = AccelerateDecelerateInterpolator()
            repeatCount = ObjectAnimator.INFINITE
            start()
        }

        // Scale animation
        binding.ivMoon.animate()
            .scaleX(1.1f)
            .scaleY(1.1f)
            .setDuration(1500)
            .withEndAction {
                binding.ivMoon.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(1500)
                    .start()
            }
            .start()

        // Text fade in
        binding.tvAppName.alpha = 0f
        binding.tvAppName.animate()
            .alpha(1f)
            .setDuration(1000)
            .setStartDelay(500)
            .start()
    }

    private fun navigateToNextScreen() {
        lifecycleScope.launch {
            delay(3000)

            val sharedPrefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
            val isFirstLaunch = sharedPrefs.getBoolean("first_launch", true)
            val isLoggedIn = sharedPrefs.getBoolean("is_logged_in", false)

            val intent = when {
                isFirstLaunch -> Intent(this@SplashActivity, OnboardingActivity::class.java)
                !isLoggedIn -> Intent(this@SplashActivity, AuthActivity::class.java)
                else -> Intent(this@SplashActivity, MainActivity::class.java)
            }

            startActivity(intent)
            finish()
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        }
    }
}