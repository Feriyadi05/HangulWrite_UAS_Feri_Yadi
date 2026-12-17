# HangulWrite v2 — Firebase & fitur suara

## Yang ditambahkan
- Firebase Authentication anonim untuk membuat ID pengguna tanpa formulir login.
- Cloud Firestore menyimpan daftar ID pelajaran yang sudah selesai pada `users/{uid}/progress/hangulwrite`.
- SharedPreferences tetap menjadi penyimpanan lokal/cache sehingga materi dan progres lokal tetap bisa dipakai offline.
- Text-to-Speech (`Locale.KOREAN`) pada halaman Latihan dan Angka Korea. Tombol **Dengarkan pelafalan** membaca teks pelafalan dari data materi.

## Wajib dilakukan agar Firebase aktif
1. Buka https://console.firebase.google.com/ lalu buat project Firebase.
2. Tambahkan aplikasi Android dengan package name **com.hangulwrite.app**.
3. Unduh file **google-services.json** dari Firebase.
4. Letakkan file tersebut di folder `HangulWrite/app/google-services.json` (sejajar dengan `build.gradle.kts`). Jangan ubah nama file.
5. Firebase Console → Authentication → Sign-in method → aktifkan **Anonymous**.
6. Firebase Console → Firestore Database → Create database.
7. Atur Firestore Rules berikut untuk membatasi pengguna hanya membaca/menulis dokumennya sendiri:

```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/progress/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

8. Buka project di Android Studio, tunggu Gradle Sync, lalu Build > Build APK(s).

## Struktur Firestore
`users/{uid}/progress/hangulwrite`
- `completedLessonIds`: array string berisi ID pelajaran selesai
- `updatedAt`: waktu server

Akun anonim dibuat otomatis. Untuk memulihkan progres pada perangkat baru atau setelah instal ulang, versi berikutnya perlu menambahkan akun permanen (email/Google) dan proses menghubungkan akun anonim.

## Catatan fitur suara
Fitur suara menggunakan mesin Text-to-Speech Korea yang tersedia di perangkat Android. Jika suara Korea belum tersedia, buka pengaturan Text-to-Speech perangkat dan unduh data suara Korea. Suara/pelafalan dapat berbeda antarperangkat.

## Catatan build
File `google-services.json` bersifat khusus untuk project Firebase milik pemilik aplikasi, jadi tidak disertakan dalam ZIP ini. Gradle Sync/build Firebase memerlukan file tersebut. File konfigurasi ini bukan password, tetapi jangan membagikan service-account key atau kredensial admin Firebase.
