package com.example.medicalreminder

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Apply Dark Mode if enabled in settings
        val settingsPrefs = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE)
        if (settingsPrefs.getBoolean("DARK_MODE", false)) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }
        
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        if (savedInstanceState == null) {
            Handler(Looper.getMainLooper()).postDelayed({
                when {
                    // Already logged in → go straight to Home
                    prefs.getBoolean("IS_LOGGED_IN", false) -> {
                        startActivity(Intent(this, HomeActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        })
                    }
                    // First time ever → show Onboarding
                    else -> {
                        startActivity(Intent(this, OnboardingActivity::class.java))
                    }
                }
                finish()
            }, 2500)
        }
    }
}
