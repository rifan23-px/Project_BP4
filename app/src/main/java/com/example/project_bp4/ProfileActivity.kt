package com.example.project_bp4

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.profil) // Pastikan nama layout XML-nya sesuai

        dbHelper = DatabaseHelper(this)

        // 1. Inisialisasi View dari XML kamu
        val btnBack = findViewById<ImageView>(R.id.btnBackProfile)
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        val txtNamaAtas = findViewById<TextView>(R.id.txtUserName)
        val txtEmailAtas = findViewById<TextView>(R.id.txtUserEmail)
        val txtUserBawah = findViewById<TextView>(R.id.valUsername)

        // 2. Ambil Session Username dari Intent
        val currentUsername = intent.getStringExtra("USER_SESSION")

        if (currentUsername != null) {
            // Ambil data lengkap user dari SQLite
            val cursor = dbHelper.getProfilUser(currentUsername)

            if (cursor.moveToFirst()) {
                // Ambil data berdasarkan indeks kolom di DatabaseHelper
                // Kolom: 0=id, 1=nama_lengkap, 2=username, 3=email, 4=password
                val namaLengkap = cursor.getString(1)
                val username = cursor.getString(2)
                val email = cursor.getString(3)

                // Tampilkan ke layar
                txtNamaAtas.text = namaLengkap
                txtEmailAtas.text = email
                txtUserBawah.text = username
            }
            cursor.close()
        }

        // 3. Logika Tombol Kembali
        btnBack.setOnClickListener {
            finish()
        }

        // 4. Logika Tombol Logout (Keluar)
        btnLogout.setOnClickListener {
            // Hapus session dan kembali ke halaman Login
            val intent = Intent(this, LoginActivity::class.java)
            // Bersihkan tumpukan halaman agar tidak bisa 'Back' lagi ke profil
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            Toast.makeText(this, "Berhasil keluar", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}