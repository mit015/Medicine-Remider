package com.example.medicalreminder

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity1 : AppCompatActivity() {

    private lateinit var btnNext: Button
    private lateinit var tvSkip: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding1)

        btnNext = findViewById(R.id.btnNext1)
        tvSkip = findViewById(R.id.tvSkip1)

        btnNext.setOnClickListener {
            startActivity(Intent(this, Onboarding2Activity::class.java))
        }

        tvSkip.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}