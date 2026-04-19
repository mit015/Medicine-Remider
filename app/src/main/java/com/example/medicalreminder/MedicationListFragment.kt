package com.example.medicalreminder

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.Medicine
import kotlinx.coroutines.launch

class MedicationListFragment : Fragment() {

    private lateinit var rvMedicines: RecyclerView
    private lateinit var etSearch: EditText
    private lateinit var btnBack: ImageView
    private lateinit var adapter: MedicineAdapter
    private var allMedicines: List<Medicine> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_medication_list, container, false)

        rvMedicines = view.findViewById(R.id.rvMedicines)
        etSearch    = view.findViewById(R.id.etSearch)
        btnBack     = view.findViewById(R.id.btnBack)

        // Force LinearLayoutManager here
        rvMedicines.layoutManager = LinearLayoutManager(requireContext())
        adapter = MedicineAdapter(emptyList())
        rvMedicines.adapter = adapter

        loadMedicines()

        btnBack.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(HomeFragment())
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterMedicines(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        return view
    }

    override fun onResume() {
        super.onResume()
        loadMedicines()
    }

    // ── Public reload (called from HomeActivity.onResume) ────────────────────
    fun reloadMedicines() {
        loadMedicines()
    }

    private fun loadMedicines() {
        val db = AppDatabase.getDatabase(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                allMedicines = db.medicineDao().getAllMedicines()
                Log.d("MedListFrag", "Medicines count: ${allMedicines.size}")
                adapter.updateData(allMedicines)
            } catch (e: Exception) {
                Log.e("MedListFrag", "Error: ${e.message}")
            }
        }
    }

    private fun filterMedicines(query: String) {
        val filtered = allMedicines.filter {
            it.name.contains(query, ignoreCase = true)
        }
        adapter.updateData(filtered)
    }
}
