package com.example.medicalreminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medicalreminder.db.AppDatabase
import kotlinx.coroutines.launch

class NotificationFragment : Fragment() {

    private lateinit var rvNotifications: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notification, container, false)

        val btnMenu = view.findViewById<ImageView>(R.id.btnMenu)
        rvNotifications = view.findViewById(R.id.rvNotifications)
        tvEmpty = view.findViewById(R.id.tvEmpty)

        btnMenu.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(NotificationSettingFragment())
        }

        rvNotifications.layoutManager = LinearLayoutManager(requireContext())
        loadMedicinesFromDb()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadMedicinesFromDb()
    }

    private fun loadMedicinesFromDb() {
        if (!isAdded) return
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val medicines = db.medicineDao().getAllMedicines()
                if (!isAdded) return@launch
                if (medicines.isEmpty()) {
                    tvEmpty.visibility = View.VISIBLE
                    rvNotifications.visibility = View.GONE
                } else {
                    tvEmpty.visibility = View.GONE
                    rvNotifications.visibility = View.VISIBLE
                    val notificationItems = medicines.map { medicine ->
                        NotificationItem(
                            name = medicine.name,
                            description = "${medicine.dosage} • ${medicine.type} • ${medicine.time}",
                            imageUri = medicine.imageUri
                        )
                    }
                    rvNotifications.adapter = NotificationAdapter(notificationItems)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
