# 🔔 Panduan Fitur Notifikasi Jadwal Olahraga

## Fitur Baru yang Ditambahkan

Aplikasi jadwal olahraga Anda sekarang memiliki sistem notifikasi yang berfungsi penuh! 🎉

## Cara Kerja Notifikasi

### 1. **Notifikasi Otomatis**
- Ketika Anda menambahkan jadwal olahraga baru, sistem akan otomatis menjadwalkan notifikasi
- Notifikasi akan muncul **30 menit sebelum** waktu olahraga yang dijadwalkan
- Anda akan menerima pengingat dengan getaran dan suara

### 2. **Contoh Penggunaan**
Misalnya Anda membuat jadwal:
- **Olahraga**: Jogging
- **Tanggal**: 30/1/2026
- **Waktu**: 07:00

Maka notifikasi akan muncul pada **30/1/2026 pukul 06:30** dengan pesan:
> "Jogging akan dimulai pukul 07:00. Bersiaplah!"

### 3. **Update dan Hapus Jadwal**
- **Edit Jadwal**: Notifikasi lama akan dibatalkan dan dijadwal ulang sesuai waktu baru
- **Hapus Jadwal**: Notifikasi akan otomatis dibatalkan

### 4. **Setelah Reboot Device**
- Semua notifikasi akan otomatis dijadwal ulang setelah perangkat restart
- Tidak perlu setting ulang secara manual

## Izin yang Diperlukan

Saat pertama kali membuka aplikasi, sistem akan meminta izin:

### Android 13 ke atas:
- **Izin Notifikasi**: Untuk menampilkan notifikasi
- Jika ditolak, Anda bisa mengaktifkannya di:
  - Settings → Apps → Project_BP4 → Notifications

### Semua Versi Android:
- **Schedule Exact Alarm**: Untuk notifikasi tepat waktu
- **Vibrate**: Untuk getaran saat notifikasi muncul

## Cara Menggunakan

### Menambah Jadwal dengan Notifikasi:
1. Buka aplikasi dan login
2. Pilih tanggal di kalender
3. Klik tombol tambah (+)
4. Isi nama olahraga dan waktu
5. Klik "TAMBAHKAN"
6. Notifikasi akan otomatis dijadwalkan 30 menit sebelum waktu yang dipilih

### Mengubah Jadwal:
1. Klik tombol edit pada jadwal yang ingin diubah
2. Ubah detail jadwal
3. Klik "UPDATE JADWAL"
4. Notifikasi akan otomatis dijadwal ulang

### Menghapus Jadwal:
1. Klik tombol edit pada jadwal
2. Klik tombol hapus (ikon sampah)
3. Konfirmasi penghapusan
4. Notifikasi juga akan dihapus

## Fitur Teknis yang Diimplementasikan

### File Baru yang Ditambahkan:
1. **NotificationHelper.kt** - Mengelola channel dan tampilan notifikasi
2. **NotificationReceiver.kt** - Menerima alarm dan menampilkan notifikasi
3. **AlarmScheduler.kt** - Menjadwalkan dan membatalkan alarm
4. **BootReceiver.kt** - Menjadwal ulang notifikasi setelah reboot

### Perubahan pada File yang Ada:
1. **MainActivity.kt** - Request permission dan create notification channel
2. **TambahJadwalActivity.kt** - Schedule notifikasi saat tambah jadwal
3. **EditJadwalActivity.kt** - Reschedule/cancel notifikasi saat edit/hapus
4. **DatabaseHelper.kt** - Tambah fungsi getJadwalById()
5. **AndroidManifest.xml** - Tambah permissions dan receivers

## Testing Notifikasi

### Cara Test:
1. Buat jadwal baru dengan waktu **5 menit dari sekarang**
2. Notifikasi akan muncul **30 menit sebelumnya** (jadi sebenarnya notifikasi akan langsung muncul untuk test ini)
3. Untuk test yang benar, buat jadwal 35 menit dari sekarang
4. Tunggu 5 menit, notifikasi akan muncul

### Tips Test Cepat:
- Set jadwal dengan waktu mendekati waktu saat ini (misalnya 10 menit lagi)
- Notifikasi akan muncul dalam waktu dekat jika kurang dari 30 menit

## Troubleshooting

### Notifikasi Tidak Muncul?

1. **Cek Izin Notifikasi**:
   - Settings → Apps → Project_BP4 → Notifications → Pastikan ON

2. **Cek Battery Optimization**:
   - Settings → Battery → Battery optimization
   - Cari Project_BP4 → Pilih "Don't optimize"

3. **Cek Waktu Jadwal**:
   - Pastikan jadwal belum lewat
   - Notifikasi hanya muncul untuk jadwal yang belum terjadi

4. **Cek Format Tanggal/Waktu**:
   - Tanggal: d/M/yyyy (contoh: 30/1/2026)
   - Waktu: HH:mm (contoh: 07:00)

## Catatan Penting

- ⏰ Notifikasi dijadwalkan **30 menit sebelum** waktu olahraga
- 📱 Notifikasi akan tetap berfungsi meskipun aplikasi ditutup
- 🔄 Notifikasi otomatis dijadwal ulang setelah device restart
- 🔋 Gunakan exact alarm untuk ketepatan waktu notifikasi
- ✅ Pastikan izin notifikasi diaktifkan untuk pengalaman terbaik

## Pengembangan Lebih Lanjut (Opsional)

Fitur yang bisa ditambahkan di masa depan:
- [ ] Pilihan waktu notifikasi (5, 15, 30, 60 menit sebelumnya)
- [ ] Multiple notifikasi untuk satu jadwal
- [ ] Notifikasi dengan custom sound
- [ ] Notifikasi berulang untuk jadwal reguler
- [ ] Statistik notifikasi yang dilihat vs diabaikan

---

**Selamat! Fitur notifikasi sudah berfungsi penuh!** 🎊

