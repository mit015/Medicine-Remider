package com.example.medicalreminder.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dosage: String,
    val reminder: String,
    val time: String,
    val date: String = "",
    val type: String = "Tablet",
    val daysOfWeek: String = "",
    val duration: String = "",
    val imageUri: String? = null,
    val amTime: String = "",
    val pmTime: String = "",
    val startDate: String = "",
    val endDate: String = "",
    // New Stock tracking fields
    val totalStock: Int = 0,
    val isStockTracking: Boolean = false
)
