# 🚀 Quick Reference - Edit & Tambah Jadwal

## 📝 Cara Mengisi Waktu (PENTING!)

### ✅ CARA YANG BENAR:
1. **Klik** field "Waktu / Jam"
2. Dialog TimePicker akan muncul
3. **Scroll** atau pilih jam (0-23)
4. **Scroll** atau pilih menit (0-59)
5. **Klik OK**
6. Waktu otomatis terisi format HH:mm

### ❌ JANGAN:
- ❌ Ketik manual di keyboard
- ❌ Copy-paste waktu
- ❌ Menggunakan keyboard bawaan

---

## 📋 Validasi Field

### Field Wajib Diisi:
```
✅ Nama Olahraga   → Tidak boleh kosong
✅ Tanggal         → Pilih dari kalender
✅ Waktu           → Pilih dari TimePicker
```

### Error Messages:
```
"Nama olahraga tidak boleh kosong"
  → Isi field nama olahraga

"Waktu tidak boleh kosong"
  → Klik field waktu dan pilih dari TimePicker

"Tanggal tidak valid"
  → Pilih tanggal dari kalender
```

---

## 🔄 Flow Edit Jadwal

```
1. Di Main Activity → Klik icon ✏️ di card jadwal
                      ↓
2. Edit Jadwal Activity terbuka (data lama terisi)
                      ↓
3. Ubah data yang diinginkan:
   - Nama: Ketik langsung
   - Tanggal: Pilih dari kalender
   - Waktu: Klik → TimePicker
                      ↓
4. Klik "UPDATE JADWAL"
                      ↓
5. Validasi:
   ✅ Semua OK → "Jadwal berhasil diperbarui!"
   ❌ Ada kosong → Error message & focus ke field
                      ↓
6. Kembali ke Main (data terupdate)
```

---

## ➕ Flow Tambah Jadwal

```
1. Di Main Activity → Klik tombol "+" (floating)
                      ↓
2. Tambah Jadwal Activity terbuka (form kosong)
                      ↓
3. Isi semua data:
   - Nama: "Lari Pagi"
   - Tanggal: Pilih dari kalender
   - Waktu: Klik field → TimePicker → 06:00
                      ↓
4. Klik "SIMPAN JADWAL"
                      ↓
5. Validasi:
   ✅ Semua OK → "Jadwal berhasil disimpan!"
   ❌ Ada kosong → Error message
                      ↓
6. Kembali ke Main (data baru muncul di list)
```

---

## 🗑️ Flow Hapus Jadwal

```
1. Edit Jadwal Activity → Klik icon 🗑️ (kanan atas)
                         ↓
2. Dialog Konfirmasi muncul:
   "Apakah Anda yakin ingin menghapus jadwal ini?"
                         ↓
3. Pilihan:
   
   [BATAL]  → Dialog tutup, tidak ada yang terhapus
   
   [HAPUS]  → Jadwal dihapus dari database
            → "Jadwal berhasil dihapus"
            → Kembali ke Main
```

---

## 🕐 Format Waktu

### Input:
- Source: **TimePicker Dialog**
- Format: 24 jam
- Range: 00:00 - 23:59

### Output:
- Format: **HH:mm**
- Contoh: 06:00, 14:30, 23:45
- Leading zero: ✅ (06:00, bukan 6:0)

### Contoh Pengisian:
```
Pagi:   06:00, 07:30, 09:15
Siang:  12:00, 13:45, 14:30
Sore:   17:00, 18:20, 19:45
Malam:  20:00, 21:30, 23:00
```

---

## 🎯 Troubleshooting

### Q: Field waktu tidak bisa diklik?
**A**: Pastikan sudah rebuild project setelah update code

### Q: TimePicker tidak muncul?
**A**: Periksa:
- Field waktu ada property `android:clickable="true"`
- Ada listener `setOnClickListener` di Activity
- Import TimePickerDialog sudah ada

### Q: Error "Data tidak boleh kosong" terus?
**A**: Periksa validasi:
1. Nama olahraga sudah diisi? ✅
2. Waktu sudah dipilih dari TimePicker? ✅
3. Tanggal sudah dipilih dari kalender? ✅

### Q: Hapus jadwal langsung terhapus tanpa konfirmasi?
**A**: Seharusnya ada AlertDialog. Periksa:
- Code AlertDialog sudah ada di `btnDelete.setOnClickListener`
- Import AlertDialog sudah ada

### Q: Format waktu salah (6:0 bukan 06:00)?
**A**: Gunakan `String.format(Locale.getDefault(), "%02d:%02d", hour, minute)`

---

## ⚠️ Catatan Penting

### DO:
- ✅ Gunakan TimePicker untuk isi waktu
- ✅ Perhatikan error message
- ✅ Isi semua field sebelum simpan
- ✅ Baca konfirmasi hapus dengan teliti

### DON'T:
- ❌ Jangan ketik waktu manual
- ❌ Jangan skip validasi
- ❌ Jangan hapus tanpa membaca konfirmasi
- ❌ Jangan biarkan field kosong

---

## 🔑 Keyboard Shortcuts

### TimePicker:
- **Klik** field waktu = Buka TimePicker
- **Scroll** di dialog = Pilih jam/menit
- **OK** = Simpan waktu
- **Batal** = Cancel

### Form:
- **Tab** = Pindah field
- **Enter** di field terakhir = Tidak submit (gunakan button)

---

## 📊 Cheat Sheet

| Action | Lokasi | Hasil |
|--------|--------|-------|
| Klik field waktu | Edit/Tambah | TimePicker muncul |
| Pilih dari TimePicker | Dialog | Waktu terisi HH:mm |
| Klik UPDATE | Edit Activity | Validasi → Update DB |
| Klik SIMPAN | Tambah Activity | Validasi → Insert DB |
| Klik icon 🗑️ | Edit Activity | Dialog konfirmasi |
| Konfirmasi Hapus | Dialog | Delete dari DB |
| Klik Batal | Dialog | Tidak ada perubahan |

---

## 🎓 Best Practices

### 1. Selalu Gunakan TimePicker
```kotlin
❌ Bad:  etWaktu.setText("6:0")
✅ Good: Klik field → TimePicker → OK
```

### 2. Validasi Sebelum Submit
```kotlin
✅ Cek semua field terisi
✅ Show error message jelas
✅ Focus ke field bermasalah
```

### 3. Konfirmasi Action Penting
```kotlin
✅ Hapus jadwal → AlertDialog
✅ User confirm → Baru execute
```

### 4. User-Friendly Error
```kotlin
❌ Bad:  "Error!"
✅ Good: "Nama olahraga tidak boleh kosong"
```

---

## 📞 Need Help?

### Dokumentasi Lengkap:
- `PERBAIKAN_EDIT_JADWAL.md` - Detail teknis lengkap
- `QUICK_START.md` - Panduan umum aplikasi
- `PERBAIKAN.md` - Perbaikan sebelumnya

### File Penting:
- `EditJadwalActivity.kt` - Logic edit jadwal
- `TambahJadwalActivity.kt` - Logic tambah jadwal
- `edit_jadwal.xml` - UI edit jadwal
- `tambah_jadwal.xml` - UI tambah jadwal

---

**Quick Ref Version**: 1.0  
**Last Update**: After TimePicker implementation  
**Status**: ✅ Ready to Use!

