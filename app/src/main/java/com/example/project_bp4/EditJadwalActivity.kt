package com.example.project_bp4

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class EditJadwalActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var idJadwal: Int = -1
    private var tanggalTerpilih: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.edit_jadwal)

        dbHelper = DatabaseHelper(this)

        // 1. Inisialisasi View
        val etNama = findViewById<EditText>(R.id.etEditNama)
        val etJam = findViewById<EditText>(R.id.etEditJam)
        val calendarEdit = findViewById<CalendarView>(R.id.calendarEdit)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateJadwal)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnDelete = findViewById<ImageView>(R.id.btnDelete)

        // 2. Ambil data yang dikirim dari halaman sebelumnya (Intent)
        idJadwal = intent.getIntExtra("ID_JADWAL", -1)
        val namaLama = intent.getStringExtra("NAMA_JADWAL")
        val jamLama = intent.getStringExtra("JAM_JADWAL")
        tanggalTerpilih = intent.getStringExtra("TANGGAL_JADWAL") ?: ""

        // Tampilkan data lama ke form
        etNama.setText(namaLama)
        etJam.setText(jamLama)

        // 3. Logika Ganti Tanggal di Kalender
        calendarEdit.setOnDateChangeListener { _, year, month, dayOfMonth ->
            tanggalTerpilih = "$dayOfMonth/${month + 1}/$year"
        }

        // 4. Tombol Update (Simpan Perubahan)
        btnUpdate.setOnClickListener {
            val namaBaru = etNama.text.toString()
            val jamBaru = etJam.text.toString()

            if (namaBaru.isNotEmpty() && jamBaru.isNotEmpty()) {
                val hasil = dbHelper.updateJadwal(idJadwal, namaBaru, tanggalTerpilih, jamBaru)
                if (hasil > 0) {
                    Toast.makeText(this, "Jadwal diperbarui!", Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    Toast.makeText(this, "Gagal memperbarui", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Data tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            }
        }

        // 5. Tombol Hapus
        btnDelete.setOnClickListener {
            // Sederhananya langsung hapus, atau bisa tambah AlertDialog nanti
            val hasil = dbHelper.hapusJadwal(idJadwal)
            if (hasil > 0) {
                Toast.makeText(this, "Jadwal berhasil dihapus", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
        }

        // 6. Tombol Kembali
        btnBack.setOnClickListener { finish() }
    }
}