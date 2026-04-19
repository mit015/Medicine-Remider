package com.example.medicalreminder

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.Medicine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    // ── Views ────────────────────────────────────────────────────────────────
    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrev: TextView
    private lateinit var btnNext: TextView
    private lateinit var tvMonth: TextView
    private lateinit var tvWeek: TextView
    private lateinit var tvDay: TextView
    private lateinit var tvGreeting: TextView
    private lateinit var tvWelcomeName: TextView
    private lateinit var etSearchHome: EditText
    private lateinit var ivNotification: ImageView
    private lateinit var rvCalendar: RecyclerView
    private lateinit var rvHomeMedicines: RecyclerView
    private lateinit var tvCompletedCount: TextView
    private lateinit var tvPendingCount: TextView
    private lateinit var imgHomeProfile: ImageView

    // ── Adapters ─────────────────────────────────────────────────────────────
    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var medicineAdapter: MedicineAdapter

    // ── State ────────────────────────────────────────────────────────────────
    private var allMedicines: List<Medicine> = emptyList()
    private var currentFilteredMedicines: List<Medicine> = emptyList()
    private var selectedDateString: String = ""   // "dd/MM/yyyy" full date

    // current reference calendar (navigates with prev/next)
    private val refCal: Calendar = Calendar.getInstance()

    // "WEEK" | "MONTH" | "DAY"
    private var currentMode: String = "WEEK"

    // ── Formatters ────────────────────────────────────────────────────────────
    private val sdfFull   = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val sdfDD     = SimpleDateFormat("dd",          Locale.getDefault())
    private val sdfDay    = SimpleDateFormat("EEE",         Locale.getDefault())
    private val sdfMonth  = SimpleDateFormat("MMMM yyyy",   Locale.getDefault())

    // ── onCreateView ──────────────────────────────────────────────────────────
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Bind views
        tvMonthYear    = view.findViewById(R.id.tvMonthYear)
        btnPrev        = view.findViewById(R.id.btnPrev)
        btnNext        = view.findViewById(R.id.btnNext)
        tvMonth        = view.findViewById(R.id.tvMonth)
        tvWeek         = view.findViewById(R.id.tvWeek)
        tvDay          = view.findViewById(R.id.tvDay)
        tvGreeting     = view.findViewById(R.id.tvGreeting)
        tvWelcomeName  = view.findViewById(R.id.tvWelcomeName)
        etSearchHome   = view.findViewById(R.id.etSearchHome)
        ivNotification = view.findViewById(R.id.ivNotification)
        rvCalendar     = view.findViewById(R.id.rvCalendar)
        rvHomeMedicines= view.findViewById(R.id.rvHomeMedicines)
        tvCompletedCount= view.findViewById(R.id.tvCompletedCount)
        tvPendingCount = view.findViewById(R.id.tvPendingCount)
        imgHomeProfile = view.findViewById(R.id.imgHomeProfile)

        // User profile data
        val prefs = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        tvWelcomeName.text = "Dear, ${prefs.getString("USERNAME", "User")}"
        
        val imageUriStr = prefs.getString("PROFILE_IMAGE_URI", null)
        if (!imageUriStr.isNullOrEmpty()) {
            try {
                imgHomeProfile.setImageURI(Uri.parse(imageUriStr))
                imgHomeProfile.imageTintList = null
            } catch (e: Exception) {
                imgHomeProfile.setImageResource(R.drawable.ic_profile)
            }
        }

        // Greeting
        setAutomaticGreeting()

        // Default selected date = today
        selectedDateString = sdfFull.format(refCal.time)

        // Medicine RecyclerView
        medicineAdapter = MedicineAdapter(emptyList(), selectedDateString) {
            updateProgress()
        }
        rvHomeMedicines.layoutManager = LinearLayoutManager(requireContext())
        rvHomeMedicines.adapter = medicineAdapter
        loadMedicinesFromDb()

        // Calendar (default Week)
        buildCalendar()

        // Search
        etSearchHome.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { applyFilters() }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Tab clicks
        tvWeek.setOnClickListener  { switchMode("WEEK")  }
        tvMonth.setOnClickListener { switchMode("MONTH") }
        tvDay.setOnClickListener   { switchMode("DAY")   }

        // Prev / Next navigation
        btnPrev.setOnClickListener { navigate(-1) }
        btnNext.setOnClickListener { navigate(+1) }

        // Notification
        ivNotification.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(NotificationFragment())
        }
        
        // Profile Image Click -> Go to Profile
        imgHomeProfile.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(ProfileFragment())
        }

        // View All
        view.findViewById<TextView>(R.id.tvViewAll).setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(MedicationListFragment())
        }

        // Mark Week tab as active initially
        highlightTab(tvWeek)

        return view
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    override fun onResume() {
        super.onResume()
        // Reload medicines every time the fragment becomes visible
        // (e.g., after returning from AddMedicineActivity)
        loadMedicinesFromDb()
    }

    // ── Mode switching ────────────────────────────────────────────────────────

    private fun switchMode(mode: String) {
        currentMode = mode
        // Reset refCal to today when switching modes
        refCal.time = Calendar.getInstance().time
        buildCalendar()
        when (mode) {
            "WEEK"  -> highlightTab(tvWeek)
            "MONTH" -> highlightTab(tvMonth)
            "DAY"   -> highlightTab(tvDay)
        }
    }

    private fun navigate(direction: Int) {
        when (currentMode) {
            "WEEK"  -> refCal.add(Calendar.WEEK_OF_YEAR, direction)
            "MONTH" -> refCal.add(Calendar.MONTH, direction)
            "DAY"   -> refCal.add(Calendar.DATE, direction)
        }
        buildCalendar()
    }

    // ── Calendar builder ──────────────────────────────────────────────────────

    private fun buildCalendar() {
        val today     = sdfFull.format(Calendar.getInstance().time)
        val calList   = ArrayList<CalendarModel>()  // MutableList needed for CalendarAdapter
        val workCal   = refCal.clone() as Calendar

        when (currentMode) {

            "WEEK" -> {
                // Move to Monday of the current week
                workCal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                // Show 7 days (Mon → Sun)
                for (i in 0 until 7) {
                    val full    = sdfFull.format(workCal.time)
                    val dateNum = sdfDD.format(workCal.time)
                    val dayName = sdfDay.format(workCal.time)
                    calList.add(CalendarModel(dateNum, dayName, full, full == selectedDateString))
                    workCal.add(Calendar.DATE, 1)
                }
                // Update header to show week range
                val weekStart = (refCal.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                }
                tvMonthYear.text = sdfMonth.format(weekStart.time)
            }

            "MONTH" -> {
                // Move to day 1 of the month
                workCal.set(Calendar.DAY_OF_MONTH, 1)
                val daysInMonth = workCal.getActualMaximum(Calendar.DAY_OF_MONTH)
                for (i in 0 until daysInMonth) {
                    val full    = sdfFull.format(workCal.time)
                    val dateNum = sdfDD.format(workCal.time)
                    val dayName = sdfDay.format(workCal.time)
                    calList.add(CalendarModel(dateNum, dayName, full, full == selectedDateString))
                    workCal.add(Calendar.DATE, 1)
                }
                tvMonthYear.text = sdfMonth.format(refCal.time)
            }

            "DAY" -> {
                val full    = sdfFull.format(workCal.time)
                val dateNum = sdfDD.format(workCal.time)
                val dayName = sdfDay.format(workCal.time)
                calList.add(CalendarModel(dateNum, dayName, full, true))
                selectedDateString = full
                tvMonthYear.text = sdfMonth.format(workCal.time)
                applyFilters()
            }
        }

        // If no item selected yet in the new list, auto-select today or first item
        if (currentMode != "DAY" && calList.none { it.isSelected }) {
            val todayIdx = calList.indexOfFirst { it.fullDate == today }
            if (todayIdx != -1) {
                calList[todayIdx].isSelected = true
                selectedDateString = today
            } else {
                calList[0].isSelected = true
                selectedDateString = calList[0].fullDate
            }
            applyFilters()
        }

        calendarAdapter = CalendarAdapter(calList) { selected ->
            selectedDateString = selected.fullDate
            applyFilters()
        }

        rvCalendar.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvCalendar.adapter = calendarAdapter

        // Scroll to selected item
        val selIdx = calList.indexOfFirst { it.isSelected }
        if (selIdx != -1) rvCalendar.scrollToPosition(selIdx)
    }

    // ── Medicine loading & filtering ─────────────────────────────────────────

    // ── Public reload (called from HomeActivity.onResume) ────────────────────
    fun reloadMedicines() {
        loadMedicinesFromDb()
    }

    private fun loadMedicinesFromDb() {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (isAdded && context != null) {
                    allMedicines = db.medicineDao().getAllMedicines()
                    applyFilters()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun applyFilters() {
        val query = if (::etSearchHome.isInitialized) etSearchHome.text.toString().trim() else ""

        val filteredList = allMedicines.filter { med ->
            val matchesDate = isDateInRange(selectedDateString, med.startDate, med.endDate, med.date)
            val matchesQuery = query.isEmpty() || med.name.contains(query, ignoreCase = true)
            matchesDate && matchesQuery
        }
        currentFilteredMedicines = filteredList
        if (::medicineAdapter.isInitialized) {
            medicineAdapter.updateData(filteredList, selectedDateString)
            updateProgress()
        }
    }

    private fun updateProgress() {
        var completed = 0
        var pending = 0
        context?.let { ctx ->
            for (med in currentFilteredMedicines) {
                if (TakenStatusManager.isTaken(ctx, selectedDateString, med.id)) {
                    completed++
                } else {
                    pending++
                }
            }
        }
        tvCompletedCount.text = completed.toString()
        tvPendingCount.text = pending.toString()
    }

    /**
     * Returns true if [selectedDate] (dd/MM/yyyy) falls within [startDate]..[endDate].
     * Falls back to legacy day-of-month match using [legacyDay] for old records.
     */
    private fun isDateInRange(
        selectedDate: String,
        startDate: String,
        endDate: String,
        legacyDay: String
    ): Boolean {
        // If new date-range fields are set, use them
        if (startDate.isNotEmpty()) {
            return try {
                val sel   = sdfFull.parse(selectedDate)   ?: return false
                val start = sdfFull.parse(startDate)      ?: return false
                // If no end date, medicine is active from startDate onwards
                val end   = if (endDate.isNotEmpty()) sdfFull.parse(endDate) else null
                sel >= start && (end == null || sel <= end)
            } catch (e: Exception) {
                false
            }
        }
        // Legacy fallback: match full date string
        return legacyDay == selectedDate
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun setAutomaticGreeting() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        tvGreeting.text = when (hour) {
            in 0..11  -> "Good Morning ☀️"
            in 12..15 -> "Good Afternoon 🌤"
            in 16..20 -> "Good Evening 🌆"
            else      -> "Good Night 🌙"
        }
    }

    private fun highlightTab(selected: TextView) {
        val tabs = listOf(tvMonth, tvWeek, tvDay)
        tabs.forEach { tab ->
            tab.setBackgroundResource(R.drawable.bg_item_day)
            tab.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.black))
        }
        selected.setBackgroundResource(R.drawable.bg_button)
        selected.setTextColor(ContextCompat.getColor(requireContext(), android.R.color.white))
    }
}
