package com.sleepwell.ui.main.tips

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.sleepwell.R
import com.sleepwell.data.model.Tip
import com.sleepwell.data.model.TipCategory
import com.sleepwell.databinding.FragmentTipsBinding

class TipsFragment : Fragment() {

    private var _binding: FragmentTipsBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TipsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTipsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadTips()
    }

    private fun setupRecyclerView() {
        adapter = TipsAdapter(
            onTipClick = { tip ->
                // Show tip details
                showTipDetails(tip)
            },
            onShareClick = { tip ->
                shareTip(tip)
            }
        )

        binding.recyclerViewTips.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = this@TipsFragment.adapter
            setHasFixedSize(true)
        }
    }

    private fun loadTips() {
        val tips = getTipsList()
        adapter.submitList(tips)
    }

    private fun getTipsList(): List<Tip> {
        return listOf(
            Tip(
                id = 1,
                titleRes = R.string.tip_screens_title,
                descriptionRes = R.string.tip_screens_desc,
                iconRes = R.drawable.ic_phone,
                category = TipCategory.HYGIENE
            ),
            Tip(
                id = 2,
                titleRes = R.string.tip_temperature_title,
                descriptionRes = R.string.tip_temperature_desc,
                iconRes = R.drawable.ic_temperature,
                category = TipCategory.HYGIENE
            ),
            Tip(
                id = 3,
                titleRes = R.string.tip_caffeine_title,
                descriptionRes = R.string.tip_caffeine_desc,
                iconRes = R.drawable.ic_coffee,
                category = TipCategory.NUTRITION
            ),
            Tip(
                id = 4,
                titleRes = R.string.tip_exercise_title,
                descriptionRes = R.string.tip_exercise_desc,
                iconRes = R.drawable.ic_exercise,
                category = TipCategory.EXERCISE
            ),
            Tip(
                id = 5,
                titleRes = R.string.tip_routine_title,
                descriptionRes = R.string.tip_routine_desc,
                iconRes = R.drawable.ic_routine,
                category = TipCategory.HYGIENE
            ),
            Tip(
                id = 6,
                titleRes = R.string.tip_meditation_title,
                descriptionRes = R.string.tip_meditation_desc,
                iconRes = R.drawable.ic_meditation,
                category = TipCategory.RELAXATION
            ),
            Tip(
                id = 7,
                titleRes = R.string.tip_light_title,
                descriptionRes = R.string.tip_light_desc,
                iconRes = R.drawable.ic_light,
                category = TipCategory.HYGIENE
            ),
            Tip(
                id = 8,
                titleRes = R.string.tip_alcohol_title,
                descriptionRes = R.string.tip_alcohol_desc,
                iconRes = R.drawable.ic_no_alcohol,
                category = TipCategory.NUTRITION
            )
        )
    }

    private fun showTipDetails(tip: Tip) {
        val dialog = android.app.AlertDialog.Builder(requireContext())
            .setTitle(getString(tip.titleRes))
            .setMessage(getString(tip.descriptionRes))
            .setPositiveButton("OK", null)
            .setNeutralButton("Partager") { _, _ ->
                shareTip(tip)
            }
            .create()

        dialog.show()
    }

    private fun shareTip(tip: Tip) {
        val title = getString(tip.titleRes)
        val description = getString(tip.descriptionRes)
        val shareText = "$title\n\n$description\n\n- Partagé depuis SleepWell"

        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, title)
        }

        startActivity(Intent.createChooser(shareIntent, "Partager le conseil"))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}