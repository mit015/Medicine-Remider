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

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etEmail    = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin   = findViewById<Button>(R.id.btnLogin)
        val tvForgot   = findViewById<TextView>(R.id.tvForgot)
        val tvSignUp   = findViewById<TextView>(R.id.tvSignUp)

        // ── Already logged in → go to Home ────────────────────────────────────
        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("IS_LOGGED_IN", false)) {
            navigateToHome()
            return
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val pass  = etPassword.text.toString()

            // ── Basic validation ───────────────────────────────────────────────
            when {
                email.isEmpty() -> {
                    etEmail.error = "Email is required"
                    return@setOnClickListener
                }
                !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    etEmail.error = "Enter a valid email"
                    return@setOnClickListener
                }
                pass.isEmpty() -> {
                    etPassword.error = "Password is required"
                    return@setOnClickListener
                }
                pass.length < 6 -> {
                    etPassword.error = "Password must be at least 6 characters"
                    return@setOnClickListener
                }
            }

            // ── Verify credentials in Room Database ───────────────────────────
            val db = AppDatabase.getDatabase(this)
            lifecycleScope.launch {
                try {
                    val user = db.userDao().login(email, pass)

                    runOnUiThread {
                        if (user != null) {
                            // ✅ Login success — save session
                            prefs.edit().apply {
                                putBoolean("IS_LOGGED_IN", true)
                                putString("USERNAME", user.name)
                                putString("EMAIL", user.email)
                                putInt("USER_ID", user.id)
                                putString("USER_AGE", user.age)
                                putString("USER_GENDER", user.gender)
                                user.profileImageUri?.let { putString("PROFILE_IMAGE_URI", it) }
                                apply()
                            }
                            Toast.makeText(
                                this@LoginActivity,
                                "Welcome back, ${user.name}! 👋",
                                Toast.LENGTH_SHORT
                            ).show()
                            navigateToHome()
                        } else {
                            // ❌ Invalid credentials
                            etPassword.error = "Incorrect email or password"
                            Toast.makeText(
                                this@LoginActivity,
                                "Invalid email or password ❌",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(
                            this@LoginActivity,
                            "Login error: ${e.localizedMessage}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        tvForgot.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        tvSignUp.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun navigateToHome() {
        startActivity(Intent(this, HomeActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}
