# Panduan Android

Untuk Android 8 ke atas. Nama menu bisa sedikit berbeda di tiap merek HP.

## 1. Unduh APK

1. Masuk ke akun GitHub kamu. Tanpa masuk, file tidak bisa diunduh.
2. Buka [daftar build Android](https://github.com/halohendiana/titipbeliin/actions/workflows/android.yml?query=branch%3Amain+is%3Asuccess), lalu pilih yang paling atas.
3. Gulir ke **Artifacts**, lalu unduh **TitipBeliin-android**.
4. Buka file zip-nya. Isinya `TitipBeliin.apk`.

Kalau daftar Artifacts kosong, file-nya sudah kedaluwarsa. Pakai cara [build sendiri](#build-sendiri).

## 2. Pasang

1. Ketuk `TitipBeliin.apk`.
2. Kalau diminta, izinkan app yang membuka file itu (misalnya Chrome atau Files) untuk memasang aplikasi.
3. Tekan **Instal**. Kalau muncul peringatan Play Protect, baca dulu, lalu pilih tetap instal kalau kamu setuju.

> **Aturan Google yang baru.** Per Desember 2026, APK yang diunduh langsung masih bisa dipasang seperti biasa di Indonesia. Google memperluas aturan verifikasi developer mulai 2027. Kalau nanti pemasangan diblokir, nyalakan **Settings › System › Developer options › Allow apps from unverified developers**, ikuti petunjuknya, dan tunggu 24 jam.

## 3. Siapkan sekali saja

Buka TitipBeliin. Kartu **Siapkan sekali saja** hilang sendiri setelah semuanya beres.

1. **Izinkan notifikasi**, supaya pengingat bisa muncul.
2. **Izinkan baca notifikasi**, lalu nyalakan TitipBeliin. Izin ini membuat app bisa membaca notifikasi, tapi TitipBeliin hanya memproses yang dari WhatsApp dan WhatsApp Business.
   - Kalau tombolnya abu-abu: tekan **Buka Info aplikasi**, tekan titik tiga di kanan atas, pilih **Izinkan setelan terbatas**, lalu ulangi.
3. **Atur baterai**: cari TitipBeliin, lalu pilih **Jangan optimalkan**.

Di Xiaomi, Oppo, Vivo, Realme, dan sejenisnya, buka juga Info aplikasi TitipBeliin dan nyalakan **Mulai otomatis** (Autostart). Tanpa itu, HP bisa mematikan app di latar belakang.

## 4. Coba

1. Tutup WhatsApp.
2. Minta seseorang mengirim "sekalian beliin telur ya".
3. Pesannya harus langsung menempel di daftar notifikasi. Pengingat pertama bunyi setelah 10 menit.

## Pemakaian sehari-hari

| Tombol | Hasil |
|---|---|
| **Sudah dibeli** | Pengingat berhenti |
| **Tiap 30 menit** | Titipan ini tetap diingatkan, tapi lebih jarang |
| **Bukan titipan** | Dihapus dari daftar |

Jeda 5, 10, 15, atau 30 menit dan kata kuncinya diatur di **Pengaturan**.

**Tampilan di atas layar.** Di Android 16 versi terbaru, titipan bisa tampil sebagai chip di status bar, dekat kamera depan. Kalau tidak muncul, cek apakah Live Updates untuk TitipBeliin menyala di setelan notifikasinya. Tidak semua merek HP mendukungnya. Di HP lain, titipan menempel di daftar notifikasi, dan pengingatnya tetap muncul dari atas layar.

## Kalau titipan tidak tercatat

- Chat-nya sedang terbuka saat pesan masuk, jadi WhatsApp tidak membuat notifikasi.
- Notifikasi WhatsApp dimatikan atau isi pesannya disembunyikan. Chat yang dikunci di WhatsApp juga tidak terbaca.
- Isinya voice note atau foto tanpa teks.
- Tidak ada kata kunci yang cocok. Tambahkan katanya di Pengaturan.
- Izin baca notifikasi mati sendiri. Buka TitipBeliin; kalau kartu **Siapkan sekali saja** muncul lagi, ikuti langkahnya.

Kalau pengingat terlambat, periksa lagi setelan baterai dan **Mulai otomatis**. Saat HP lama tidak disentuh, Android bisa memundurkan pengingat beberapa menit.

## Memperbarui

Untuk sekarang, tiap build memakai kunci tanda tangan yang berbeda. Kalau versi baru gagal dipasang, hapus dulu versi lama. Daftar titipannya ikut terhapus dan izinnya perlu diatur lagi.

## Build sendiri

1. Pasang [Android Studio](https://developer.android.com/studio).
2. Pilih **Clone Repository**, isi `https://github.com/halohendiana/titipbeliin`, lalu buka folder `android`.
3. Di HP, nyalakan **Developer options** dan **USB debugging**, lalu sambungkan dengan kabel.
4. Tekan **Run ▶**.

Menjalankan tes dari folder `android`:

```sh
./gradlew testDebugUnitTest   # pengenal titipan
./uji-emulator.sh             # alur lengkap, perlu emulator menyala
```
