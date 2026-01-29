package com.example.project_bp4

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "JadwalDB"
        private const val DATABASE_VERSION = 1

        // Nama Tabel
        private const val TABLE_JADWAL = "tbl_jadwal"
        private const val TABLE_USER = "tbl_user"

        // Kolom Tabel Jadwal
        private const val COL_ID_JADWAL = "id"
        private const val COL_NAMA_OLAHRAGA = "nama"
        private const val COL_TANGGAL = "tanggal"
        private const val COL_WAKTU = "waktu"
        private const val COL_OWNER = "username_owner" // Menghubungkan jadwal ke user tertentu

        // Kolom Tabel User
        private const val COL_ID_USER = "id_user"
        private const val COL_NAMA_LENGKAP = "nama_lengkap"
        private const val COL_USERNAME = "username"
        private const val COL_EMAIL = "email"
        private const val COL_PASSWORD = "password"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Create Table User
        val createTableUser = ("CREATE TABLE $TABLE_USER (" +
                "$COL_ID_USER INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_NAMA_LENGKAP TEXT, " +
                "$COL_USERNAME TEXT UNIQUE, " +
                "$COL_EMAIL TEXT, " +
                "$COL_PASSWORD TEXT)")
        db?.execSQL(createTableUser)

        // Create Table Jadwal
        val createTableJadwal = ("CREATE TABLE $TABLE_JADWAL (" +
                "$COL_ID_JADWAL INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COL_NAMA_OLAHRAGA TEXT, " +
                "$COL_TANGGAL TEXT, " +
                "$COL_WAKTU TEXT, " +
                "$COL_OWNER TEXT)")
        db?.execSQL(createTableJadwal)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_JADWAL")
        onCreate(db)
    }

    // ==========================================
    // FUNGSI AUTHENTICATION (USER)
    // ==========================================

    fun daftarUser(nama: String, username: String, email: String, pass: String): Long {
        val db = this.writableDatabase
        val cv = ContentValues()
        cv.put(COL_NAMA_LENGKAP, nama)
        cv.put(COL_USERNAME, username)
        cv.put(COL_EMAIL, email)
        cv.put(COL_PASSWORD, pass)
        return db.insert(TABLE_USER, null, cv)
    }

    fun cekLogin(username: String, pass: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_USER WHERE $COL_USERNAME = ? AND $COL_PASSWORD = ?", arrayOf(username, pass))
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    fun getProfilUser(username: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_USER WHERE $COL_USERNAME = ?", arrayOf(username))
    }

    // ==========================================
    // FUNGSI CRUD JADWAL
    // ==========================================

    // Tambah Jadwal Baru
    fun tambahJadwal(nama: String, tgl: String, jam: String, owner: String): Long {
        val db = this.writableDatabase
        val cv = ContentValues()
        cv.put(COL_NAMA_OLAHRAGA, nama)
        cv.put(COL_TANGGAL, tgl)
        cv.put(COL_WAKTU, jam)
        cv.put(COL_OWNER, owner)
        return db.insert(TABLE_JADWAL, null, cv)
    }

    // Ambil Jadwal Berdasarkan Tanggal & Pemilik (Untuk Kalender di Main)
    fun getJadwalByDate(tanggal: String, owner: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_JADWAL WHERE $COL_TANGGAL = ? AND $COL_OWNER = ?", arrayOf(tanggal, owner))
    }

    // Ambil Semua Jadwal Milik User (Untuk Lihat Semua)
    fun getAllJadwalUser(owner: String): Cursor {
        val db = this.readableDatabase
        return db.rawQuery("SELECT * FROM $TABLE_JADWAL WHERE $COL_OWNER = ? ORDER BY $COL_ID_JADWAL DESC", arrayOf(owner))
    }

    // Ambil Jadwal by ID (Untuk notifikasi)
    fun getJadwalById(id: Int): Jadwal? {
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_JADWAL WHERE $COL_ID_JADWAL = ?", arrayOf(id.toString()))

        var jadwal: Jadwal? = null
        if (cursor.moveToFirst()) {
            jadwal = Jadwal(
                id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID_JADWAL)),
                namaOlahraga = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA_OLAHRAGA)),
                tanggal = cursor.getString(cursor.getColumnIndexOrThrow(COL_TANGGAL)),
                waktu = cursor.getString(cursor.getColumnIndexOrThrow(COL_WAKTU)),
                owner = cursor.getString(cursor.getColumnIndexOrThrow(COL_OWNER))
            )
        }
        cursor.close()
        return jadwal
    }

    // Update/Edit Jadwal
    fun updateJadwal(id: Int, nama: String, tgl: String, jam: String): Int {
        val db = this.writableDatabase
        val cv = ContentValues()
        cv.put(COL_NAMA_OLAHRAGA, nama)
        cv.put(COL_TANGGAL, tgl)
        cv.put(COL_WAKTU, jam)
        return db.update(TABLE_JADWAL, cv, "$COL_ID_JADWAL = ?", arrayOf(id.toString()))
    }

    // Hapus Jadwal
    fun hapusJadwal(id: Int): Int {
        val db = this.writableDatabase
        return db.delete(TABLE_JADWAL, "$COL_ID_JADWAL = ?", arrayOf(id.toString()))
    }
}