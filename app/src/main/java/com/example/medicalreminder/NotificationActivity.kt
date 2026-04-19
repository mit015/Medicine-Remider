package com.example.medicalreminder

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medicalreminder.db.AppDatabase
import kotlinx.coroutines.launch

class NotificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnMenu = findViewById<ImageView>(R.id.btnMenu)
        val rvNotifications = findViewById<RecyclerView>(R.id.rvNotifications)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)

        btnBack.setOnClickListener { finish() }

        btnMenu.setOnClickListener {
            startActivity(Intent(this, NotificationSetActivity::class.java))
        }

        rvNotifications.layoutManager = LinearLayoutManager(this)

        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val medicines = db.medicineDao().getAllMedicines()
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
        }
    }
}
