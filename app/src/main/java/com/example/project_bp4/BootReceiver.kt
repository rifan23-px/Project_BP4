package com.example.project_bp4

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.database.Cursor

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            // Reschedule semua notifikasi yang belum lewat setelah device reboot
            rescheduleAllNotifications(context)
        }
    }

    private fun rescheduleAllNotifications(context: Context) {
        val dbHelper = DatabaseHelper(context)

        // Ambil semua jadwal dari database
        // Karena kita tidak punya informasi user saat boot, kita perlu mengambil semua jadwal
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.rawQuery("SELECT * FROM tbl_jadwal", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val jadwal = dbHelper.getJadwalById(id)

                if (jadwal != null) {
                    // Schedule notifikasi tepat pada waktu jadwal
                    AlarmScheduler.scheduleNotification(context, jadwal, 0)
                }
            } while (cursor.moveToNext())
        }
        cursor.close()
    }
}

