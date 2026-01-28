package com.example.project_bp4

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.register)

        val db = DatabaseHelper(this)
        val btnReg = findViewById<Button>(R.id.btnRegister)

        btnReg.setOnClickListener {
            val nama = findViewById<EditText>(R.id.etRegNama).text.toString()
            val user = findViewById<EditText>(R.id.etRegUsername).text.toString()
            val mail = findViewById<EditText>(R.id.etRegEmail).text.toString()
            val pass = findViewById<EditText>(R.id.etRegPassword).text.toString()

            if (db.daftarUser(nama, user, mail, pass) != -1L) {
                Toast.makeText(this, "Berhasil Daftar!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Gagal Daftar / Username Ganda", Toast.LENGTH_SHORT).show()
            }
        }
    }
}