package com.example.medicalreminder

import android.content.Context
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.example.medicalreminder.db.AppDatabase
import kotlinx.coroutines.launch

class SettingsActivity : AppCompatActivity() {

    private lateinit var switchMedReminder: Switch
    private lateinit var switchSound: Switch
    private lateinit var switchVibration: Switch
    private lateinit var switchDarkMode: Switch
    private lateinit var rgReminderTime: RadioGroup
    private lateinit var btnSaveSettings: CardView
    private lateinit var cardClearData: CardView
    private lateinit var cardPrivacy: CardView
    private lateinit var cardTerms: CardView
    private lateinit var cardLanguage: CardView
    private lateinit var btnBack: android.widget.ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Initialize Views
        btnBack          = findViewById(R.id.btnBack)
        switchMedReminder= findViewById(R.id.switchMedReminder)
        switchSound      = findViewById(R.id.switchSound)
        switchVibration  = findViewById(R.id.switchVibration)
        switchDarkMode   = findViewById(R.id.switchDarkMode)
        rgReminderTime   = findViewById(R.id.rgReminderTime)
        btnSaveSettings  = findViewById(R.id.btnSaveSettings)
        cardClearData    = findViewById(R.id.cardClearData)
        cardPrivacy      = findViewById(R.id.cardPrivacy)
        cardTerms        = findViewById(R.id.cardTerms)
        cardLanguage     = findViewById(R.id.cardLanguage)

        // Load saved settings
        loadSettings()

        // Back button
        btnBack.setOnClickListener { finish() }

        // Save settings button
        btnSaveSettings.setOnClickListener {
            saveSettings()
        }

        // Clear all medicine data
        cardClearData.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Clear All Data")
                .setMessage("Are you sure you want to delete all medicine records? This cannot be undone.")
                .setPositiveButton("Yes, Delete") { _, _ ->
                    clearAllMedicineData()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Language selector
        cardLanguage.setOnClickListener {
            val languages = arrayOf("English", "Gujarati", "Hindi")
            AlertDialog.Builder(this)
                .setTitle("Select Language")
                .setItems(languages) { _, which ->
                    val selectedLang = languages[which]
                    val tvLanguage = findViewById<TextView>(R.id.tvLanguage)
                    tvLanguage.text = "$selectedLang ›"
                    
                    val langCode = when(selectedLang) {
                        "Gujarati" -> "gu"
                        "Hindi" -> "hi"
                        else -> "en"
                    }
                    val prefs = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE)
                    prefs.edit().putString("LANGUAGE_CODE", langCode).putString("LANGUAGE", selectedLang).apply()
                    
                    // Actually apply the locale
                    val localeList = androidx.core.os.LocaleListCompat.forLanguageTags(langCode)
                    androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(localeList)
                    
                    Toast.makeText(this, "$selectedLang selected", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        // Privacy Policy
        cardPrivacy.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage(
                    "Medical Reminder App Privacy Policy\n\n" +
                    "• We do NOT share your personal data with anyone.\n" +
                    "• All medicine data is stored locally on your device.\n" +
                    "• Profile information is saved on your device only.\n" +
                    "• We use notifications only for medicine reminders.\n\n" +
                    "Your privacy is our priority."
                )
                .setPositiveButton("OK", null)
                .show()
        }

        // Terms & Conditions
        cardTerms.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Terms & Conditions")
                .setMessage(
                    "Terms & Conditions\n\n" +
                    "1. This app is for reminder purposes only.\n" +
                    "2. Always consult your doctor before taking medicines.\n" +
                    "3. We are not responsible for any medical decisions.\n" +
                    "4. Use this app as a supplement to professional medical advice.\n\n" +
                    "By using this app, you agree to these terms."
                )
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE)

        switchMedReminder.isChecked = prefs.getBoolean("MED_REMINDER", true)
        switchSound.isChecked       = prefs.getBoolean("SOUND", true)
        switchVibration.isChecked   = prefs.getBoolean("VIBRATION", false)
        switchDarkMode.isChecked    = prefs.getBoolean("DARK_MODE", false)

        val reminderMins = prefs.getInt("REMINDER_MINS", 5)
        val radioId = when (reminderMins) {
            10   -> R.id.rb10min
            15   -> R.id.rb15min
            30   -> R.id.rb30min
            else -> R.id.rb5min
        }
        rgReminderTime.check(radioId)

        val language = prefs.getString("LANGUAGE", "English") ?: "English"
        findViewById<TextView>(R.id.tvLanguage).text = "$language ›"
    }

    private fun saveSettings() {
        val prefs = getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE)
        val reminderMins = when (rgReminderTime.checkedRadioButtonId) {
            R.id.rb10min -> 10
            R.id.rb15min -> 15
            R.id.rb30min -> 30
            else         -> 5
        }

        with(prefs.edit()) {
            putBoolean("MED_REMINDER", switchMedReminder.isChecked)
            putBoolean("SOUND",        switchSound.isChecked)
            putBoolean("VIBRATION",    switchVibration.isChecked)
            putBoolean("DARK_MODE",    switchDarkMode.isChecked)
            putInt("REMINDER_MINS",    reminderMins)
            apply()
        }

        // Apply Dark Mode
        if (switchDarkMode.isChecked) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO)
        }

        Toast.makeText(this, "Settings Saved ✓", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun clearAllMedicineData() {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val medicines = db.medicineDao().getAllMedicines()
            for (med in medicines) {
                db.medicineDao().deleteMedicine(med)
            }
            runOnUiThread {
                Toast.makeText(
                    this@SettingsActivity,
                    "All medicine data cleared!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
