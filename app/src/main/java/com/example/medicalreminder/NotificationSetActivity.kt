package com.example.medicalreminder

import android.media.RingtoneManager
import android.os.Bundle
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotificationSetActivity : AppCompatActivity() {

    private var adapter: NotificationSetAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_set)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val rvTones = findViewById<RecyclerView>(R.id.rvTones)

        btnBack.setOnClickListener { finish() }

        val tones = loadSystemRingtones()
        adapter = NotificationSetAdapter(this, tones)
        rvTones.layoutManager = LinearLayoutManager(this)
        rvTones.adapter = adapter
    }

    override fun onPause() {
        super.onPause()
        adapter?.releaseRingtone()
    }

    private fun loadSystemRingtones(): List<ToneItem> {
        val manager = RingtoneManager(this).apply {
            setType(RingtoneManager.TYPE_RINGTONE)
        }
        val cursor = manager.cursor
        val list = mutableListOf<ToneItem>()
        if (cursor != null) {
            while (cursor.moveToNext()) {
                val name = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                val uri  = manager.getRingtoneUri(cursor.position)
                list.add(ToneItem(name, uri))
            }
        }
        // Fallback: add default notification sound if list empty
        if (list.isEmpty()) {
            val defUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            list.add(ToneItem("Default", defUri))
        }
        return list
    }
}
