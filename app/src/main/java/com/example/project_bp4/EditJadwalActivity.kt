package com.example.project_bp4

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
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
        val namaLama = intent.getStringExtra("NAMA_OLAHRAGA") ?: intent.getStringExtra("NAMA_JADWAL") ?: ""
        val jamLama = intent.getStringExtra("WAKTU") ?: intent.getStringExtra("JAM_JADWAL") ?: ""
        val tanggalLama = intent.getStringExtra("TANGGAL") ?: intent.getStringExtra("TANGGAL_JADWAL") ?: ""

        // Set tanggal terpilih dari data lama atau hari ini
        tanggalTerpilih = if (tanggalLama.isNotEmpty()) {
            tanggalLama
        } else {
            val sdf = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
            sdf.format(Date())
        }

        // Tampilkan data lama ke form
        etNama.setText(namaLama)
        etJam.setText(jamLama)

        // 2.5 Setup Time Picker untuk field waktu
        etJam.setOnClickListener {
            showTimePicker(etJam)
        }

        // 3. Logika Ganti Tanggal di Kalender
        calendarEdit.setOnDateChangeListener { _, year, month, dayOfMonth ->
            tanggalTerpilih = "$dayOfMonth/${month + 1}/$year"
            Toast.makeText(this, "Tanggal dipilih: $tanggalTerpilih", Toast.LENGTH_SHORT).show()
        }

        // 4. Tombol Update (Simpan Perubahan)
        btnUpdate.setOnClickListener {
            val namaBaru = etNama.text.toString().trim()
            val jamBaru = etJam.text.toString().trim()

            // Validasi input
            when {
                namaBaru.isEmpty() -> {
                    etNama.error = "Nama olahraga tidak boleh kosong"
                    etNama.requestFocus()
                    Toast.makeText(this, "Nama olahraga harus diisi!", Toast.LENGTH_SHORT).show()
                }
                jamBaru.isEmpty() -> {
                    etJam.error = "Waktu tidak boleh kosong"
                    Toast.makeText(this, "Waktu harus diisi!", Toast.LENGTH_SHORT).show()
                }
                tanggalTerpilih.isEmpty() -> {
                    Toast.makeText(this, "Tanggal tidak valid!", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    // Semua validasi OK, lakukan update
                    val hasil = dbHelper.updateJadwal(idJadwal, namaBaru, tanggalTerpilih, jamBaru)
                    if (hasil > 0) {
                        // Cancel notifikasi lama dan schedule yang baru
                        AlarmScheduler.cancelNotification(this, idJadwal)

                        val jadwalUpdated = dbHelper.getJadwalById(idJadwal)
                        if (jadwalUpdated != null) {
                            AlarmScheduler.scheduleNotification(this, jadwalUpdated, 0)
                        }

                        Toast.makeText(this, "Jadwal berhasil diperbarui! Notifikasi telah dijadwal ulang.", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal memperbarui jadwal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // 5. Tombol Hapus dengan konfirmasi
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Hapus Jadwal")
                .setMessage("Apakah Anda yakin ingin menghapus jadwal ini?")
                .setPositiveButton("Hapus") { _, _ ->
                    // Cancel notifikasi sebelum menghapus
                    AlarmScheduler.cancelNotification(this, idJadwal)

                    val hasil = dbHelper.hapusJadwal(idJadwal)
                    if (hasil > 0) {
                        Toast.makeText(this, "Jadwal dan notifikasi berhasil dihapus", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK)
                        finish()
                    } else {
                        Toast.makeText(this, "Gagal menghapus jadwal", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // 6. Tombol Kembali
        btnBack.setOnClickListener { finish() }
    }

    private fun showTimePicker(editText: EditText) {
        val calendar = Calendar.getInstance()

        // Jika sudah ada waktu sebelumnya, gunakan sebagai default
        val currentTime = editText.text.toString()
        if (currentTime.isNotEmpty() && currentTime.contains(":")) {
            try {
                val parts = currentTime.split(":")
                calendar.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                calendar.set(Calendar.MINUTE, parts[1].toInt())
            } catch (_: Exception) {
                // Gunakan waktu sekarang jika parsing gagal
            }
        }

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