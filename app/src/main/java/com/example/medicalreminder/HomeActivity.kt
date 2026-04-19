package com.example.medicalreminder

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.floatingactionbutton.FloatingActionButton

class HomeActivity : AppCompatActivity() {

    private lateinit var bottomHome: ImageView
    private lateinit var bottomReports: ImageView
    private lateinit var bottomSettings: ImageView
    private lateinit var bottomProfile: ImageView
    private lateinit var fabAdd: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        bottomHome = findViewById(R.id.bottomHome)
        bottomReports = findViewById(R.id.bottomReports)
        bottomSettings = findViewById(R.id.bottomSettings)
        bottomProfile = findViewById(R.id.bottomProfile)
        fabAdd = findViewById(R.id.fabAdd)

        // Set default fragment
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
        }

        bottomHome.setOnClickListener {
            updateNavIcons(bottomHome)
            replaceFragment(HomeFragment())
        }

        bottomReports.setOnClickListener {
            updateNavIcons(bottomReports)
            replaceFragment(MedicationListFragment())
        }

        bottomSettings.setOnClickListener {
            updateNavIcons(bottomSettings)
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        bottomProfile.setOnClickListener {
            updateNavIcons(bottomProfile)
            replaceFragment(ProfileFragment())
        }

        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddMedicineActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // When returning from AddMedicineActivity, reload data in current fragment
        val current = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (current is HomeFragment) {
            current.reloadMedicines()
        } else if (current is MedicationListFragment) {
            current.reloadMedicines()
        }
    }

    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun updateNavIcons(selected: ImageView) {
        val icons = listOf(bottomHome, bottomReports, bottomSettings, bottomProfile)
        for (icon in icons) {
            if (icon == selected) {
                icon.setColorFilter(getColor(R.color.teal_700))
            } else {
                icon.setColorFilter(getColor(android.R.color.darker_gray))
            }
        }
    }
}
