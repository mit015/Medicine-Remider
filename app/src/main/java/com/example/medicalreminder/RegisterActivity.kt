package com.example.medicalreminder

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.User
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etUsername        = findViewById<EditText>(R.id.etUsername)
        val etEmail           = findViewById<EditText>(R.id.etEmail)
        val etPassword        = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val cbTerms           = findViewById<CheckBox>(R.id.cbTerms)
        val btnSignUp         = findViewById<Button>(R.id.btnSignUp)
        val tvLogin           = findViewById<TextView>(R.id.tvLogin)

        btnSignUp.setOnClickListener {
            val name    = etUsername.text.toString().trim()
            val email   = etEmail.text.toString().trim()
            val pass    = etPassword.text.toString()
            val confirm = etConfirmPassword.text.toString()

            when {
                name.isEmpty() ->
                    etUsername.error = "Full name is required"

                name.length < 2 ->
                    etUsername.error = "Enter a valid name"

                email.isEmpty() ->
                    etEmail.error = "Email is required"

                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                    etEmail.error = "Enter a valid email address"

                pass.isEmpty() ->
                    etPassword.error = "Password is required"

                pass.length < 6 ->
                    etPassword.error = "Password must be at least 6 characters"

                confirm.isEmpty() ->
                    etConfirmPassword.error = "Please confirm your password"

                pass != confirm ->
                    etConfirmPassword.error = "Passwords do not match"

                !cbTerms.isChecked ->
                    Toast.makeText(this, "Please accept Terms & Privacy Policy", Toast.LENGTH_SHORT).show()

                else -> {
                    // ── Save to Room Database ──────────────────────────────
                    val db = AppDatabase.getDatabase(this)
                    lifecycleScope.launch {
                        try {
                            // Check if email already exists
                            val exists = db.userDao().isEmailExists(email)
                            if (exists > 0) {
                                runOnUiThread {
                                    etEmail.error = "Email already registered! Please login."
                                }
                                return@launch
                            }

                            // Save new user in Room DB
                            val newUser = User(
                                name     = name,
                                email    = email,
                                password = pass
                            )
                            val userId = db.userDao().registerUser(newUser)

                            // Also save to SharedPreferences for quick session access
                            val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                            prefs.edit().apply {
                                putString("USERNAME", name)
                                putString("EMAIL", email)
                                putInt("USER_ID", userId.toInt())
                                apply()
                            }

                            runOnUiThread {
                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Account created successfully! Please sign in 🎉",
                                    Toast.LENGTH_LONG
                                ).show()
                                startActivity(
                                    Intent(this@RegisterActivity, LoginActivity::class.java).apply {
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    }
                                )
                                finish()
                            }

                        } catch (e: Exception) {
                            runOnUiThread {
                                Toast.makeText(
                                    this@RegisterActivity,
                                    "Registration failed: ${e.localizedMessage}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }

        tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
