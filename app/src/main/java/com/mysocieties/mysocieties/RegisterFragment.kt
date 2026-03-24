package com.mysocieties.mysocieties

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth

class RegisterFragment : Fragment() {

    private val viewModel: RegisterViewModel by viewModels()

    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var usernameEditText: EditText
    private lateinit var courseEditText: EditText
    private lateinit var yearEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var registerButton: Button
    private lateinit var backToLoginButton: Button
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_register, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nameEditText = view.findViewById(R.id.editTextName)
        emailEditText = view.findViewById(R.id.editTextEmail)
        usernameEditText = view.findViewById(R.id.editTextUsername)
        courseEditText = view.findViewById(R.id.editTextCourse)
        yearEditText = view.findViewById(R.id.editTextYear)
        passwordEditText = view.findViewById(R.id.editTextPassword)
        confirmPasswordEditText = view.findViewById(R.id.editTextConfirmPassword)
        registerButton = view.findViewById(R.id.buttonRegister)
        backToLoginButton = view.findViewById(R.id.buttonBackToLogin)
        progressBar = view.findViewById(R.id.progressBar)

        viewModel.registerState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is RegisterViewModel.RegisterState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    registerButton.isEnabled = false
                }
                is RegisterViewModel.RegisterState.Success -> {
                    progressBar.visibility = View.GONE
                    registerButton.isEnabled = true
                    Toast.makeText(requireContext(), "Account created successfully!", Toast.LENGTH_SHORT).show()

                    val currentUser = FirebaseAuth.getInstance().currentUser
                    if (currentUser != null) {
                        // Store userId and userName in SessionManager
                        SessionManager.userId = currentUser.uid
                        SessionManager.userName = nameEditText.text.toString().trim()
                    }

                    // Launch MainActivity and close AuthActivity entirely
                    val intent = Intent(requireContext(), MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                is RegisterViewModel.RegisterState.Error -> {
                    progressBar.visibility = View.GONE
                    registerButton.isEnabled = true
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
                is RegisterViewModel.RegisterState.Idle -> {
                    progressBar.visibility = View.GONE
                    registerButton.isEnabled = true
                }
            }
        }

        registerButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val username = usernameEditText.text.toString().trim()
            val course = courseEditText.text.toString().trim()
            val year = yearEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()

            if (name.isEmpty()) {
                nameEditText.error = "Name is required"
                return@setOnClickListener
            }
            if (email.isEmpty()) {
                emailEditText.error = "Email is required"
                return@setOnClickListener
            }
            if (username.isEmpty()) {
                usernameEditText.error = "Username is required"
                return@setOnClickListener
            }
            if (course.isEmpty()) {
                courseEditText.error = "Course is required"
                return@setOnClickListener
            }
            if (year.isEmpty()) {
                yearEditText.error = "Year is required"
                return@setOnClickListener
            }
            if (password.length < 6) {
                passwordEditText.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            if (password != confirmPassword) {
                confirmPasswordEditText.error = "Passwords do not match"
                return@setOnClickListener
            }

            viewModel.register(email, password, name, username, course, year)
        }

        backToLoginButton.setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
