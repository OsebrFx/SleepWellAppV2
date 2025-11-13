package com.sleepwell.ui.main.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.sleepwell.data.local.SleepDatabase
import com.sleepwell.databinding.FragmentProfileBinding
import com.sleepwell.ui.auth.AuthActivity
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var database: SleepDatabase

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        database = SleepDatabase.getDatabase(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadUserData()
        setupListeners()
    }

    private fun loadUserData() {
        database.userDao().getUser().observe(viewLifecycleOwner) { user ->
            user?.let {
                binding.tvUsername.text = it.username
                binding.tvEmail.text = it.email
                binding.tvBirthDate.text = it.birthDate
            }
        }

        // Load stats
        viewLifecycleOwner.lifecycleScope.launch {
            val allSessions = database.sleepSessionDao().getAllSessions().value ?: emptyList()

            val totalHours = allSessions.sumOf { it.duration } / 60
            val avgQuality = if (allSessions.isNotEmpty()) {
                allSessions.map { it.quality }.average().toInt()
            } else 0

            binding.tvTotalSleep.text = "${totalHours}h"
            binding.tvAvgQuality.text = "$avgQuality%"
            binding.tvTotalSessions.text = "${allSessions.size}"
        }

        // Load preferences
        val prefs = requireActivity().getSharedPreferences("app_prefs", 0)
        binding.switchNotifications.isChecked = prefs.getBoolean("notifications_enabled", true)

        val isDarkMode = prefs.getBoolean("dark_mode", false)
        binding.switchDarkMode.isChecked = isDarkMode
    }

    private fun setupListeners() {
        // Dark mode
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            requireActivity().getSharedPreferences("app_prefs", 0)
                .edit()
                .putBoolean("dark_mode", isChecked)
                .apply()

            AppCompatDelegate.setDefaultNightMode(
                if (isChecked) AppCompatDelegate.MODE_NIGHT_YES
                else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Notifications
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            requireActivity().getSharedPreferences("app_prefs", 0)
                .edit()
                .putBoolean("notifications_enabled", isChecked)
                .apply()

            Toast.makeText(
                context,
                if (isChecked) "Notifications activées" else "Notifications désactivées",
                Toast.LENGTH_SHORT
            ).show()
        }

        // Language selector
        binding.btnLanguage.setOnClickListener {
            showLanguageDialog()
        }

        // Export data
        binding.btnExport.setOnClickListener {
            exportData()
        }

        // Logout
        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }

        // Edit profile
        binding.btnEditProfile.setOnClickListener {
            Toast.makeText(context, "Fonctionnalité bientôt disponible", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("Français", "English", "العربية")
        val languageCodes = arrayOf("fr", "en", "ar")

        val currentLang = requireActivity().getSharedPreferences("app_prefs", 0)
            .getString("language", "fr")
        val currentIndex = languageCodes.indexOf(currentLang)

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Choisir la langue")
            .setSingleChoiceItems(languages, currentIndex) { dialog, which ->
                val selectedLang = languageCodes[which]

                requireActivity().getSharedPreferences("app_prefs", 0)
                    .edit()
                    .putString("language", selectedLang)
                    .apply()

                // Change locale
                changeLocale(selectedLang)
                dialog.dismiss()

                // Restart activity
                requireActivity().recreate()
            }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun changeLocale(languageCode: String) {
        val locale = when (languageCode) {
            "ar" -> java.util.Locale("ar")
            "en" -> java.util.Locale.ENGLISH
            else -> java.util.Locale.FRENCH
        }

        java.util.Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)

        if (languageCode == "ar") {
            config.setLayoutDirection(locale)
        }

        resources.updateConfiguration(config, resources.displayMetrics)
    }

    private fun exportData() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val sessions = database.sleepSessionDao().getAllSessions().value ?: emptyList()

                if (sessions.isEmpty()) {
                    Toast.makeText(context, "Aucune donnée à exporter", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val csv = buildString {
                    appendLine("Date,Heure début,Heure fin,Durée (min),Qualité (%)")
                    sessions.forEach { session ->
                        val date = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                            .format(java.util.Date(session.startTime))
                        val startTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                            .format(java.util.Date(session.startTime))
                        val endTime = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                            .format(java.util.Date(session.endTime))

                        appendLine("$date,$startTime,$endTime,${session.duration},${session.quality}")
                    }
                }

                // Share CSV
                val shareIntent = Intent().apply {
                    action = Intent.ACTION_SEND
                    type = "text/csv"
                    putExtra(Intent.EXTRA_TEXT, csv)
                    putExtra(Intent.EXTRA_SUBJECT, "Données de sommeil - SleepWell")
                }

                startActivity(Intent.createChooser(shareIntent, "Exporter les données"))

            } catch (e: Exception) {
                Toast.makeText(context, "Erreur lors de l'export: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showLogoutDialog() {
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Déconnexion")
            .setMessage("Êtes-vous sûr de vouloir vous déconnecter?")
            .setPositiveButton("Oui") { _, _ ->
                logout()
            }
            .setNegativeButton("Non", null)
            .show()
    }

    private fun logout() {
        requireActivity().getSharedPreferences("app_prefs", 0)
            .edit()
            .putBoolean("is_logged_in", false)
            .remove("user_email")
            .apply()

        startActivity(Intent(activity, AuthActivity::class.java))
        activity?.finish()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}