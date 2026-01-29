package com.example.project_bp4

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.CalendarView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvJadwal: RecyclerView
    private lateinit var jadwalAdapter: JadwalAdapter
    private var currentUsername: String? = null
    private var selectedDate: String = ""

    // Request permission launcher untuk notifikasi
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "Notifikasi diizinkan", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Notifikasi tidak diizinkan. Anda tidak akan menerima pengingat.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        // Create notification channel
        NotificationHelper.createNotificationChannel(this)

        // Request notification permission untuk Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        // 1. Ambil Session User dari Login
        currentUsername = intent.getStringExtra("USER_SESSION")

        if (currentUsername == null) {
            // Jika tidak ada session, kembali ke Login
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        // 2. Inisialisasi View berdasarkan ID di XML
        rvJadwal = findViewById(R.id.rvJadwal)
        rvJadwal.layoutManager = LinearLayoutManager(this)

        // Setup adapter dengan click listener untuk edit
        jadwalAdapter = JadwalAdapter(emptyList()) { jadwal ->
            // Ketika tombol edit diklik, pindah ke EditJadwalActivity
            val intent = Intent(this, EditJadwalActivity::class.java)
            intent.putExtra("USER_SESSION", currentUsername)
            intent.putExtra("ID_JADWAL", jadwal.id)
            intent.putExtra("NAMA_OLAHRAGA", jadwal.namaOlahraga)
            intent.putExtra("TANGGAL", jadwal.tanggal)
            intent.putExtra("WAKTU", jadwal.waktu)
            startActivityForResult(intent, 101)
        }
        rvJadwal.adapter = jadwalAdapter

        val calendarMain = findViewById<CalendarView>(R.id.calendarMain)
        val btnProfile = findViewById<ImageView>(R.id.btnProfile)
        val btnAdd = findViewById<ImageView>(R.id.btnAdd)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnLihatSemua = findViewById<TextView>(R.id.btnLihatSemua)

        // Set tanggal default ke hari ini (Format d/M/yyyy agar sinkron dengan SQLite)
        val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
        selectedDate = sdf.format(Date())

        // 3. Logika Kalender
        calendarMain.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate = "$dayOfMonth/${month + 1}/$year"
            muatDataJadwal(selectedDate)
        }

        // 4. Navigasi ke Profil
        btnProfile.setOnClickListener {
            val intent = Intent(this, ProfileActivity::class.java)
            intent.putExtra("USER_SESSION", currentUsername)
            startActivity(intent)
        }

        // 5. Navigasi ke Tambah Jadwal
        btnAdd.setOnClickListener {
            val intent = Intent(this, TambahJadwalActivity::class.java)
            intent.putExtra("USER_SESSION", currentUsername)
            intent.putExtra("SELECTED_DATE", selectedDate)
            startActivityForResult(intent, 100)
        }

        btnBack.setOnClickListener {
            finish()
        }

        btnLihatSemua.setOnClickListener {
            muatDataJadwal(null) // Ambil semua data tanpa filter tanggal
        }

        // Load data awal saat aplikasi dibuka
        muatDataJadwal(selectedDate)
    }

    private fun muatDataJadwal(tanggal: String?) {
        // Memastikan memanggil fungsi yang benar di DatabaseHelper
        val cursor = if (tanggal != null) {
            dbHelper.getJadwalByDate(tanggal, currentUsername!!)
        } else {
            dbHelper.getAllJadwalUser(currentUsername!!)
        }

        val listJadwal = mutableListOf<Jadwal>()

        if (cursor != null && cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow("id"))
                val nama = cursor.getString(cursor.getColumnIndexOrThrow("nama"))
                val tgl = cursor.getString(cursor.getColumnIndexOrThrow("tanggal"))
                val waktu = cursor.getString(cursor.getColumnIndexOrThrow("waktu"))
                val owner = cursor.getString(cursor.getColumnIndexOrThrow("username_owner"))

                listJadwal.add(Jadwal(id, nama, tgl, waktu, owner))
            } while (cursor.moveToNext())

            cursor.close()

            // Update adapter dengan data baru
            jadwalAdapter.updateData(listJadwal)
            Toast.makeText(this, "Ditemukan ${listJadwal.size} aktivitas", Toast.LENGTH_SHORT).show()
        } else {
            // Data kosong
            jadwalAdapter.updateData(emptyList())
            val pesan = if (tanggal != null) {
                "Tidak ada jadwal untuk $tanggal"
            } else {
                "Belum ada jadwal"
            }
            Toast.makeText(this, pesan, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode == 100 || requestCode == 101) && resultCode == RESULT_OK) {
            muatDataJadwal(selectedDate) // Refresh data setelah input atau edit
        }
    }
}