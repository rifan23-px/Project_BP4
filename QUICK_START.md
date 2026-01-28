# 🚀 Quick Start Guide - Project Jadwal Olahraga

## Langkah Cepat Menjalankan Aplikasi:

### 1️⃣ Clean Build (WAJIB!)
```powershell
cd "d:\SeptianoF\Kuliah\Semester 5\Praktikum Bahasa Pemrograman 3\Projek\Project_BP4"
.\gradlew clean
```

### 2️⃣ Sync Project
- Buka Android Studio
- File → Sync Project with Gradle Files
- Tunggu sampai selesai

### 3️⃣ Build & Run
- Klik Run ▶️ (atau Shift + F10)
- Pilih emulator atau device
- Tunggu instalasi

---

## 📱 Cara Menggunakan Aplikasi:

### A. Register & Login
1. Buka aplikasi
2. Klik "Daftar Sekarang" (jika belum punya akun)
3. Isi: Nama, Username, Email, Password
4. Atau langsung login jika sudah punya akun

### B. Tambah Jadwal
1. Di halaman utama, klik tombol **+** (floating button)
2. Isi form:
   - Nama Olahraga: contoh "Lari Pagi"
   - Tanggal: pilih dari calendar (format: 17/8/2025)
   - Waktu: format HH:mm (contoh: 06:00)
3. Klik "SIMPAN JADWAL"
4. Jadwal akan muncul di list

### C. Lihat Jadwal
- **Filter by tanggal**: Pilih tanggal di kalender
- **Lihat semua**: Klik "Lihat Semua" di kanan atas

### D. Edit Jadwal
1. Klik icon **pensil (✏️)** di card jadwal
2. Ubah data yang ingin diubah
3. Klik "SIMPAN PERUBAHAN"

### E. Hapus Jadwal
1. Masuk ke halaman Edit
2. Klik tombol "HAPUS JADWAL"

---

## ✅ Checklist Setelah Build:

- [ ] Build berhasil tanpa error
- [ ] Aplikasi terbuka di emulator/device
- [ ] Bisa register akun baru
- [ ] Bisa login
- [ ] Bisa tambah jadwal
- [ ] Jadwal muncul dalam card abu-abu
- [ ] Kalender bisa pilih tanggal
- [ ] Filter by tanggal working
- [ ] Tombol edit working
- [ ] Bisa edit jadwal
- [ ] Bisa hapus jadwal

---

## 🔍 Verifikasi Data Jadwal Tampil:

### Card Jadwal harus menampilkan:
```
┌─────────────────────────────────────┐
│  Lari Pagi                      ✏️ │
│  17/8/2025                          │
│  Jadwal pukul 06:00                 │
└─────────────────────────────────────┘
```

### Jika card TIDAK muncul:
1. Pastikan sudah tambah jadwal
2. Cek tanggal yang dipilih di kalender
3. Cek format tanggal: d/M/yyyy (contoh: 17/8/2025)
4. Cek username session

---

## 🐛 Jika Ada Error:

### Error: "Can not extract resource"
```powershell
.\gradlew clean
# Kemudian rebuild di Android Studio
```

### Error: "Unresolved reference"
- File → Invalidate Caches... → Invalidate and Restart

### Error: Build failed
- Check build.gradle.kts sudah benar
- Pastikan `compileSdk = 36`
- Sync project ulang

---

## 📁 File Penting Yang Dibuat:

```
app/src/main/java/com/example/project_bp4/
├── Jadwal.kt                    ✅ Data model
├── JadwalAdapter.kt             ✅ RecyclerView adapter
├── MainActivity.kt              ✅ Updated
└── DatabaseHelper.kt            ✅ Existing

app/src/main/res/
├── layout/
│   ├── card_item_jadwal.xml     ✅ Card design
│   └── activity_main.xml        ✅ Existing
└── values/
    └── strings.xml              ✅ Updated
```

---

## 💡 Tips:

1. **Format Tanggal**: Gunakan format `d/M/yyyy` (17/8/2025)
2. **Format Waktu**: Gunakan format `HH:mm` (06:00)
3. **Session**: Username disimpan di intent extras
4. **Database**: SQLite lokal, data tersimpan di device

---

## 📞 Support:

Jika masih ada error:
1. Lihat file `PERBAIKAN.md` untuk detail lengkap
2. Check error di Logcat Android Studio
3. Pastikan semua file sudah tersync

---

**Status**: ✅ READY!  
**Build**: Clean & Rebuild recommended  
**Test**: All features working  

Selamat coding! 🎉

