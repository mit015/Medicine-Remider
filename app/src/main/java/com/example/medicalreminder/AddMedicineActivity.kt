package com.example.medicalreminder

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.Medicine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class AddMedicineActivity : AppCompatActivity() {

    private lateinit var btnAddTime: Button
    private lateinit var btnAmTime: Button
    private lateinit var btnPmTime: Button
    private lateinit var btnStartDate: Button
    private lateinit var btnEndDate: Button
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView
    private lateinit var btnDelete: ImageView
    private lateinit var spinnerReminder: Spinner
    private lateinit var spinnerDosage: Spinner
    private lateinit var spinnerType: Spinner
    private lateinit var etMedicineName: EditText
    private lateinit var etDuration: EditText
    private lateinit var tvTitle: TextView
    private lateinit var imgMedicine: ImageView
    private lateinit var btnUploadPhoto: Button
    private lateinit var btnSelectDate: Button
    
    // New Stock tracking views
    private lateinit var cbTrackStock: CheckBox
    private lateinit var etTotalStock: EditText

    // ── State ─────────────────────────────────────────────────────────────────
    private var selectedTime: String  = "08:00"
    private var selectedDate: String  = ""
    private var selectedAmTime: String = ""
    private var selectedPmTime: String = ""
    private var selectedStartDate: String = ""
    private var selectedEndDate: String = ""
    private var medicineId: Int = -1
    private var selectedImageUri: Uri? = null
    private val selectedDays = mutableSetOf<String>()

    private val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    // Day views
    private lateinit var tvSun: TextView
    private lateinit var tvMon: TextView
    private lateinit var tvTue: TextView
    private lateinit var tvWed: TextView
    private lateinit var tvThu: TextView
    private lateinit var tvFri: TextView
    private lateinit var tvSat: TextView

    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { sourceUri ->
                lifecycleScope.launch(Dispatchers.IO) {
                    val savedUri = copyImageToInternalStorage(sourceUri)
                    withContext(Dispatchers.Main) {
                        selectedImageUri = savedUri ?: sourceUri
                        imgMedicine.setImageURI(selectedImageUri)
                        imgMedicine.imageTintList = null
                    }
                }
            }
        }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (!isGranted) {
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_medicine)

        checkNotificationPermission()

        // ── View binding ──────────────────────────────────────────────────────
        btnBack        = findViewById(R.id.btnBack)
        btnDelete      = findViewById(R.id.btnDelete)
        btnAddTime     = findViewById(R.id.btnAddTime)
        btnSelectDate  = findViewById(R.id.btnSelectDate)
        btnAmTime      = findViewById(R.id.btnAmTime)
        btnPmTime      = findViewById(R.id.btnPmTime)
        btnStartDate   = findViewById(R.id.btnStartDate)
        btnEndDate     = findViewById(R.id.btnEndDate)
        btnSave        = findViewById(R.id.btnSave)
        spinnerReminder= findViewById(R.id.spinnerReminder)
        spinnerDosage  = findViewById(R.id.spinnerDosage)
        spinnerType    = findViewById(R.id.spinnerType)
        etMedicineName = findViewById(R.id.etMedicineName)
        etDuration     = findViewById(R.id.etDuration)
        tvTitle        = findViewById(R.id.tvTitle)
        imgMedicine    = findViewById(R.id.imgMedicine)
        btnUploadPhoto = findViewById(R.id.btnUploadPhoto)
        
        // Stock Views
        cbTrackStock   = findViewById(R.id.cbTrackStock)
        etTotalStock   = findViewById(R.id.etTotalStock)

        // Days
        tvSun = findViewById(R.id.tvSun)
        tvMon = findViewById(R.id.tvMon)
        tvTue = findViewById(R.id.tvTue)
        tvWed = findViewById(R.id.tvWed)
        tvThu = findViewById(R.id.tvThu)
        tvFri = findViewById(R.id.tvFri)
        tvSat = findViewById(R.id.tvSat)

        setupDayClickListeners()

        btnBack.setOnClickListener { finish() }

        // ── Spinners ──────────────────────────────────────────────────────────
        val typeOptions = arrayOf("Tablet", "Capsule", "Syrup", "Injection")
        spinnerType.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, typeOptions)

        val reminderOptions = arrayOf("Once", "Twice", "Three times")
        spinnerReminder.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, reminderOptions)

        val dosageOptions = arrayOf("1 Tablet", "2 Tablets", "1 Capsule", "2 Capsules", "5ml", "10ml")
        spinnerDosage.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, dosageOptions)

        // ── Image Upload ──────────────────────────────────────────────────────
        btnUploadPhoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
        }
        
        // ── Stock Checkbox Logic ─────────────────────────────────────────────
        cbTrackStock.setOnCheckedChangeListener { _, isChecked ->
            etTotalStock.visibility = if (isChecked) View.VISIBLE else View.GONE
        }

        // ── AM Time picker ───────────────────────────────────────────────────
        btnAmTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, m ->
                selectedAmTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                btnAmTime.text = selectedAmTime
                selectedTime = selectedAmTime
            }, 8, 0, true).show()
        }

        // ── PM Time picker ───────────────────────────────────────────────────
        btnPmTime.setOnClickListener {
            val cal = Calendar.getInstance()
            TimePickerDialog(this, { _, h, m ->
                selectedPmTime = String.format(Locale.getDefault(), "%02d:%02d", h, m)
                btnPmTime.text = selectedPmTime
                if (selectedAmTime.isEmpty()) selectedTime = selectedPmTime
            }, 20, 0, true).show()
        }

        // ── Start Date picker ─────────────────────────────────────────────────
        btnStartDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                val c = Calendar.getInstance().apply { set(y, m, d) }
                selectedStartDate = sdfDate.format(c.time)
                btnStartDate.text = selectedStartDate
                selectedDate = String.format(Locale.getDefault(), "%02d", d)
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // ── End Date picker ───────────────────────────────────────────────────
        btnEndDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                val c = Calendar.getInstance().apply { set(y, m, d) }
                selectedEndDate = sdfDate.format(c.time)
                btnEndDate.text = selectedEndDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // ── Edit mode ─────────────────────────────────────────────────────────
        medicineId = intent.getIntExtra("MEDICINE_ID", -1)
        if (medicineId != -1) {
            tvTitle.text = "Edit medicine details"
            btnDelete.visibility = View.VISIBLE
            loadMedicineDetails(medicineId)
        }

        btnSave.setOnClickListener { saveMedicine() }
        btnDelete.setOnClickListener { deleteMedicine() }
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this, Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                val intent = Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                    data = Uri.parse("package:$packageName")
                }
                startActivity(intent)
            }
        }
    }

    private fun setupDayClickListeners() {
        val days = mapOf(
            tvSun to "Sun", tvMon to "Mon", tvTue to "Tue",
            tvWed to "Wed", tvThu to "Thu", tvFri to "Fri", tvSat to "Sat"
        )
        for ((view, dayName) in days) {
            view.setOnClickListener {
                if (selectedDays.contains(dayName)) {
                    selectedDays.remove(dayName)
                    view.setBackgroundResource(R.drawable.bg_item_day)
                    view.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                } else {
                    selectedDays.add(dayName)
                    view.setBackgroundResource(R.drawable.bg_button)
                    view.setTextColor(ContextCompat.getColor(this, android.R.color.white))
                }
            }
        }
    }

    private fun loadMedicineDetails(id: Int) {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val medicine = db.medicineDao().getMedicineById(id)
            medicine?.let { m ->
                etMedicineName.setText(m.name)
                etDuration.setText(m.duration)

                selectedAmTime = m.amTime
                selectedPmTime = m.pmTime
                btnAmTime.text = if (m.amTime.isNotEmpty()) m.amTime else "Not Set"
                btnPmTime.text = if (m.pmTime.isNotEmpty()) m.pmTime else "Not Set"

                selectedTime = m.time
                btnAddTime.text = "General Time: ${m.time}"

                selectedStartDate = m.startDate
                selectedEndDate   = m.endDate
                selectedDate      = m.date
                btnStartDate.text = if (m.startDate.isNotEmpty()) m.startDate else "Select"
                btnEndDate.text   = if (m.endDate.isNotEmpty()) m.endDate else "Select"
                
                // Stock Info
                cbTrackStock.isChecked = m.isStockTracking
                if (m.isStockTracking) {
                    etTotalStock.visibility = View.VISIBLE
                    etTotalStock.setText(m.totalStock.toString())
                }

                val typeOptions = arrayOf("Tablet", "Capsule", "Syrup", "Injection")
                val typePos = typeOptions.indexOf(m.type)
                if (typePos != -1) spinnerType.setSelection(typePos)

                val reminderOptions = arrayOf("Once", "Twice", "Three times")
                val remPos = reminderOptions.indexOf(m.reminder)
                if (remPos != -1) spinnerReminder.setSelection(remPos)

                val dosageOptions = arrayOf("1 Tablet", "2 Tablets", "1 Capsule", "2 Capsules", "5ml", "10ml")
                val dosPos = dosageOptions.indexOf(m.dosage)
                if (dosPos != -1) spinnerDosage.setSelection(dosPos)

                val savedDays = m.daysOfWeek.split(",")
                savedDays.forEach { day -> if (day.isNotEmpty()) selectDayProgrammatically(day) }

                m.imageUri?.let { uriStr ->
                    selectedImageUri = Uri.parse(uriStr)
                    imgMedicine.setImageURI(selectedImageUri)
                    imgMedicine.imageTintList = null
                }
            }
        }
    }

    private fun selectDayProgrammatically(day: String) {
        val view = when (day) {
            "Sun" -> tvSun; "Mon" -> tvMon; "Tue" -> tvTue
            "Wed" -> tvWed; "Thu" -> tvThu; "Fri" -> tvFri; "Sat" -> tvSat
            else  -> null
        }
        view?.let {
            selectedDays.add(day)
            it.setBackgroundResource(R.drawable.bg_button)
            it.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        }
    }

    private fun saveMedicine() {
        val name     = etMedicineName.text.toString().trim()
        val type     = spinnerType.selectedItem.toString()
        val dosage   = spinnerDosage.selectedItem.toString()
        val reminder = spinnerReminder.selectedItem.toString()
        val duration = etDuration.text.toString().trim()
        val daysStr  = selectedDays.joinToString(",")
        
        val isTracking = cbTrackStock.isChecked
        val stockCount = etTotalStock.text.toString().toIntOrNull() ?: 0

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter medicine name", Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedStartDate.isEmpty()) {
            Toast.makeText(this, "Please select a Start Date", Toast.LENGTH_SHORT).show()
            return
        }
        if (selectedAmTime.isEmpty() && selectedPmTime.isEmpty()) {
            Toast.makeText(this, "Please set at least one time (AM or PM)", Toast.LENGTH_SHORT).show()
            return
        }

        val primaryTime = if (selectedAmTime.isNotEmpty()) selectedAmTime else selectedPmTime

        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val finalStartDate = if (selectedStartDate.isEmpty()) selectedDate else selectedStartDate
            val medicine = Medicine(
                id        = if (medicineId == -1) 0 else medicineId,
                name      = name,
                dosage    = dosage,
                reminder  = reminder,
                time      = primaryTime,
                date      = selectedDate,
                type      = type,
                daysOfWeek= daysStr,
                duration  = duration,
                imageUri  = selectedImageUri?.toString(),
                amTime    = selectedAmTime,
                pmTime    = selectedPmTime,
                startDate = finalStartDate,
                endDate   = selectedEndDate,
                totalStock = stockCount,
                isStockTracking = isTracking
            )

            if (medicineId == -1) {
                val newId = db.medicineDao().insertMedicine(medicine)
                val savedMedicine = medicine.copy(id = newId.toInt())
                scheduleAllNotifications(savedMedicine)
                NotificationHelper.showMedicineAddedNotification(this@AddMedicineActivity, savedMedicine.name, primaryTime)
                Toast.makeText(this@AddMedicineActivity, "Medicine Added Successfully ✅", Toast.LENGTH_SHORT).show()
            } else {
                db.medicineDao().updateMedicine(medicine)
                cancelNotification(medicine)
                scheduleAllNotifications(medicine)
                Toast.makeText(this@AddMedicineActivity, "Medicine Updated Successfully ✅", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    private fun deleteMedicine() {
        val db = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val medicine = db.medicineDao().getMedicineById(medicineId)
            medicine?.let {
                db.medicineDao().deleteMedicine(it)
                cancelNotification(it)
                Toast.makeText(this@AddMedicineActivity, "Medicine Deleted 🗑️", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun scheduleAllNotifications(medicine: Medicine) {
        if (medicine.amTime.isNotEmpty()) {
            scheduleNotification(medicine, medicine.amTime, medicine.id * 10)
        }
        if (medicine.pmTime.isNotEmpty()) {
            scheduleNotification(medicine, medicine.pmTime, medicine.id * 10 + 1)
        }
        if (medicine.amTime.isEmpty() && medicine.pmTime.isEmpty()) {
            scheduleNotification(medicine, medicine.time, medicine.id)
        }
    }

    private fun scheduleNotification(medicine: Medicine, time: String, requestCode: Int) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("MEDICINE_NAME", medicine.name)
            putExtra("MEDICINE_DOSAGE", medicine.dosage)
            putExtra("REQUEST_CODE", requestCode)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val timeParts = time.split(":")
        if (timeParts.size < 2) return

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, timeParts[0].toIntOrNull() ?: return)
            set(Calendar.MINUTE, timeParts[1].toIntOrNull() ?: return)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= System.currentTimeMillis() - 60000) {
            calendar.add(Calendar.DATE, 1)
        }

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

    private fun copyImageToInternalStorage(sourceUri: Uri): Uri? {
        return try {
            val imagesDir = File(filesDir, "medicine_images").also { it.mkdirs() }
            val destFile  = File(imagesDir, "med_${System.currentTimeMillis()}.jpg")
            contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output -> input.copyTo(output) }
            }
            Uri.fromFile(destFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun cancelNotification(medicine: Medicine) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelSingleNotification(alarmManager, medicine.id * 10)
        cancelSingleNotification(alarmManager, medicine.id * 10 + 1)
        cancelSingleNotification(alarmManager, medicine.id)
    }

    private fun cancelSingleNotification(alarmManager: AlarmManager, requestCode: Int) {
        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this, requestCode, intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let { alarmManager.cancel(it) }
    }
}
