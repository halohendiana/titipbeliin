# TitipBeliin

Pengingat untuk titip beliin.

Lagi di luar beli ABCD, lalu ada WA "sekalian beli EFG ya". Pesannya sudah dibaca, tapi keburu lupa. TitipBeliin menangkap pesan seperti itu otomatis, menampilkannya di Dynamic Island, dan mengingatkan tiap 5 atau 10 menit sampai kamu tekan **Sudah dibeli**.

## Cara kerja

1. Notifikasi WhatsApp masuk ke iPhone.
2. Automation Shortcuts (iOS 27) meneruskan isinya ke TitipBeliin.
3. Kalau ada kata seperti "titip", "sekalian", atau "beliin", pengingat dipasang. Pesan lain diabaikan.

Semuanya terjadi di HP. Tidak ada server, akun, atau pelacakan, dan pesan yang bukan titipan tidak disimpan.

## Kebutuhan

- iOS 27 untuk menangkap pesan otomatis. App-nya sendiri jalan mulai iOS 18.
- iPhone dengan Dynamic Island untuk tampilan di notch. Di iPhone lain, titipan tampil di layar kunci.

## Memasang

Perlu Mac dengan Xcode dan Apple ID.

```sh
brew install xcodegen
git clone https://github.com/halohendiana/titipbeliin
cd titipbeliin
xcodegen generate
open TitipBeliin.xcodeproj
```

Di Xcode, pilih target **TitipBeliin** lalu **TitipBeliinWidget**, buka **Signing & Capabilities**, dan pilih Team kamu di keduanya. Kalau bundle identifier sudah terpakai, ganti awalannya. Identifier widget harus tetap diawali identifier app. Sambungkan iPhone, lalu tekan Run.

Dengan Apple ID gratis, app perlu dipasang ulang tiap 7 hari.

## Menyambungkan ke WhatsApp

Cukup sekali. Langkahnya juga ada di dalam app. Nama menu di Shortcuts bisa sedikit berbeda.

1. Di Shortcuts, buat automation baru dan pilih **Notification**.
2. Pilih app **WhatsApp**. Filter lainnya biarkan kosong.
3. Pilih supaya automation jalan tanpa konfirmasi.
4. Tambahkan aksi **Periksa Pesan Titipan** dari TitipBeliin.
5. **Isi pesan** diisi **Body** dari notifikasi, **Pengirim** diisi **Title**.
6. Pastikan automation-nya menyala.

## Batasan

- Pesan tidak tertangkap kalau chat-nya sedang terbuka, di-mute, atau preview notifikasinya disembunyikan.
- WhatsApp tidak boleh dikunci dengan Require Face ID dari iPhone. App Lock di dalam WhatsApp tidak masalah.
- Voice note dan foto tidak terbaca.
- iOS menutup Live Activity setelah sekitar 8 jam. Notifikasi berulangnya tetap jalan.

## Lisensi

[MIT](LICENSE)
