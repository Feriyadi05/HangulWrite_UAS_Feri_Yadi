HANGULWRITE V2
==============
Project Android Studio (Java) hasil pengembangan dari project HangulWrite yang dikirim.

Fitur:
- UI dan navigasi utama dipertahankan.
- Firebase Authentication anonim + Cloud Firestore untuk sinkronisasi progres.
- Materi tetap disediakan dari JSON lokal.
- Fitur suara pelafalan Korea menggunakan Android TextToSpeech pada layar Latihan dan Angka Korea.
- Pemeriksaan tulisan ML Kit Digital Ink Recognition tetap dipertahankan.

PENTING:
Firebase membutuhkan file app/google-services.json milik project Firebase kamu.
Lihat PANDUAN_FIREBASE_DAN_SUARA.md untuk konfigurasi.
Tanpa file itu, aplikasi masih dapat dibangun dan progres lokal tetap berfungsi,
tetapi sinkronisasi cloud tidak aktif.

APK belum dapat saya hasilkan/validasi dari lingkungan ini karena Gradle perlu
mengunduh distribusi Gradle dari internet dan koneksi build tidak tersedia.
Setelah konfigurasi Firebase, buka project ini di Android Studio dan pilih:
Build > Build Bundle(s) / APK(s) > Build APK(s).
