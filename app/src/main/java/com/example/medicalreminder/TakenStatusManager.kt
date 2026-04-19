package com.example.medicalreminder

import android.content.Context
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.MedicineHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object TakenStatusManager {
    private const val PREFS_NAME = "MedicineHistory"

    // Keep SharedPreferences for UI immediate state if needed, but primary source should be DB for reports
    fun markTaken(context: Context, date: String, medicineId: Int, isTaken: Boolean, onComplete: (() -> Unit)? = null) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wasTaken = prefs.getBoolean("TAKEN_${date}_${medicineId}", false)
        
        prefs.edit().putBoolean("TAKEN_${date}_${medicineId}", isTaken).apply()

        // Update DB History and Stock
        val db = AppDatabase.getDatabase(context)
        CoroutineScope(Dispatchers.IO).launch {
            db.medicineDao().insertHistory(MedicineHistory(medicineId = medicineId, date = date, isTaken = isTaken))
            
            // If it was NOT taken and now IS taken -> decrease stock
            if (!wasTaken && isTaken) {
                db.medicineDao().decreaseStock(medicineId)
            } 
            // If it WAS taken and now UNCHECKED -> increase stock back
            else if (wasTaken && !isTaken) {
                db.medicineDao().increaseStock(medicineId)
            }
            
            withContext(Dispatchers.Main) {
                onComplete?.invoke()
            }
        }
    }

    fun isTaken(context: Context, date: String, medicineId: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean("TAKEN_${date}_${medicineId}", false)
    }
}
