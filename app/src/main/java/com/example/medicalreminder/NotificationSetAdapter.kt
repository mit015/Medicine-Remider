package com.example.medicalreminder

import android.content.Context
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class ToneItem(
    val name: String,
    val uri: Uri
)

class NotificationSetAdapter(
    private val context: Context,
    private val tones: List<ToneItem>
) : RecyclerView.Adapter<NotificationSetAdapter.ToneViewHolder>() {

    private var selectedPosition: Int = 0
    private var currentRingtone: Ringtone? = null
    private var playingPosition: Int = -1

    init {
        // Restore previously saved tone
        val prefs = context.getSharedPreferences("NotifPrefs", Context.MODE_PRIVATE)
        val savedUri = prefs.getString("SELECTED_TONE_URI", null)
        if (savedUri != null) {
            val idx = tones.indexOfFirst { it.uri.toString() == savedUri }
            if (idx != -1) selectedPosition = idx
        }
    }

    class ToneViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvToneName: TextView = view.findViewById(R.id.tvToneName)
        val cbTone: CheckBox    = view.findViewById(R.id.cbTone)
        val ivPlay: ImageView   = view.findViewById(R.id.ivPlay)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ToneViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification_tone, parent, false)
        return ToneViewHolder(view)
    }

    override fun onBindViewHolder(holder: ToneViewHolder, position: Int) {
        val tone = tones[position]
        holder.tvToneName.text = tone.name

        // Checkbox must NOT intercept clicks — visual only
        holder.cbTone.isChecked   = (position == selectedPosition)
        holder.cbTone.isClickable = false
        holder.cbTone.isFocusable = false

        // Play icon
        holder.ivPlay.setImageResource(
            if (playingPosition == position) android.R.drawable.ic_media_pause
            else android.R.drawable.ic_media_play
        )

        // ── Row click = select ──────────────────────────────────────
        holder.itemView.setOnClickListener {
            val pos = holder.layoutPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val old = selectedPosition
            selectedPosition = pos
            notifyItemChanged(old)
            notifyItemChanged(pos)
            saveSelectedTone(tones[pos].uri)
        }

        // ── Play button = preview ───────────────────────────────────
        holder.ivPlay.setOnClickListener {
            val pos = holder.layoutPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener

            if (playingPosition == pos && currentRingtone?.isPlaying == true) {
                stopRingtone()
            } else {
                stopRingtone()
                playRingtone(tones[pos].uri, pos)
            }
            notifyItemChanged(pos)
        }
    }

    private fun playRingtone(uri: Uri, position: Int) {
        try {
            val ringtone = RingtoneManager.getRingtone(context, uri)
            ringtone?.play()
            currentRingtone = ringtone
            playingPosition = position
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopRingtone() {
        val old = playingPosition
        currentRingtone?.stop()
        currentRingtone = null
        playingPosition = -1
        if (old != -1) notifyItemChanged(old)
    }

    fun releaseRingtone() = stopRingtone()

    private fun saveSelectedTone(uri: Uri) {
        context.getSharedPreferences("NotifPrefs", Context.MODE_PRIVATE)
            .edit()
            .putString("SELECTED_TONE_URI", uri.toString())
            .apply()
    }

    override fun getItemCount(): Int = tones.size
}
