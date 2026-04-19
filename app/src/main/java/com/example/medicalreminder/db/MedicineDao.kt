package com.example.medicalreminder.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface MedicineDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine): Long

    @Update
    suspend fun updateMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Query("SELECT * FROM medicines")
    suspend fun getAllMedicines(): List<Medicine>

    @Query("SELECT * FROM medicines WHERE id = :id")
    suspend fun getMedicineById(id: Int): Medicine?

    // ── Medicine History ──────────────────────────────────────────────────────
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: MedicineHistory)

    @Query("SELECT * FROM medicine_history WHERE medicineId = :medId AND date = :date LIMIT 1")
    suspend fun getHistory(medId: Int, date: String): MedicineHistory?
    
    @Query("SELECT * FROM medicine_history WHERE date = :date")
    suspend fun getHistoryByDate(date: String): List<MedicineHistory>

    @Query("UPDATE medicines SET totalStock = totalStock - 1 WHERE id = :id AND isStockTracking = 1 AND totalStock > 0")
    suspend fun decreaseStock(id: Int)
    
    @Query("UPDATE medicines SET totalStock = totalStock + 1 WHERE id = :id AND isStockTracking = 1")
    suspend fun increaseStock(id: Int)
}
