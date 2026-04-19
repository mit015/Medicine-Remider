package com.example.medicalreminder.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicine_history")
data class MedicineHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val medicineId: Int,
    val date: String, // dd/MM/yyyy
    val isTaken: Boolean
)
