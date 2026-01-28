package com.example.project_bp4

import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*

class TambahJadwalActivity : AppCompatActivity() {

    private var tanggalTerpilih: String = ""
    private var currentUsername: String? = null
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.tambah_jadwal)

        dbHelper = DatabaseHelper(this)

        // 1. Ambil Session Username dan Tanggal dari Intent
        currentUsername = intent.getStringExtra("USER_SESSION")
        val dateFromMain = intent.getStringExtra("SELECTED_DATE")

        val calendarInput = findViewById<CalendarView>(R.id.calendarTambah)
        val etNama = findViewById<EditText>(R.id.etNamaOlahraga)
        val etWaktu = findViewById<EditText>(R.id.etWaktu)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        // Set tanggal default dari apa yang dipilih di MainActivity
        if (dateFromMain != null) {
            tanggalTerpilih = dateFromMain
            // Optional: Mengatur posisi kalender ke tanggal tersebut
        } else {
            val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            tanggalTerpilih = sdf.format(Date())
        }

        // 2. Mengambil tanggal saat user mengklik kalender (Gunakan format d/M/yyyy agar sama dengan Main)
        calendarInput.setOnDateChangeListener { _, year, month, dayOfMonth ->
            tanggalTerpilih = "$dayOfMonth/${month + 1}/$year"
        }

        // 3. Logika tombol TAMBAHKAN dengan SQLite
        btnSubmit.setOnClickListener {
            val namaOlahraga = etNama.text.toString()
            val waktuOlahraga = etWaktu.text.toString()

            if (namaOlahraga.isNotEmpty() && waktuOlahraga.isNotEmpty() && currentUsername != null) {

                // SIMPAN KE DATABASE SQLITE (Sertakan currentUsername sebagai Owner)
                val hasil = dbHelper.tambahJadwal(
                    namaOlahraga,
                    tanggalTerpilih,
                    waktuOlahraga,
                    currentUsername!!
                )

                if (hasil != -1L) {
                    Toast.makeText(this, "Jadwal berhasil disimpan!", Toast.LENGTH_SHORT).show()

                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this, "Gagal menyimpan ke Database", Toast.LENGTH_SHORT).show()
                }

            } else {
                Toast.makeText(this, "Tolong isi semua data!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}