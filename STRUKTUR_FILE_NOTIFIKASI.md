# 📁 Struktur File Sistem Notifikasi

## File Tree (Yang Berkaitan dengan Notifikasi)

```
Project_BP4/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── AndroidManifest.xml                 [MODIFIED] ✏️
│   │       │   └── + 5 permissions
│   │       │   └── + 2 broadcast receivers
│   │       │
│   │       └── java/com/example/project_bp4/
│   │           ├── MainActivity.kt                 [MODIFIED] ✏️
│   │           │   └── + Request notification permission
│   │           │   └── + Create notification channel
│   │           │
│   │           ├── TambahJadwalActivity.kt         [MODIFIED] ✏️
│   │           │   └── + Schedule notification saat tambah jadwal
│   │           │
│   │           ├── EditJadwalActivity.kt           [MODIFIED] ✏️
│   │           │   └── + Reschedule saat edit
│   │           │   └── + Cancel saat delete
│   │           │
│   │           ├── DatabaseHelper.kt               [MODIFIED] ✏️
│   │           │   └── + getJadwalById() function
│   │           │
│   │           ├── NotificationHelper.kt           [NEW] ⭐
│   │           │   └── Object untuk helper notifikasi
│   │           │   └── createNotificationChannel()
│   │           │   └── showNotification()
│   │           │
│   │           ├── NotificationReceiver.kt         [NEW] ⭐
│   │           │   └── BroadcastReceiver
│   │           │   └── onReceive() → show notification
│   │           │
│   │           ├── AlarmScheduler.kt               [NEW] ⭐
│   │           │   └── Object untuk schedule alarm
│   │           │   └── scheduleNotification()
│   │           │   └── cancelNotification()
│   │           │
│   │           └── BootReceiver.kt                 [NEW] ⭐
│   │               └── BroadcastReceiver
│   │               └── Reschedule after reboot
│   │
│   └── build.gradle.kts                            [NO CHANGE]
│
├── PANDUAN_NOTIFIKASI.md                           [NEW] 📖
├── IMPLEMENTASI_NOTIFIKASI.md                      [NEW] 📝
└── README_NOTIFIKASI.md                            [NEW] 📄
```

## Detail Perubahan Per File

### 🆕 File Baru (4 Kotlin + 3 Markdown)

#### 1. NotificationHelper.kt
```kotlin
object NotificationHelper {
    - CHANNEL_ID, CHANNEL_NAME, CHANNEL_DESCRIPTION
    - createNotificationChannel(context)
    - showNotification(context, id, title, message)
}
```

#### 2. NotificationReceiver.kt
```kotlin
class NotificationReceiver : BroadcastReceiver {
    - onReceive() → Terima alarm & tampilkan notif
}
```

#### 3. AlarmScheduler.kt
```kotlin
object AlarmScheduler {
    - scheduleNotification(context, jadwal, minutesBeforeEvent)
      → Parse tanggal/waktu
      → Kurangi 30 menit
      → Set exact alarm
    
    - cancelNotification(context, jadwalId)
      → Cancel alarm yang sudah dijadwalkan
}
```

#### 4. BootReceiver.kt
```kotlin
class BootReceiver : BroadcastReceiver {
    - onReceive() → Listen BOOT_COMPLETED
    - rescheduleAllNotifications()
      → Ambil semua jadwal dari DB
      → Schedule ulang satu per satu
}
```

### ✏️ File yang Dimodifikasi

#### 1. AndroidManifest.xml
```xml
<!-- Permissions -->
+ <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
+ <uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
+ <uses-permission android:name="android.permission.USE_EXACT_ALARM" />
+ <uses-permission android:name="android.permission.VIBRATE" />
+ <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />

<!-- Receivers -->
+ <receiver android:name=".NotificationReceiver" />
+ <receiver android:name=".BootReceiver">
+     <intent-filter>
+         <action android:name="android.intent.action.BOOT_COMPLETED" />
+     </intent-filter>
+ </receiver>
```

#### 2. MainActivity.kt
```kotlin
+ import android.Manifest
+ import androidx.activity.result.contract.ActivityResultContracts

+ private val requestPermissionLauncher = registerForActivityResult(...)

override fun onCreate(savedInstanceState: Bundle?) {
    ...
+   NotificationHelper.createNotificationChannel(this)
    
+   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
+       requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
+   }
    ...
}
```

#### 3. TambahJadwalActivity.kt
```kotlin
if (hasil != -1L) {
+   val jadwalBaru = dbHelper.getJadwalById(hasil.toInt())
+   if (jadwalBaru != null) {
+       AlarmScheduler.scheduleNotification(this, jadwalBaru, 30)
+   }
    
    Toast.makeText(this, 
+       "Jadwal berhasil disimpan! Notifikasi akan muncul 30 menit sebelum jadwal.", 
        Toast.LENGTH_LONG).show()
    ...
}
```

#### 4. EditJadwalActivity.kt
```kotlin
// Saat Update
if (hasil > 0) {
+   AlarmScheduler.cancelNotification(this, idJadwal)
+   val jadwalUpdated = dbHelper.getJadwalById(idJadwal)
+   if (jadwalUpdated != null) {
+       AlarmScheduler.scheduleNotification(this, jadwalUpdated, 30)
+   }
    Toast.makeText(this, 
+       "Jadwal berhasil diperbarui! Notifikasi telah dijadwal ulang.", 
        Toast.LENGTH_LONG).show()
}

// Saat Delete
.setPositiveButton("Hapus") { _, _ ->
+   AlarmScheduler.cancelNotification(this, idJadwal)
    val hasil = dbHelper.hapusJadwal(idJadwal)
    if (hasil > 0) {
+       Toast.makeText(this, "Jadwal dan notifikasi berhasil dihapus", ...)
    }
}
```

#### 5. DatabaseHelper.kt
```kotlin
+ fun getJadwalById(id: Int): Jadwal? {
+     val db = this.readableDatabase
+     val cursor = db.rawQuery("SELECT * FROM tbl_jadwal WHERE id = ?", ...)
+     
+     var jadwal: Jadwal? = null
+     if (cursor.moveToFirst()) {
+         jadwal = Jadwal(
+             id = cursor.getInt(...),
+             namaOlahraga = cursor.getString(...),
+             tanggal = cursor.getString(...),
+             waktu = cursor.getString(...),
+             owner = cursor.getString(...)
+         )
+     }
+     cursor.close()
+     return jadwal
+ }
```

## Flow Diagram

### 📊 Alur Tambah Jadwal + Notifikasi

```
┌──────────────────────────────────────────────────────────────┐
│ User: Klik tombol Tambah, isi form, klik TAMBAHKAN          │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ TambahJadwalActivity: Validasi input                         │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ DatabaseHelper: Simpan ke SQLite, return ID                  │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ DatabaseHelper: getJadwalById(newId) → return Jadwal object  │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ AlarmScheduler: scheduleNotification(jadwal, 30)             │
│  - Parse tanggal: "30/1/2026" + waktu: "07:00"              │
│  - Hasil: 2026-01-30 07:00                                   │
│  - Kurangi 30 menit: 2026-01-30 06:30                       │
│  - Set AlarmManager dengan PendingIntent                     │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ AlarmManager: Jadwal alarm pada 2026-01-30 06:30            │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
                    [TUNGGU...]
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ Waktu tiba! (2026-01-30 06:30)                               │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ NotificationReceiver: onReceive() triggered                   │
│  - Ambil data dari intent: namaOlahraga, waktu, ID           │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ NotificationHelper: showNotification()                        │
│  - Build notification dengan title & message                  │
│  - Set priority HIGH, vibration, auto cancel                  │
│  - Add PendingIntent untuk buka MainActivity                  │
└────────────────────────┬─────────────────────────────────────┘
                         ▼
┌──────────────────────────────────────────────────────────────┐
│ 📱 Notifikasi muncul di status bar!                          │
│ "Jogging akan dimulai pukul 07:00. Bersiaplah!"              │
└──────────────────────────────────────────────────────────────┘
```

## Dependency Graph

```
MainActivity ────┬───> NotificationHelper.createNotificationChannel()
                 └───> Request POST_NOTIFICATIONS permission

TambahJadwalActivity ───> DatabaseHelper.tambahJadwal()
                       └─> DatabaseHelper.getJadwalById()
                       └─> AlarmScheduler.scheduleNotification()

EditJadwalActivity ──┬──> AlarmScheduler.cancelNotification()
                     ├──> DatabaseHelper.updateJadwal()
                     ├──> DatabaseHelper.getJadwalById()
                     ├──> AlarmScheduler.scheduleNotification()
                     └──> DatabaseHelper.hapusJadwal()

AlarmScheduler ───────> NotificationReceiver (via PendingIntent)

NotificationReceiver ─> NotificationHelper.showNotification()

BootReceiver ─────┬───> DatabaseHelper (read all jadwal)
                  └───> AlarmScheduler.scheduleNotification()
```

## 📊 Summary

- **Total Lines Added**: ~350 lines
- **Total Files Created**: 7 files (4 Kotlin, 3 Markdown)
- **Total Files Modified**: 5 files
- **Permissions Added**: 5 permissions
- **Broadcast Receivers**: 2 receivers
- **Time to Implement**: ~30 minutes (dengan AI assistance)

---

✅ **Status: COMPLETE & READY TO USE!**

