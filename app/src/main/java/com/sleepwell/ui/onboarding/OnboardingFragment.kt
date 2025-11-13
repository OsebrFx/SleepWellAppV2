package com.sleepwell.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.sleepwell.databinding.FragmentOnboardingPageBinding

class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingPageBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_DATA = "onboarding_data"

        fun newInstance(data: OnboardingData): OnboardingFragment {
            return OnboardingFragment().apply {
                arguments = Bundle().apply {
                    putString("title", data.title)
                    putString("description", data.description)
                    putInt("imageRes", data.imageRes)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let { args ->
            binding.tvTitle.text = args.getString("title")
            binding.tvDescription.text = args.getString("description")
            binding.ivImage.setImageResource(args.getInt("imageRes"))
        }

        // Add animations
        binding.ivImage.alpha = 0f
        binding.tvTitle.alpha = 0f
        binding.tvDescription.alpha = 0f

        binding.ivImage.animate()
            .alpha(1f)
            .setDuration(800)
            .start()

        binding.tvTitle.animate()
            .alpha(1f)
            .setDuration(800)
            .setStartDelay(200)
            .start()

        binding.tvDescription.animate()
            .alpha(1f)
            .setDuration(800)
            .setStartDelay(400)
            .start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}