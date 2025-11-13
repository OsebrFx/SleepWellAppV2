package com.sleepwell.ui.main.dashboard

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.github.mikephil.charting.animation.Easing
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.sleepwell.R
import com.sleepwell.data.local.SleepDatabase
import com.sleepwell.data.model.SleepSession
import com.sleepwell.databinding.FragmentDashboardBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: SleepDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        database = SleepDatabase.getDatabase(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeData()
        setupFab()
    }

    private fun observeData() {
        viewLifecycleOwner.lifecycleScope.launch {
            val lastSession = database.sleepSessionDao().getLastSession()
            lastSession?.let {
                displayLastSession(it)
            }

            val weekStart = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis

            val weekEnd = System.currentTimeMillis()
            val weekSessions = database.sleepSessionDao().getSessionsInRange(weekStart, weekEnd)

            setupWeeklyChart(weekSessions)

            val avgDuration = database.sleepSessionDao().getAverageDuration(weekStart)
            val avgQuality = database.sleepSessionDao().getAverageQuality(weekStart)

            binding.tvAvgDuration.text = "${((avgDuration ?: 0f) / 60).toInt()}h ${((avgDuration ?: 0f) % 60).toInt()}m"
            binding.tvAvgQuality.text = "${avgQuality?.toInt() ?: 0}%"
        }
    }

    private fun displayLastSession(session: SleepSession) {
        binding.apply {
            tvDuration.text = session.getDurationFormatted()
            tvQuality.text = "Qualité: ${session.getQualityText()} (${session.quality}%)"

            progressQuality.progress = session.quality

            val date = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(Date(session.startTime))
            tvDate.text = date
        }
    }

    private fun setupWeeklyChart(sessions: List<SleepSession>) {
        val entries = mutableListOf<BarEntry>()
        val days = listOf("Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim")

        // Fill with data or zeros
        days.forEachIndexed { index, _ ->
            val duration = sessions.getOrNull(index)?.duration?.toFloat() ?: 0f
            entries.add(BarEntry(index.toFloat(), duration / 60f)) // Convert to hours
        }

        val dataSet = BarDataSet(entries, "Heures de sommeil").apply {
            color = Color.parseColor("#667EEA")
            valueTextColor = Color.WHITE
            valueTextSize = 12f
            setDrawValues(true)
        }

        binding.chartWeekly.apply {
            data = BarData(dataSet)
            description.isEnabled = false
            legend.isEnabled = false

            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(days)
                setDrawGridLines(false)
                textColor = Color.WHITE
                granularity = 1f
            }

            axisLeft.apply {
                textColor = Color.WHITE
                setDrawGridLines(true)
                gridColor = Color.parseColor("#40FFFFFF")
                axisMinimum = 0f
            }

            axisRight.isEnabled = false

            animateY(1000, Easing.EaseOutQuad)
            invalidate()
        }
    }

    private fun setupFab() {
        binding.fabAddSession.setOnClickListener {
            // Show dialog to add manual session
            ShowAddSessionDialog()
        }
    }

    private fun ShowAddSessionDialog() {
        // TODO: Implement dialog
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}