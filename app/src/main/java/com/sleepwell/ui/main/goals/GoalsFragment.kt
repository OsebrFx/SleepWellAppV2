package com.sleepwell.ui.main.goals

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.sleepwell.data.local.SleepDatabase
import com.sleepwell.data.model.Goal
import com.sleepwell.databinding.FragmentGoalsBinding
import kotlinx.coroutines.launch
import java.util.*

class GoalsFragment : Fragment() {

    private var _binding: FragmentGoalsBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: SleepDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGoalsBinding.inflate(inflater, container, false)
        database = SleepDatabase.getDatabase(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeGoal()
        setupListeners()
    }

    private fun observeGoal() {
        database.goalDao().getActiveGoal().observe(viewLifecycleOwner) { goal ->
            if (goal != null) {
                displayGoal(goal)
            } else {
                showEmptyState()
            }
        }

        // Calculate progress
        viewLifecycleOwner.lifecycleScope.launch {
            val weekStart = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 0)
            }.timeInMillis

            val avgDuration = database.sleepSessionDao().getAverageDuration(weekStart) ?: 0f
            val avgQuality = database.sleepSessionDao().getAverageQuality(weekStart) ?: 0f

            binding.tvCurrentAverage.text = "${(avgDuration / 60).toInt()}h ${(avgDuration % 60).toInt()}m"
            binding.tvCurrentQuality.text = "${avgQuality.toInt()}%"
        }
    }

    private fun displayGoal(goal: Goal) {
        binding.layoutGoalContent.visibility = View.VISIBLE
        binding.layoutEmptyState.visibility = View.GONE

        val hours = goal.targetDuration / 60
        val minutes = goal.targetDuration % 60

        binding.tvTargetDuration.text = "${hours}h ${minutes}m"
        binding.tvTargetQuality.text = "${goal.targetQuality}%"

        // Calculate streak
        viewLifecycleOwner.lifecycleScope.launch {
            val streak = calculateStreak()
            binding.tvStreakDays.text = "$streak"
        }
    }

    private fun showEmptyState() {
        binding.layoutGoalContent.visibility = View.GONE
        binding.layoutEmptyState.visibility = View.VISIBLE
    }

    private fun setupListeners() {
        binding.btnSetGoal.setOnClickListener {
            showGoalDialog()
        }

        binding.btnEditGoal.setOnClickListener {
            showGoalDialog()
        }
    }

    private fun showGoalDialog() {
        val dialog = android.app.AlertDialog.Builder(requireContext())
        val dialogView = layoutInflater.inflate(
            com.sleepwell.R.layout.dialog_set_goal,
            null
        )

        val etHours = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(
            com.sleepwell.R.id.et_hours
        )
        val etMinutes = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(
            com.sleepwell.R.id.et_minutes
        )
        val etQuality = dialogView.findViewById<com.google.android.material.textfield.TextInputEditText>(
            com.sleepwell.R.id.et_quality
        )

        dialog.setView(dialogView)
            .setTitle("Définir un objectif")
            .setPositiveButton("Enregistrer") { _, _ ->
                val hours = etHours.text.toString().toIntOrNull() ?: 8
                val minutes = etMinutes.text.toString().toIntOrNull() ?: 0
                val quality = etQuality.text.toString().toIntOrNull() ?: 80

                val totalMinutes = (hours * 60) + minutes

                saveGoal(totalMinutes, quality)
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun saveGoal(targetDuration: Int, targetQuality: Int) {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                // Deactivate old goals
                database.goalDao().getAllGoals().value?.forEach { goal ->
                    if (goal.isActive) {
                        database.goalDao().update(goal.copy(isActive = false, endDate = System.currentTimeMillis()))
                    }
                }

                // Create new goal
                val newGoal = Goal(
                    targetDuration = targetDuration,
                    targetQuality = targetQuality,
                    startDate = System.currentTimeMillis()
                )

                database.goalDao().insert(newGoal)
                Toast.makeText(context, "Objectif enregistré!", Toast.LENGTH_SHORT).show()

            } catch (e: Exception) {
                Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun calculateStreak(): Int {
        var streak = 0
        val calendar = Calendar.getInstance()

        for (i in 0..30) {
            calendar.add(Calendar.DAY_OF_MONTH, -1)
            val dayStart = calendar.apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
            }.timeInMillis

            val dayEnd = calendar.apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
            }.timeInMillis

            val sessions = database.sleepSessionDao().getSessionsInRange(dayStart, dayEnd)

            if (sessions.isNotEmpty()) {
                streak++
            } else {
                break
            }
        }

        return streak
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}