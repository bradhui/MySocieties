package com.mysocieties.mysocieties

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class LoginFragment : Fragment() {

    private val viewModel: LoginViewModel by viewModels()

    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var registerTextView: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        emailEditText = view.findViewById(R.id.editTextEmail)
        passwordEditText = view.findViewById(R.id.editTextPassword)
        loginButton = view.findViewById(R.id.buttonLogin)
        registerTextView = view.findViewById(R.id.textViewRegister)
        progressBar = view.findViewById(R.id.progressBar)

        viewModel.loginState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is LoginViewModel.LoginState.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    loginButton.isEnabled = false
                }
                is LoginViewModel.LoginState.Success -> {
                    progressBar.visibility = View.GONE
                    loginButton.isEnabled = true

                    val currentUser = FirebaseAuth.getInstance().currentUser
                    if (currentUser != null) {
                        // Set UID
                        SessionManager.userId = currentUser.uid

                        // Fetch name from Firebase DB
                        FirebaseDatabase.getInstance()
                            .getReference("students")
                            .child(currentUser.uid)
                            .get()
                            .addOnSuccessListener { snapshot ->
                                SessionManager.userName =
                                    snapshot.child("name").getValue(String::class.java) ?: "Unknown"

                                // Now launch MainActivity after we have UID + name
                                val intent = Intent(requireContext(), MainActivity::class.java)
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                            }
                            .addOnFailureListener {
                                SessionManager.userName = "Unknown"
                                val intent = Intent(requireContext(), MainActivity::class.java)
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                            }
                    }
                    /*
                    // Launch MainActivity and close AuthActivity entirely
                    val intent = Intent(requireContext(), MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)

                     */
                }
                is LoginViewModel.LoginState.Error -> {
                    progressBar.visibility = View.GONE
                    loginButton.isEnabled = true
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                }
                is LoginViewModel.LoginState.Idle -> {
                    progressBar.visibility = View.GONE
                    loginButton.isEnabled = true
                }
            }
        }

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            if (email.isEmpty()) { emailEditText.error = "Email is required"; return@setOnClickListener }
            if (password.isEmpty()) { passwordEditText.error = "Password is required"; return@setOnClickListener }
            viewModel.signIn(email, password)
        }

        registerTextView.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }
    }
}
