package com.sleepwell.ui.onboarding

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.google.android.material.tabs.TabLayoutMediator
import com.sleepwell.R
import com.sleepwell.databinding.ActivityOnboardingBinding
import com.sleepwell.ui.auth.AuthActivity

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupButtons()
    }

    private fun setupViewPager() {
        val adapter = OnboardingPagerAdapter(this)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabLayout, binding.viewPager) { _, _ -> }.attach()
    }

    private fun setupButtons() {
        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem < 2) {
                binding.viewPager.currentItem++
            } else {
                finishOnboarding()
            }
        }

        binding.tvSkip.setOnClickListener {
            finishOnboarding()
        }

        binding.viewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.btnNext.text = if (position == 2) "Commencer" else "Suivant"
                binding.tvSkip.visibility = if (position == 2) android.view.View.GONE else android.view.View.VISIBLE
            }
        })
    }

    private fun finishOnboarding() {
        getSharedPreferences("app_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("first_launch", false)
            .apply()

        startActivity(Intent(this, AuthActivity::class.java))
        finish()
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
    }

    private inner class OnboardingPagerAdapter(activity: OnboardingActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount() = 3

        override fun createFragment(position: Int): Fragment {
            return OnboardingFragment.newInstance(
                when (position) {
                    0 -> OnboardingData(
                        "Suivez votre sommeil",
                        "Enregistrez et analysez vos habitudes de sommeil pour améliorer votre santé",
                        R.drawable.ic_sleep_tracking
                    )
                    1 -> OnboardingData(
                        "Objectifs personnalisés",
                        "Définissez vos objectifs et suivez vos progrès jour après jour",
                        R.drawable.ic_goals
                    )
                    else -> OnboardingData(
                        "Conseils intelligents",
                        "Recevez des conseils personnalisés grâce à l'intelligence artificielle",
                        R.drawable.ic_ai_tips
                    )
                }
            )
        }
    }
}

data class OnboardingData(
    val title: String,
    val description: String,
    val imageRes: Int
)