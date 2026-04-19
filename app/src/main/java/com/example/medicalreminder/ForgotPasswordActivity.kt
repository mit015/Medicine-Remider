package com.example.medicalreminder

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class ForgotPasswordActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.forgot_password)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val btnSend = findViewById<Button>(R.id.btnSend)

        btnBack.setOnClickListener { finish() }

        btnSend.setOnClickListener {
            val emailText = etEmail.text.toString().trim()

            when {
                emailText.isEmpty() ->
                    etEmail.error = "Please enter your email"

                !android.util.Patterns.EMAIL_ADDRESS.matcher(emailText).matches() ->
                    etEmail.error = "Enter a valid email address"

                else -> {
                    Toast.makeText(
                        this,
                        "📧 Verification code sent to $emailText",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(this, VerificationActivity::class.java))
                }
            }
        }
    }
}
