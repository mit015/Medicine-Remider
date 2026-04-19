package com.example.medicalreminder

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.CheckBox
import androidx.recyclerview.widget.RecyclerView
import com.example.medicalreminder.db.AppDatabase
import com.example.medicalreminder.db.Medicine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MedicineAdapter(
    private var medicines: List<Medicine>,
    private var currentDate: String = "",
    private val onStatusChanged: (() -> Unit)? = null
) : RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder>() {

    class MedicineViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgMedicineItem: ImageView = view.findViewById(R.id.imgMedicineItem)
        val tvName: TextView           = view.findViewById(R.id.tvMedicineName)
        val tvDosageTime: TextView     = view.findViewById(R.id.tvDosageTime)
        val tvAmBadge: TextView        = view.findViewById(R.id.tvAmBadge)
        val tvPmBadge: TextView        = view.findViewById(R.id.tvPmBadge)
        val tvTimeBadge: TextView      = view.findViewById(R.id.tvTimeBadge)
        val tvDateRange: TextView      = view.findViewById(R.id.tvDateRange)
        val cbTaken: CheckBox          = view.findViewById(R.id.cbTaken)
        val tvStock: TextView          = view.findViewById(R.id.tvStock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicineViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_medicine, parent, false)
        return MedicineViewHolder(view)
    }

    override fun onBindViewHolder(holder: MedicineViewHolder, position: Int) {
        val medicine = medicines[position]

        holder.tvName.text = medicine.name
        holder.tvDosageTime.text = "${medicine.dosage}  •  ${medicine.type}  •  ${medicine.reminder}"

        if (medicine.isStockTracking) {
            holder.tvStock.visibility = View.VISIBLE
            holder.tvStock.text = "Stock: ${medicine.totalStock}"
            holder.tvStock.setTextColor(if (medicine.totalStock <= 5) Color.RED else Color.GRAY)
        } else {
            holder.tvStock.visibility = View.GONE
        }

        // AM/PM visibility
        holder.tvAmBadge.visibility = if (medicine.amTime.isNotEmpty()) View.VISIBLE else View.GONE
        if (medicine.amTime.isNotEmpty()) holder.tvAmBadge.text = "🌅 AM ${medicine.amTime}"

        holder.tvPmBadge.visibility = if (medicine.pmTime.isNotEmpty()) View.VISIBLE else View.GONE
        if (medicine.pmTime.isNotEmpty()) holder.tvPmBadge.text = "🌆 PM ${medicine.pmTime}"

        holder.tvTimeBadge.visibility = if (medicine.amTime.isEmpty() && medicine.pmTime.isEmpty() && medicine.time.isNotEmpty()) View.VISIBLE else View.GONE
        if (holder.tvTimeBadge.visibility == View.VISIBLE) holder.tvTimeBadge.text = "⏰ ${medicine.time}"

        if (medicine.startDate.isNotEmpty()) {
            val endPart = if (medicine.endDate.isNotEmpty()) " → ${medicine.endDate}" else " → ∞"
            holder.tvDateRange.text = "📅 ${medicine.startDate}$endPart"
            holder.tvDateRange.visibility = View.VISIBLE
        } else {
            holder.tvDateRange.visibility = View.GONE
        }

        if (!medicine.imageUri.isNullOrEmpty()) {
            try {
                holder.imgMedicineItem.setImageURI(Uri.parse(medicine.imageUri))
                holder.imgMedicineItem.imageTintList = null
            } catch (e: Exception) {
                holder.imgMedicineItem.setImageResource(R.drawable.medicine)
            }
        } else {
            holder.imgMedicineItem.setImageResource(R.drawable.medicine)
        }

        holder.itemView.setOnClickListener {
            val intent = Intent(it.context, AddMedicineActivity::class.java)
            intent.putExtra("MEDICINE_ID", medicine.id)
            it.context.startActivity(intent)
        }

        if (currentDate.isNotEmpty()) {
            holder.cbTaken.visibility = View.VISIBLE
            holder.cbTaken.setOnCheckedChangeListener(null)
            val isTaken = TakenStatusManager.isTaken(holder.itemView.context, currentDate, medicine.id)
            holder.cbTaken.isChecked = isTaken

            holder.cbTaken.setOnCheckedChangeListener { _, isChecked ->
                TakenStatusManager.markTaken(holder.itemView.context, currentDate, medicine.id, isChecked) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val db = AppDatabase.getDatabase(holder.itemView.context)
                        val updatedMed = db.medicineDao().getMedicineById(medicine.id)
                        withContext(Dispatchers.Main) {
                            if (updatedMed != null) {
                                val mutableList = medicines.toMutableList()
                                mutableList[position] = updatedMed
                                medicines = mutableList
                                notifyItemChanged(position)
                                onStatusChanged?.invoke()
                            }
                        }
                    }
                }
            }
        } else {
            holder.cbTaken.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = medicines.size

    fun updateData(newMedicines: List<Medicine>, date: String = "") {
        this.medicines = newMedicines
        if (date.isNotEmpty()) this.currentDate = date
        notifyDataSetChanged()
    }
}
