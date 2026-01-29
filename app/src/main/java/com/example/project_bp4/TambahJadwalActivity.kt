package com.example.project_bp4

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ImageView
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
        val btnBack = findViewById<ImageView>(R.id.btnBack)

        // Set tanggal default dari apa yang dipilih di MainActivity
        if (dateFromMain != null) {
            tanggalTerpilih = dateFromMain
        } else {
            val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            tanggalTerpilih = sdf.format(Date())
        }

        // 1.5 Setup Time Picker untuk field waktu
        etWaktu.setOnClickListener {
            showTimePicker(etWaktu)
        }

        // 2. Mengambil tanggal saat user mengklik kalender
        calendarInput.setOnDateChangeListener { _, year, month, dayOfMonth ->
            tanggalTerpilih = "$dayOfMonth/${month + 1}/$year"
            Toast.makeText(this, "Tanggal dipilih: $tanggalTerpilih", Toast.LENGTH_SHORT).show()
        }

        // 3. Logika tombol TAMBAHKAN dengan validasi lengkap
        btnSubmit.setOnClickListener {
            val namaOlahraga = etNama.text.toString().trim()
            val waktuOlahraga = etWaktu.text.toString().trim()

            // Validasi input
            when {
                namaOlahraga.isEmpty() -> {
                    etNama.error = "Nama olahraga tidak boleh kosong"
                    etNama.requestFocus()
                    Toast.makeText(this, "Nama olahraga harus diisi!", Toast.LENGTH_SHORT).show()
                }
                waktuOlahraga.isEmpty() -> {
                    etWaktu.error = "Waktu tidak boleh kosong"
                    Toast.makeText(this, "Waktu harus diisi!", Toast.LENGTH_SHORT).show()
                }
                tanggalTerpilih.isEmpty() -> {
                    Toast.makeText(this, "Tanggal tidak valid!", Toast.LENGTH_SHORT).show()
                }
                currentUsername == null -> {
                    Toast.makeText(this, "Session expired, silakan login kembali", Toast.LENGTH_SHORT).show()
                    finish()
                }
                else -> {
                    // Semua validasi OK, simpan ke database
                    val hasil = dbHelper.tambahJadwal(
                        namaOlahraga,
                        tanggalTerpilih,
                        waktuOlahraga,
                        currentUsername!!
                    )

                    if (hasil != -1L) {
                        // Ambil jadwal yang baru ditambahkan untuk scheduling notifikasi
                        val jadwalBaru = dbHelper.getJadwalById(hasil.toInt())
                        if (jadwalBaru != null) {
                            // Schedule notifikasi tepat pada waktu jadwal
                            AlarmScheduler.scheduleNotification(this, jadwalBaru, 0)
                        }

                        Toast.makeText(this, "Jadwal berhasil disimpan! Notifikasi akan muncul tepat pada waktu jadwal.", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal menyimpan ke database", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Tombol Kembali
        btnBack.setOnClickListener {
            finish()
        }
    }

    private fun showTimePicker(editText: EditText) {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                // Format waktu menjadi HH:mm
                val formattedTime = String.format(Locale.getDefault(), "%02d:%02d", selectedHour, selectedMinute)
                editText.setText(formattedTime)
                editText.error = null // Hilangkan error jika ada
            },
            hour,
            minute,
            true // 24 hour format
        )

        timePickerDialog.setTitle("Pilih Waktu")
        timePickerDialog.show()
    }
}