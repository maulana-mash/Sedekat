<p align="center">
  <a href="https://github.com/maulana-mash/Sedekat">
    <img src="app/src/main/res/drawable-nodpi/ic_sedekat_brand.png" alt="Logo Sedekat" width="140" />
  </a>
</p>

<h1 align="center">Sedekat</h1>

<p align="center">
  <strong>Aplikasi Android Kehadiran Pasangan Real-Time, Peta Lokasi Hibrida, Obrolan &amp; Momen 1:1</strong><br />
  Dibangun native menggunakan Kotlin dan Jetpack Compose (Material 3) untuk menjaga kedekatan dua perangkat secara personal melalui status layar &amp; baterai, peta OpenStreetMap on-demand, obrolan cepat, serta foto momen instan.
</p>

<p align="center">
  <a href="https://github.com/maulana-mash/Sedekat/releases/latest">
    <img src="https://img.shields.io/badge/UNDUH%20APK-RILIS%20TERBARU-18181b?style=for-the-badge&logo=android&logoColor=white&labelColor=333333" alt="Unduh APK" />
  </a>
  <img src="https://img.shields.io/badge/ANDROID-API%2026%2B-18181b?style=for-the-badge&labelColor=333333" alt="Android API 26+" />
  <img src="https://img.shields.io/badge/UI-JETPACK%20COMPOSE%20M3-18181b?style=for-the-badge&logo=jetpackcompose&logoColor=white&labelColor=333333" alt="Jetpack Compose" />
  <img src="https://img.shields.io/badge/BACKEND-FIREBASE%20FIRESTORE-18181b?style=for-the-badge&logo=firebase&logoColor=white&labelColor=333333" alt="Firebase Firestore" />
  <img src="https://img.shields.io/badge/LISENSI-MIT-18181b?style=for-the-badge&labelColor=333333" alt="Lisensi MIT" />
</p>

<p align="center">
  <a href="#fitur-utama">Fitur Utama</a> &bull;
  <a href="#arsitektur--tech-stack">Arsitektur</a> &bull;
  <a href="#konfigurasi-firebase">Konfigurasi</a> &bull;
  <a href="#kompilasi-dari-kode-sumber">Kompilasi</a> &bull;
  <a href="#lisensi">Lisensi</a>
</p>

---

## Fitur Utama

1. **Beranda & Pemantau Kehadiran Real-Time:**
   - Menampilkan status layar pasangan (nyala, mati, buka kunci), persentase baterai, waktu terakhir aktif (*last seen*), dan riwayat aktivitas melalui `PresenceService` latar depan yang hemat daya serta otomatis aktif ulang saat perangkat dinyalakan (`BootReceiver`).
2. **Kontrol Privasi, Cooldown & Jam Tenang (*Quiet Hours*):**
   - Bebas memilih pemicu notifikasi (*unlock*, *screen on*, *screen off*), mengatur jeda *cooldown* (menit), serta menjadwalkan jam tenang malam agar notifikasi tetap nyaman.
3. **Peta Lokasi Hibrida (`osmdroid` + GPS):**
   - Berbagi dan meminta pembaruan lokasi GPS secara *on-demand* langsung di atas peta OpenStreetMap tanpa membutuhkan kunci API peta berbayar.
4. **Obrolan Ringan & Ping Instan:**
   - Ruang pesan khusus untuk dua perangkat (Peran `A` dan `B`) yang terhubung melalui kode ruang bersama (`pairRoomCode`), dilengkapi tombol *Ping* untuk sapaan cepat.
5. **Momen Foto 1:1 (CameraX):**
   - Jepret dan bagikan foto momen singkat beserta takarir (*caption*) langsung dari kamera bawaan aplikasi.
6. **Tema Personal Adaptif:**
   - Tersedia dua palet karakter (**Hangat** dan **Tenang**) dengan dukungan penuh mode tampilan **Sistem**, **Terang**, dan **Gelap**.

---

## Arsitektur & Tech Stack

```mermaid
flowchart LR
    A["Perangkat A<br/>Kotlin + Compose M3"] <-->|Realtime Listeners<br/>Anonymous Auth| F["Firebase Firestore<br/>Ruang Pasangan (pairRoomCode)"]
    B["Perangkat B<br/>Kotlin + Compose M3"] <-->|Realtime Listeners<br/>Anonymous Auth| F
    A --- S["PresenceService<br/>ScreenReceiver + GPS + CameraX"]
```

| Komponen | Teknologi | Keterangan |
|---|---|---|
| **Platform & Bahasa** | Kotlin, Android SDK (`minSdk 26`, `targetSdk 35`) | Kompatibel Android 8.0 hingga Android 15 |
| **Antarmuka** | Jetpack Compose BOM 2025.01, Material 3 | 4 tab utama: Beranda, Peta, Obrolan, Momen |
| **Sinkronisasi Cloud** | Firebase Auth (Anonymous) + Cloud Firestore | Kompatibel paket gratis Firebase Spark |
| **Peta & Lokasi** | `play-services-location` + `osmdroid` | Peta OpenStreetMap & permintaan koordinat hibrida |
| **Kamera** | AndroidX CameraX 1.4 | Pengambilan foto momen 1:1 |

---

## Konfigurasi Firebase

Berkas kredensial `app/google-services.json` sengaja dikecualikan dari repositori demi keamanan. Sebelum melakukan kompilasi:

1. Buat proyek di [Firebase Console](https://console.firebase.google.com/) lalu daftarkan aplikasi Android dengan package name `com.sedekat.app`.
2. Aktifkan **Authentication (Anonymous Sign-In)** dan **Cloud Firestore**.
3. Unduh `google-services.json` dari Firebase Console (atau salin template [`app/google-services.json.example`](app/google-services.json.example)) lalu tempatkan pada `app/google-services.json`.

---

## Kompilasi dari Kode Sumber

### Prasyarat
- JDK 17+
- Android SDK (API 35)

### Langkah Build
```powershell
git clone https://github.com/maulana-mash/Sedekat.git
cd Sedekat
.\gradlew.bat assembleDebug
```
*(Di Windows, Anda juga dapat menjalankan `build_sedekat_apk.bat`. Task Gradle `autoCopyApkToRelease` otomatis menyalin berkas hasil kompilasi ke root proyek sebagai `Sedekat.apk`.)*

### Pemasangan via ADB
```powershell
adb install -r Sedekat.apk
```

---

## Lisensi

Proyek ini dirilis di bawah lisensi **MIT**.
