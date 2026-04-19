package com.example.medicalreminder

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.Medicine
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.launch

class MedicationListActivity : AppCompatActivity() {

    private lateinit var adapter: MedicineAdapter
    private lateinit var rvMedicines: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_medication_list)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val fabAdd = findViewById<FloatingActionButton>(R.id.fabAdd)
        rvMedicines = findViewById(R.id.rvMedicines)
        
        // Find if there is an empty view (I'll check the XML in next step, but adding a check here)
        tvEmpty = findViewById<TextView>(R.id.tvTitle) // Just using title for now to debug

        btnBack.setOnClickListener {
            finish()
        }

        fabAdd.setOnClickListener {
            startActivity(Intent(this, AddMedicineActivity::class.java))
        }

        setupRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        loadMedicines()
    }

    private fun setupRecyclerView() {
        adapter = MedicineAdapter(emptyList())
        rvMedicines.layoutManager = LinearLayoutManager(this)
        rvMedicines.setHasFixedSize(true)
        rvMedicines.adapter = adapter
    }

    private fun loadMedicines() {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            try {
                val medicines = db.medicineDao().getAllMedicines()
                Log.d("MedList", "Found ${medicines.size} medicines")
                
                if (medicines.isEmpty()) {
                    Log.d("MedList", "No medicines in DB")
                }
                
                adapter.updateData(medicines)
                adapter.notifyDataSetChanged()
            } catch (e: Exception) {
                Log.e("MedList", "Error loading: ${e.message}")
            }
        }
    }
}
