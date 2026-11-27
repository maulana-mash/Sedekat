<p align="center">
  <img src="app/src/main/res/drawable-nodpi/ic_launcher_adaptive_full.png" width="120" alt="Sedekat Logo" />
</p>

<h1 align="center">Sedekat</h1>

<hr />

<p align="center">
  <b>Real-Time Duo Presence, Hybrid Map, Chat &amp; Instant Moments for Android</b><br />
  Aplikasi Android pendamping konektivitas personal berbasis Kotlin &amp; Jetpack Compose (Material 3) untuk memantau status kehadiran perangkat, berbagi lokasi OpenStreetMap, obrolan cepat, serta momen foto 1:1 secara waktu nyata.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/PLATFORM-ANDROID%20API%2026%2B-111111?style=for-the-badge&logo=android&logoColor=white&labelColor=333333" alt="Android API 26+" />
  <img src="https://img.shields.io/badge/UI-JETPACK%20COMPOSE%20M3-111111?style=for-the-badge&logo=jetpackcompose&logoColor=white&labelColor=333333" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/BACKEND-FIREBASE%20FIRESTORE-111111?style=for-the-badge&logo=firebase&logoColor=white&labelColor=333333" alt="Firebase Firestore" />
  <img src="https://img.shields.io/badge/MAP-OPENSTREETMAP-111111?style=for-the-badge&labelColor=333333" alt="OpenStreetMap" />
  <img src="https://img.shields.io/badge/LICENSE-MIT-111111?style=for-the-badge&labelColor=333333" alt="MIT License" />
</p>

<br />

---

## Fitur Utama

- **Beranda & Status Kehadiran Real-Time:** Memantau status layar (nyala, mati, buka kunci), persentase baterai, waktu terakhir aktif (*last seen*), serta log aktivitas melalui *foreground service* (`PresenceService`) yang hemat daya.
- **Kontrol Privasi & Jam Tenang (*Quiet Hours*):** Pengaturan pemicu notifikasi (*unlock*, *screen on/off*), jeda *cooldown* notifikasi, serta jadwal jam tenang yang dapat dikonfigurasi per perangkat.
- **Peta Lokasi Hibrida (`osmdroid`):** Berbagi dan meminta pembaruan koordinat GPS secara *on-demand* langsung di atas peta OpenStreetMap tanpa ketergantungan API berbayar.
- **Obrolan & Ping Instan:** Ruang pesan khusus berpasangan berbasis kode ruang (`pairRoomCode`) dilengkapi fitur *Ping* cepat.
- **Momen Foto 1:1 (CameraX):** Pengambilan foto momen langsung dari kamera aplikasi beserta takarir singkat.
- **Tema Adaptif:** Pilihan palet warna **Hangat** dan **Tenang** dengan dukungan mode **Sistem**, **Terang**, dan **Gelap**.

---

## Konfigurasi Firebase & Cara Build

1. Salin berkas template `app/google-services.json.example` menjadi `app/google-services.json` dan isi dengan konfigurasi proyek Firebase Anda (aktifkan **Anonymous Authentication** dan **Cloud Firestore**).
2. Pastikan Android SDK dan JDK 17 sudah tersedia, lalu jalankan build Gradle (atau `build_sedekat_apk.bat`):
   ```powershell
   .\gradlew.bat assembleDebug
   ```
3. APK hasil kompilasi otomatis disalin ke root proyek sebagai `Sedekat.apk`.

---

## Lisensi

Proyek ini dirilis di bawah lisensi **MIT**.
