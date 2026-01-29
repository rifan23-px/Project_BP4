package com.example.project_bp4

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val namaOlahraga = intent.getStringExtra("NAMA_OLAHRAGA") ?: "Olahraga"
        val waktu = intent.getStringExtra("WAKTU") ?: ""
        val notificationId = intent.getIntExtra("NOTIFICATION_ID", 0)

        val title = "Waktunya Olahraga!"
        val message = "$namaOlahraga dimulai sekarang pukul $waktu. Ayo mulai!"

        NotificationHelper.showNotification(context, notificationId, title, message)
    }
}

