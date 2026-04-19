package com.example.medicalreminder

import android.media.RingtoneManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotificationSettingFragment : Fragment() {

    private var adapter: NotificationSetAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notification_setting, container, false)

        val btnBack = view.findViewById<ImageView>(R.id.btnBack)
        val rvTones = view.findViewById<RecyclerView>(R.id.rvTones)

        btnBack.setOnClickListener {
            (activity as? HomeActivity)?.replaceFragment(NotificationFragment())
        }

        val tones = loadSystemRingtones()
        adapter = NotificationSetAdapter(requireContext(), tones)
        rvTones.layoutManager = LinearLayoutManager(requireContext())
        rvTones.adapter = adapter

        return view
    }

    override fun onPause() {
        super.onPause()
        adapter?.releaseRingtone()
    }

    private fun loadSystemRingtones(): List<ToneItem> {
        val list = mutableListOf<ToneItem>()
        try {
            val manager = RingtoneManager(requireContext()).apply {
                setType(RingtoneManager.TYPE_RINGTONE)
            }
            val cursor = manager.cursor
            while (cursor.moveToNext()) {
                val name = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                val uri  = manager.getRingtoneUri(cursor.position)
                list.add(ToneItem(name, uri))
            }
            cursor.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        // Always ensure at least one default ringtone
        if (list.isEmpty()) {
            try {
                val defUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                list.add(ToneItem("Default", defUri))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return list
    }
}
