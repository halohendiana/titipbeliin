# TitipBeliin

Pengingat untuk titip beliin.

Lagi di luar beli ABCD, lalu ada WA "sekalian beli EFG ya". Pesannya sudah dibaca, tapi keburu lupa. TitipBeliin menangkap pesan seperti itu otomatis, menampilkannya di atas layar, dan mengingatkan tiap 5 atau 10 menit sampai kamu tekan **Sudah dibeli**.

## Pasang

**Android: [unduh APK](https://github.com/halohendiana/titipbeliin/releases/latest/download/TitipBeliin.apk)**, lalu ikuti panduannya.

| HP kamu | Panduan | Cara menangkap pesan WhatsApp |
|---|---|---|
| Android 8 ke atas | [Panduan Android](docs/panduan-android.md) | Langsung dari notifikasi |
| iPhone, iOS 27 | [Panduan iPhone](docs/panduan-iphone.md) | Lewat automation Shortcuts |

## Cara kerja

1. Notifikasi WhatsApp masuk ke HP.
2. TitipBeliin memeriksa apakah ada kata seperti "titip", "sekalian", atau "beliin". Kalimat seperti "ga usah beliin" diabaikan.
3. Kalau itu titipan, pesannya menempel di atas layar dan pengingat berulang dipasang.

Kata kunci dan jeda pengingat bisa diubah di Pengaturan.

## Privasi

Semuanya diproses di HP, tanpa server, akun, atau pelacakan. Pesan yang bukan titipan tidak disimpan. Versi Android bahkan tidak punya izin internet.

## Isi repo

| Folder | Isi |
|---|---|
| `android/` | Aplikasi Android (Kotlin, Jetpack Compose) |
| `App/`, `Shared/`, `Widget/`, `Tests/`, `project.yml` | Aplikasi iPhone (Swift, SwiftUI) |
| `docs/` | Panduan pemakaian |

Aturan pengenal titipan ada di dua tempat, `Shared/PendeteksiTitipan.swift` dan `android/app/src/main/java/com/halohendiana/titipbeliin/PendeteksiTitipan.kt`. Ubah keduanya bersamaan.

## Lisensi

[MIT](LICENSE)
