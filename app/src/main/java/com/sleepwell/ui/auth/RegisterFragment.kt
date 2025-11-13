package com.sleepwell.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.sleepwell.R
import com.sleepwell.data.local.SleepDatabase
import com.sleepwell.data.model.User
import com.sleepwell.databinding.FragmentRegisterBinding
import com.sleepwell.ui.main.MainActivity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()
            val birthDate = binding.etBirthDate.text.toString()

            if (validateInput(username, email, password, confirmPassword, birthDate)) {
                performRegister(username, email, password, birthDate)
            }
        }

        binding.tvLogin.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Date picker
        binding.etBirthDate.setOnClickListener {
            showDatePicker()
        }
    }

    private fun validateInput(
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
        birthDate: String
    ): Boolean {
        return when {
            username.isEmpty() -> {
                binding.tilUsername.error = "Nom d'utilisateur requis"
                false
            }
            username.length < 3 -> {
                binding.tilUsername.error = "Nom trop court (min 3 caractères)"
                false
            }
            email.isEmpty() -> {
                binding.tilEmail.error = "Email requis"
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                binding.tilEmail.error = "Email invalide"
                false
            }
            password.isEmpty() -> {
                binding.tilPassword.error = "Mot de passe requis"
                false
            }
            password.length < 6 -> {
                binding.tilPassword.error = "Mot de passe trop court (min 6 caractères)"
                false
            }
            password != confirmPassword -> {
                binding.tilConfirmPassword.error = "Les mots de passe ne correspondent pas"
                false
            }
            birthDate.isEmpty() -> {
                binding.tilBirthDate.error = "Date de naissance requise"
                false
            }
            !isAtLeast18YearsOld(birthDate) -> {
                binding.tilBirthDate.error = "Vous devez avoir au moins 18 ans"
                Toast.makeText(context, "Vous devez avoir au moins 18 ans pour utiliser cette application", Toast.LENGTH_LONG).show()
                false
            }
            else -> {
                clearErrors()
                true
            }
        }
    }

    private fun clearErrors() {
        binding.tilUsername.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null
        binding.tilBirthDate.error = null
    }

    private fun isAtLeast18YearsOld(birthDate: String): Boolean {
        try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val birth = sdf.parse(birthDate) ?: return false

            val birthCalendar = Calendar.getInstance().apply { time = birth }
            val today = Calendar.getInstance()

            var age = today.get(Calendar.YEAR) - birthCalendar.get(Calendar.YEAR)

            if (today.get(Calendar.DAY_OF_YEAR) < birthCalendar.get(Calendar.DAY_OF_YEAR)) {
                age--
            }

            return age >= 18
        } catch (e: Exception) {
            return false
        }
    }

    private fun performRegister(username: String, email: String, password: String, birthDate: String) {
        binding.btnRegister.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val database = SleepDatabase.getDatabase(requireContext())

                // Check if email already exists
                val existingUser = database.userDao().getUserByEmail(email)
                if (existingUser != null) {
                    Toast.makeText(context, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Create new user
                val user = User(
                    username = username,
                    email = email,
                    birthDate = birthDate,
                    timezone = TimeZone.getDefault().id
                )

                database.userDao().insert(user)

                // Save preferences
                requireActivity().getSharedPreferences("app_prefs", 0)
                    .edit()
                    .putBoolean("is_logged_in", true)
                    .putString("user_email", email)
                    .apply()

                Toast.makeText(context, "Compte créé avec succès!", Toast.LENGTH_SHORT).show()

                // Navigate to main
                startActivity(Intent(activity, MainActivity::class.java))
                activity?.finish()

            } catch (e: Exception) {
                Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnRegister.isEnabled = true
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.YEAR, -18) // Default to 18 years ago

        val datePickerDialog = android.app.DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val date = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                binding.etBirthDate.setText(date)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        // Set max date to 18 years ago
        datePickerDialog.datePicker.maxDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}