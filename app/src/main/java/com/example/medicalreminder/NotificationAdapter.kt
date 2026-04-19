package com.example.medicalreminder

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.recyclerview.widget.RecyclerView

data class NotificationItem(
    val name: String,
    val description: String,
    val iconRes: Int = R.drawable.medicine,
    val imageUri: String? = null,
    var isEnabled: Boolean = true
)

class NotificationAdapter(private val items: List<NotificationItem>) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivIcon: ImageView = view.findViewById(R.id.ivMedicineIcon)
        val tvName: TextView = view.findViewById(R.id.tvMedicineName)
        val tvDesc: TextView = view.findViewById(R.id.tvMedicineDesc)
        val switch: SwitchCompat = view.findViewById(R.id.switchNotification)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvDesc.text = item.description

        // Load custom image if available, else fallback to default icon
        if (!item.imageUri.isNullOrEmpty()) {
            try {
                holder.ivIcon.setImageURI(Uri.parse(item.imageUri))
                holder.ivIcon.imageTintList = null
            } catch (e: Exception) {
                holder.ivIcon.setImageResource(item.iconRes)
            }
        } else {
            holder.ivIcon.setImageResource(item.iconRes)
        }

        holder.switch.isChecked = item.isEnabled

        holder.switch.setOnCheckedChangeListener { _, isChecked ->
            item.isEnabled = isChecked
        }
    }

    override fun getItemCount(): Int = items.size
}
