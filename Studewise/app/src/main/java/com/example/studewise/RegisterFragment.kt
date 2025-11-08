package com.example.studewise

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.studewise.databinding.FragmentRegisterBinding
import com.google.android.material.snackbar.Snackbar

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        databaseHelper = DatabaseHelper(requireContext())

        setupClickListeners()
        setupTextWatchers()
        setupTermsAndConditions()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()
            val displayName = binding.etDisplayName.text.toString().trim()

            if (validateInput(email, password, confirmPassword, displayName)) {
                registerUser(email, password, displayName)
            }
        }

        binding.tvLogin.setOnClickListener {
            findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
        }
    }

    private fun setupTextWatchers() {
        // Clear errors when user starts typing
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                clearErrors()
            }
        }

        binding.etDisplayName.addTextChangedListener(textWatcher)
        binding.etEmail.addTextChangedListener(textWatcher)
        binding.etPassword.addTextChangedListener(textWatcher)
        binding.etConfirmPassword.addTextChangedListener(textWatcher)
    }

    private fun setupTermsAndConditions() {
        // Use the correct ID from the layout
        binding.tvTerms.setOnClickListener {
            showTermsSnackbar()
        }
    }

    private fun clearErrors() {
        binding.etDisplayName.error = null
        binding.etEmail.error = null
        binding.etPassword.error = null
        binding.etConfirmPassword.error = null
    }

    private fun validateInput(
        email: String,
        password: String,
        confirmPassword: String,
        displayName: String
    ): Boolean {
        var isValid = true

        if (displayName.isEmpty()) {
            binding.etDisplayName.error = "Please enter your name"
            isValid = false
        } else if (displayName.length < 2) {
            binding.etDisplayName.error = "Name must be at least 2 characters"
            isValid = false
        }

        if (email.isEmpty()) {
            binding.etEmail.error = "Please enter email address"
            isValid = false
        } else if (!isValidEmail(email)) {
            binding.etEmail.error = "Please enter a valid email address"
            isValid = false
        }

        if (password.isEmpty()) {
            binding.etPassword.error = "Please enter password"
            isValid = false
        } else if (password.length < 6) {
            binding.etPassword.error = "Password must be at least 6 characters"
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            binding.etConfirmPassword.error = "Please confirm your password"
            isValid = false
        } else if (confirmPassword != password) {
            binding.etConfirmPassword.error = "Passwords do not match"
            isValid = false
        }

        return isValid
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun registerUser(email: String, password: String, displayName: String) {
        // Show loading state
        binding.btnRegister.isEnabled = false
        binding.btnRegister.text = "Creating Account..."

        // Simulate network delay for better UX
        binding.root.postDelayed({
            val result = databaseHelper.addUser(email, password, displayName)

            if (result != -1L) {
                showSuccessMessage("Account created successfully!")
                binding.root.postDelayed({
                    findNavController().navigate(R.id.action_registerFragment_to_loginFragment)
                }, 1500)
            } else {
                showErrorMessage("Registration failed. Email may already exist.")
                binding.btnRegister.isEnabled = true
                binding.btnRegister.text = "Register"
            }
        }, 1000)
    }

    private fun showSuccessMessage(message: String) {
        val snackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
        snackbar.setBackgroundTint(ContextCompat.getColor(requireContext(), R.color.success_green))
        snackbar.show()
    }

    private fun showErrorMessage(message: String) {
        val snackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
        snackbar.setBackgroundTint(ContextCompat.getColor(requireContext(), R.color.error_red))
        snackbar.show()
    }

    private fun showTermsSnackbar() {
        val snackbar = Snackbar.make(binding.root, "Terms & Conditions will be shown here", Snackbar.LENGTH_SHORT)
        snackbar.setBackgroundTint(ContextCompat.getColor(requireContext(), R.color.primary_color))
        snackbar.show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}