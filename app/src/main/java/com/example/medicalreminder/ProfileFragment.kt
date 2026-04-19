package com.example.medicalreminder

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment

class ProfileFragment : Fragment() {

    private lateinit var imgProfile: ImageView
    private lateinit var etPatientName: EditText
    private lateinit var etAge: EditText
    private lateinit var rbMale: RadioButton
    private lateinit var rbFemale: RadioButton
    private lateinit var btnSaveProfile: CardView
    private lateinit var tvProfileSummary: TextView

    private var selectedImageUri: Uri? = null

    // Image picker launcher
    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                try {
                    // Persist permission so it works after restart
                    val contentResolver = requireContext().contentResolver
                    val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                    contentResolver.takePersistableUriPermission(it, takeFlags)

                    selectedImageUri = it
                    imgProfile.setImageURI(it)
                    imgProfile.imageTintList = null
                    saveImageUri(it.toString())
                } catch (e: Exception) {
                    e.printStackTrace()
                    // Fallback: just set it without persistence if it fails
                    selectedImageUri = it
                    imgProfile.setImageURI(it)
                    imgProfile.imageTintList = null
                    saveImageUri(it.toString())
                }
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Initialize Views
        imgProfile     = view.findViewById(R.id.imgProfile)
        etPatientName  = view.findViewById(R.id.etPatientName)
        etAge          = view.findViewById(R.id.etAge)
        rbMale         = view.findViewById(R.id.rbMale)
        rbFemale       = view.findViewById(R.id.rbFemale)
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile)
        tvProfileSummary = view.findViewById(R.id.tvProfileSummary)

        val btnNotification = view.findViewById<CardView>(R.id.btnNotification)
        val btnAppointment  = view.findViewById<CardView>(R.id.btnAppointment)
        val btnTakeMedicine = view.findViewById<CardView>(R.id.btnTakeMedicine)
        val btnSetting      = view.findViewById<CardView>(R.id.btnSetting)
        val btnLogout       = view.findViewById<CardView>(R.id.btnLogout)
        val btnBack         = view.findViewById<ImageView>(R.id.btnBack)

        // Load saved profile data on open
        loadProfile()

        // Back button
        btnBack.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(HomeFragment())
        }

        // Profile image click -> gallery
        imgProfile.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }

        // Save profile button
        btnSaveProfile.setOnClickListener {
            saveProfile()
        }

        // Notification -> NotificationFragment
        btnNotification.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(NotificationFragment())
        }

        // Doctor Appointment (Coming Soon)
        btnAppointment.setOnClickListener {
            Toast.makeText(requireContext(), "Doctor Appointment - Coming Soon!", Toast.LENGTH_SHORT).show()
        }

        // Take Medicine -> MedicationListFragment
        btnTakeMedicine.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(MedicationListFragment())
        }

        // Settings -> SettingsActivity
        btnSetting.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }

        // Logout -> clear session and go to Login
        btnLogout.setOnClickListener {
            val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            sharedPref.edit().clear().apply()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }

    private fun loadProfile() {
        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        val name = sharedPref.getString("USERNAME", "") ?: ""
        val age = sharedPref.getString("USER_AGE", "") ?: ""
        val gender = sharedPref.getString("USER_GENDER", "Male") ?: "Male"

        etPatientName.setText(name)
        etAge.setText(age)
        if (gender == "Female") rbFemale.isChecked = true else rbMale.isChecked = true

        updateProfileSummary(name, age, gender)

        val imageUriStr = sharedPref.getString("PROFILE_IMAGE_URI", null)
        if (!imageUriStr.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(imageUriStr)
                // Check if we still have permission or if it's a valid URI
                imgProfile.setImageURI(uri)
                imgProfile.imageTintList = null
            } catch (e: Exception) {
                e.printStackTrace()
                // If it fails, keep default icon
            }
        }
    }

    private fun saveProfile() {
        val name = etPatientName.text.toString().trim()
        val age  = etAge.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(requireContext(), "Please enter your name", Toast.LENGTH_SHORT).show()
            return
        }

        val gender = if (rbFemale.isChecked) "Female" else "Male"
        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("USERNAME",   name)
            putString("USER_AGE",   age)
            putString("USER_GENDER", gender)
            apply()
        }
        updateProfileSummary(name, age, gender)
        Toast.makeText(requireContext(), "Profile Saved ✓", Toast.LENGTH_SHORT).show()
    }

    private fun updateProfileSummary(name: String, age: String, gender: String) {
        if (name.isNotEmpty()) {
            val ageInfo = if (age.isNotEmpty()) "$age yrs, " else ""
            tvProfileSummary.text = "$name\n$ageInfo$gender"
            tvProfileSummary.visibility = View.VISIBLE
        } else {
            tvProfileSummary.visibility = View.GONE
        }
    }

    private fun saveImageUri(uri: String) {
        val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().putString("PROFILE_IMAGE_URI", uri).apply()
    }
}
