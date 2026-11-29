# MakanYuk - Sistem Pengambilan MBG Asisten dan Instruktur

Aplikasi mobile Android (Jetpack Compose + MVVM) untuk mengelola pengambilan
jatah makan siang (MBG) bagi asisten dan instruktur pendamping dosen melalui
QR Code harian.

## 1. Deskripsi Singkat

- **Admin**: menambah user, mengelola jadwal asistensi, membuat QR Code harian,
  melihat log pengambilan, dan mengirim broadcast manual.
- **Pendamping Dosen (Asisten/Instruktur)**: memindai QR Code untuk klaim MBG
  (satu kali per hari, hanya pada hari asistensi) dan menerima broadcast.
- Dokumen acuan: SRS Sistem Pengambilan MBG Asisten dan Instruktur v1.0.

## 2. Repositori

| Komponen | Repositori |
| --- | --- |
| Aplikasi mobile | 0133_MakanYuk (repo ini) |
| REST API | 0133_API_MakanYuk (https://github.com/fadilsyy/0133_API_MakanYuk.git) |

## 3. Teknologi

| Komponen | Teknologi |
| --- | --- |
| UI | Jetpack Compose |
| Navigasi | Navigation Compose |
| Arsitektur | MVVM |
| Warna | Palet dark di res/values/colors.xml |
| Resource | strings.xml dan dimens.xml (padding) |
| Autentikasi | JWT (access token + refresh token) |
| Backend | Express (Node.js), REST API, JSON |
| Database | MySQL |
| Notifikasi | Firebase Cloud Messaging |
| Min SDK | API 24 |

## 4. Struktur Folder

| Folder | Fungsi |
| --- | --- |
| apiservice | Endpoint REST API dan data class request/response |
| repositori | Perantara ViewModel dan API |
| ui/theme | Tema bawaan template (warna dipanggil dari res/values/colors.xml) |
| uicontroller | Daftar rute (subpackage route) dan NavHost |
| view | Layar-layar Compose |
| viewmodel | ViewModel dan state |

## 5. Status Fitur

Legenda: ⬜ belum | 🔄 dikerjakan | ✅ selesai

| No | Fitur | Status |
| --- | --- | --- |
| 1 | Setup proyek, MVVM, Navigation Compose | ✅ |
| 2 | Autentikasi (login, register, JWT, refresh token) | ⬜ |
| 3 | Kelola User (CRUDS) | ⬜ |
| 4 | Kelola Jadwal Asistensi (CRUDS) | ⬜ |
| 5 | Kelola QR Code Harian (CRUDS) | ⬜ |
| 6 | Scan QR dan klaim MBG | ⬜ |
| 7 | Kelola Log Pengambilan (CRUDS) | ⬜ |
| 8 | Broadcast manual (CRUDS) | ⬜ |

## 6. Progress Mingguan (Weekly Progress)

### Minggu 1 (23 November 2026 - 29 November 2026)

- **Inisialisasi Proyek** (`[hash]`): Initial commit project Compose dengan Min SDK 24.
- **Dokumentasi Awal** (`[hash]`): Penambahan README awal berisi deskripsi, teknologi, dan tabel status fitur.
- **Dependency dan Struktur Folder** (`[hash]`): Penambahan Navigation Compose dan ViewModel Compose, serta pembuatan folder apiservice, repositori, uicontroller, view, dan viewmodel.
- **Palet Warna Dark** (`[hash]`): Penambahan palet warna dark di res/values/colors.xml yang dipanggil langsung dari layar.
- **Resource Teks dan Jarak** (`[hash]`): Pengaturan strings.xml untuk judul layar dan label tombol, serta dimens.xml untuk padding.
- **Layar Kosong** (`[hash]`): Pembuatan layar Login, Register, Beranda Admin, dan Beranda Pendamping di package view.
- **Navigasi Antar Layar** (`[hash]`): Pembuatan rute (subpackage route) dan NavHost di uicontroller, serta tombol sementara untuk berpindah antarlayar.
- **Update Dokumentasi** (`[hash]`): Pembaruan status fitur dan progress mingguan minggu 1.

## 7. Cara Menjalankan

1. Clone repositori ini.
2. Buka di Android Studio ([versi Android Studio]) dan tunggu Gradle sync selesai.
3. Jalankan pada emulator atau perangkat Android dengan API 24 ke atas.

Pada tahap ini aplikasi masih berupa tampilan kosong dengan navigasi antarlayar,
dan belum terhubung ke backend. Konfigurasi base URL dan langkah menjalankan
backend akan ditambahkan saat fitur autentikasi dikerjakan.
