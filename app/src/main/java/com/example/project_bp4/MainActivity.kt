package com.example.project_bp4

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.CalendarView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvJadwal: RecyclerView
    private var currentUsername: String? = null
    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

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
            val intent = Intent(this, MainActivity::class.java)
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

        if (cursor != null && cursor.count > 0) {
            // Berhasil mengambil data
            Toast.makeText(this, "Ditemukan ${cursor.count} aktivitas", Toast.LENGTH_SHORT).show()

        } else {
            // Data kosong
            Toast.makeText(this, "Tidak ada jadwal untuk $tanggal", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            muatDataJadwal(selectedDate) // Refresh data setelah input
        }
    }
}