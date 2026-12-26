# Panduan iPhone

Butuh iOS 27 untuk menangkap pesan WhatsApp otomatis. App-nya sendiri jalan mulai iOS 18. Nama menu bisa sedikit berbeda.

## 1. Siapkan Mac

App ini belum ada di App Store, jadi dipasang lewat Mac dengan chip Apple (M1 ke atas) dan macOS 26.6 atau lebih baru. Itu syarat Xcode 27, yang dipakai untuk iPhone iOS 27.

1. Pasang **Xcode** dari App Store, buka sekali, dan pasang komponen iOS kalau diminta.
2. Pasang [Homebrew](https://brew.sh) kalau belum ada.
3. Buka Terminal, lalu jalankan:

```sh
brew install xcodegen
git clone https://github.com/halohendiana/titipbeliin
cd titipbeliin
xcodegen generate
open TitipBeliin.xcodeproj
```

## 2. Pasang ke iPhone

1. Di Xcode, buka **Settings › Accounts**, lalu masuk dengan Apple ID. Yang gratis cukup.
2. Klik proyek **TitipBeliin**, buka **Signing & Capabilities**, lalu pilih **Team** kamu di target **TitipBeliin** dan **TitipBeliinWidget**.
   - Kalau bundle identifier sudah terpakai, ganti awalannya. Identifier widget harus tetap diawali identifier app.
3. Sambungkan iPhone dengan kabel, lalu tekan **Trust**.
4. Di iPhone, nyalakan **Settings › Privacy & Security › Developer Mode**, lalu restart.
5. Di Xcode, pilih iPhone kamu, lalu tekan **▶**.
6. Kalau muncul "Untrusted Developer", buka **Settings › General › VPN & Device Management** di iPhone, lalu percayai Apple ID kamu.

Dengan Apple ID gratis, app perlu dipasang ulang tiap 7 hari.

## 3. Sambungkan ke WhatsApp

Cukup sekali. Buka TitipBeliin dan izinkan notifikasi dulu, lalu:

1. Di Shortcuts, buat automation baru dan pilih **Notification**.
2. Pilih app **WhatsApp**. Filter lainnya biarkan kosong.
3. Pilih supaya automation jalan tanpa konfirmasi.
4. Tambahkan aksi **Periksa Pesan Titipan** dari TitipBeliin.
5. **Isi pesan** diisi **Body** dari notifikasi, **Pengirim** diisi **Title**.
6. Pastikan automation-nya menyala.

## 4. Coba

1. Di app, buka **Sambungkan ke WhatsApp**, lalu tekan **Coba dengan contoh pesan**.
2. Kembali ke Home Screen. Ikon tas harus muncul di Dynamic Island. Tekan lama untuk melihat pesannya. Di iPhone tanpa Dynamic Island, titipan tampil di layar kunci.
3. Tutup WhatsApp, lalu minta seseorang mengirim "sekalian beliin telur ya".

## Kalau titipan tidak tercatat

- Chat-nya sedang terbuka saat pesan masuk, atau di-mute.
- Preview notifikasi WhatsApp disembunyikan. Cek **Settings › Notifications › WhatsApp › Show Previews**.
- WhatsApp dikunci dengan **Require Face ID** dari iPhone. App Lock di dalam WhatsApp tidak masalah.
- Isinya voice note atau foto.
- Tidak ada kata kunci yang cocok. Tambahkan katanya di Pengaturan.

iOS menutup tampilan di Dynamic Island setelah sekitar 8 jam. Notifikasi berulangnya tetap jalan.
