package com.example.medicalreminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.Medicine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Fires on device boot. Re-schedules all medicine alarms because
 * AlarmManager alarms are cleared when the device reboots.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != "android.intent.action.QUICKBOOT_POWERON") return

        // Re-schedule every saved medicine's alarm from the database
        CoroutineScope(Dispatchers.IO).launch {
            val medicines = AppDatabase.getDatabase(context).medicineDao().getAllMedicines()
            medicines.forEach { medicine ->
                // AM alarm
                if (medicine.amTime.isNotEmpty()) {
                    scheduleAlarm(context, medicine, medicine.amTime, medicine.id * 10)
                }
                // PM alarm
                if (medicine.pmTime.isNotEmpty()) {
                    scheduleAlarm(context, medicine, medicine.pmTime, medicine.id * 10 + 1)
                }
                // Legacy fallback
                if (medicine.amTime.isEmpty() && medicine.pmTime.isEmpty() && medicine.time.isNotEmpty()) {
                    scheduleAlarm(context, medicine, medicine.time, medicine.id)
                }
            }
        }
    }

    private fun scheduleAlarm(context: Context, medicine: Medicine, time: String, requestCode: Int) {
        val timeParts = time.split(":")
        if (timeParts.size < 2) return

        val hour   = timeParts[0].toIntOrNull() ?: return
        val minute = timeParts[1].toIntOrNull() ?: return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= System.currentTimeMillis() - 60000) {
            calendar.add(Calendar.DATE, 1)
        }

        val alarmIntent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("MEDICINE_NAME", medicine.name)
            putExtra("MEDICINE_DOSAGE", medicine.dosage)
            putExtra("REQUEST_CODE", requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, alarmIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                    )
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent
                )
            }
        } catch (e: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
        }
    }
}
