package com.example.project_bp4

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.text.SimpleDateFormat
import java.util.*

object AlarmScheduler {

    fun scheduleNotification(
        context: Context,
        jadwal: Jadwal,
        minutesBeforeEvent: Int = 0
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("NAMA_OLAHRAGA", jadwal.namaOlahraga)
            putExtra("WAKTU", jadwal.waktu)
            putExtra("NOTIFICATION_ID", jadwal.id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            jadwal.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            // Parse tanggal dan waktu jadwal
            val dateTimeString = "${jadwal.tanggal} ${jadwal.waktu}"
            val sdf = SimpleDateFormat("d/M/yyyy HH:mm", Locale.getDefault())
            val jadwalTime = sdf.parse(dateTimeString)

            if (jadwalTime != null) {
                // Notifikasi muncul tepat pada waktu jadwal (tidak dikurangi)
                val notificationTime = Calendar.getInstance().apply {
                    time = jadwalTime
                    if (minutesBeforeEvent > 0) {
                        add(Calendar.MINUTE, -minutesBeforeEvent)
                    }
                }

                val currentTime = System.currentTimeMillis()
                val notificationTimeMillis = notificationTime.timeInMillis

                // Hanya set alarm jika waktu notifikasi belum lewat
                if (notificationTimeMillis > currentTime) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        notificationTimeMillis,
                        pendingIntent
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun cancelNotification(context: Context, jadwalId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            jadwalId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }
}

