package com.example.medicalreminder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

data class CalendarModel(
    val dateNumber: String,   // "30"
    val dayName: String,      // "Mon"
    val fullDate: String,     // "30/03/2026"
    var isSelected: Boolean = false
)

class CalendarAdapter(
    private val list: MutableList<CalendarModel>,
    private val onDateClick: (CalendarModel) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.CalendarViewHolder>() {

    private var selectedPos = list.indexOfFirst { it.isSelected }.coerceAtLeast(0)

    class CalendarViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val rootLayout: LinearLayout = view.findViewById(R.id.rootLayout)
        val tvDayName: TextView      = view.findViewById(R.id.tvDayName)
        val tvDateNumber: TextView   = view.findViewById(R.id.tvDateNumber)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalendarViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_date, parent, false)
        return CalendarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CalendarViewHolder, position: Int) {
        val item = list[position]
        holder.tvDayName.text   = item.dayName
        holder.tvDateNumber.text = item.dateNumber

        val ctx = holder.itemView.context
        if (item.isSelected) {
            holder.rootLayout.setBackgroundResource(R.drawable.bg_button)
            holder.tvDayName.setTextColor(ContextCompat.getColor(ctx, android.R.color.white))
            holder.tvDateNumber.setTextColor(ContextCompat.getColor(ctx, android.R.color.white))
        } else {
            holder.rootLayout.setBackgroundResource(R.drawable.bg_circle_transparent)
            holder.tvDayName.setTextColor(ContextCompat.getColor(ctx, android.R.color.darker_gray))
            holder.tvDateNumber.setTextColor(ContextCompat.getColor(ctx, android.R.color.black))
        }

        holder.itemView.setOnClickListener {
            val pos = holder.layoutPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            if (selectedPos == pos) return@setOnClickListener

            val old = selectedPos
            list[old].isSelected = false
            list[pos].isSelected = true
            selectedPos = pos

            notifyItemChanged(old)
            notifyItemChanged(pos)
            onDateClick(list[pos])
        }
    }

    override fun getItemCount(): Int = list.size
}
