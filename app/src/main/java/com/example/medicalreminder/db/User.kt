package com.example.medicalreminder.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String = "",
    val email: String,
    val password: String,
    val age: String = "",
    val gender: String = "Male",
    val profileImageUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
