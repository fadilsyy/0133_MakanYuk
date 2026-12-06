# MakanYuk - Sistem Pengambilan MBG Asisten dan Instruktur

Aplikasi mobile Android (Jetpack Compose + MVVM) untuk mencatat pengambilan jatah makan siang bagi asisten dan instruktur melalui satu QR Code harian yang dibuat otomatis oleh sistem. Pengambilan hanya untuk asisten/instruktur yang memiliki jadwal mengajar pada hari itu, dan satu kali per orang per hari. Project akhir mata kuliah Pengembangan Aplikasi Mobile 2026 (individu, A. Muh. Fadil Asytar, NIM 20240140133).

## 1. Peran Pengguna

| Peran | Hak Akses & Fitur |
| :--- | :--- |
| **Super Admin** | Satu akun, kontrol penuh; satu-satunya yang dapat membuat dan mengelola akun Admin; juga dapat melakukan semua fitur Admin. |
| **Admin** | Boleh lebih dari satu; mengelola akun Asisten (manual atau impor CSV, unduh template CSV, reset password), mengelola jadwal mengajar Asisten, melihat dan mengelola log pengambilan, mengirim broadcast makan siang. Tidak dapat membuat akun Admin. |
| **Asisten** *(berperan Asisten atau Instruktur)* | Login, memindai QR untuk mengambil makan siang, melihat informasi sendiri (nama, peran, hari mengajar, status pengambilan hari ini), mengganti password, menerima notifikasi makan siang. |

> **Catatan:** Akun Asisten tidak dapat mendaftar sendiri; akun dibuat oleh Super Admin atau Admin.

## 2. Aturan Utama Sistem

1. Hak pengambilan ditentukan oleh hari mengajar Asisten pada jadwal (Senin-Sabtu; hari Minggu tidak ada makan siang).
2. Satu jatah per Asisten per hari, walaupun mengajar lebih dari satu mata kuliah/kelas.
3. QR Code dibuat otomatis oleh sistem setiap pukul 07.00 (Senin sampai Sabtu), satu QR bersama untuk semua Asisten, berlaku 24 jam sejak dibuat, lalu kedaluwarsa otomatis. QR tidak disimpan di database.
4. Jumlah makan siang mengikuti jumlah Asisten yang mengajar pada hari itu.
5. Scan ditolak dengan pesan "QR tidak valid" atau "Hari ini bukan jadwal Anda" atau pesan jika sudah mengambil hari ini.
6. Broadcast makan siang dikirim manual oleh Admin/Super Admin, lalu sistem mengirim notifikasi Firebase setiap 1 jam hanya kepada Asisten yang mengajar hari itu dan belum mengambil; berhenti jika QR kedaluwarsa atau tidak ada penerima.
7. Log pengambilan dibuat otomatis saat scan berhasil (berisi id Asisten, id jadwal, tanggal). Log yang berusia lebih dari 3 bulan dihapus otomatis; hapus manual hanya boleh untuk log berusia di bawah 3 bulan.

## 3. Repositori

| Komponen | Repositori |
| :--- | :--- |
| **Aplikasi Mobile** | `0133_MakanYuk` (repo ini) |
| **REST API** | `0133_API_MakanYuk` (https://github.com/fadilsyy/0133_API_MakanYuk.git) |

## 4. Teknologi

| Kategori | Teknologi |
| :--- | :--- |
| **UI** | Jetpack Compose |
| **Navigasi** | Navigation Compose |
| **Arsitektur** | MVVM |
| **Jaringan** | Retrofit dan OkHttp |
| **Serialisasi JSON** | kotlinx serialization |
| **Penyimpanan Token Lokal** | DataStore Preferences |
| **Autentikasi** | JWT (access token + refresh token) |
| **Backend** | Express (Node.js), REST API, JSON |
| **Database** | MySQL (Room tidak digunakan) |
| **Notifikasi** | Firebase Cloud Messaging |
| **Min SDK** | API 24 |
| **Compile / Target SDK** | API 37 |
| **Kotlin** | 2.2.10 |
| **Android Gradle Plugin (AGP)** | 9.5.3 |

## 5. Struktur Data

Struktur data sistem mencakup entitas **Akun**, **Admin**, **Asisten**, dan **Jadwal** (detail ERD ada di dokumen SRS Appendix B). Log pengambilan dikelola sebagai fitur CRUDS tetapi bukan entitas ERD.

## 6. Struktur Folder

Folder di dalam `app/src/main/java/com/example/makanyuk`:

| Folder | Keterangan |
| :--- | :--- |
| `AplikasiMakanYuk.kt` *(package root)* | Kelas `Application` yang membuat container |
| `apiservice` | `ApiService` (belum ada endpoint) dan `RetrofitClient` |
| `repositori` | `TokenStorage` (DataStore) dan `ContainerApp` / `DefaultContainerApp` (dependency injection manual) |
| `ui/theme` | Warna aplikasi dipasang ke tema Material dari `res/values/colors.xml` |
| `uicontroller` | NavHost |
| `uicontroller/route` | Daftar rute |
| `view` | Layar Compose |
| `viewmodel` | ViewModel dan state |

## 7. Status Fitur

Legenda status: ⬜ belum | 🔄 dikerjakan | ✅ selesai

| No | Fitur | Status |
| :---: | :--- | :---: |
| 1 | Setup proyek, struktur MVVM, Navigation Compose, tema, dan fondasi jaringan (Retrofit, DataStore) | ✅ |
| 2 | Autentikasi (login satu pintu, logout, JWT access token + refresh token) | ⬜ |
| 3 | Kelola Akun Admin (CRUDS, khusus Super Admin) | ⬜ |
| 4 | Kelola Akun Asisten (CRUDS, termasuk impor CSV, unduh template CSV, reset password) | ⬜ |
| 5 | Kelola Jadwal Mengajar Asisten (CRUDS) | ⬜ |
| 6 | Log Pengambilan (CRUDS: create otomatis, ubah jadwal, hapus manual, cari dengan filter 1/2/3 bulan dan nama/hari) | ⬜ |
| 7 | QR Code harian otomatis | ⬜ |
| 8 | Scan QR dan pencatatan pengambilan otomatis | ⬜ |
| 9 | Broadcast makan siang dan notifikasi berkala (Firebase) | ⬜ |
| 10 | Informasi Asisten dan ganti password | ⬜ |

## 8. Progress Mingguan

### Minggu 1 (23 November 2026 - 29 November 2026)
- **Inisialisasi proyek dan dokumentasi awal** (`0eb2259`, `d4d6784`): Membuat repositori awal proyek MakanYuk beserta berkas README awal yang memuat deskripsi dan tabel status fitur.
- **Konfigurasi struktur folder dan dependensi navigasi** (`e5a7a26`): Menambahkan dependensi Navigation Compose dan menyiapkan struktur folder proyek.
- **Pengaturan resource warna, string, dan dimensi** (`1f5474a`, `f2d52aa`, `1ec6079`): Menambahkan palet warna dark di `colors.xml`, menyesuaikan dokumentasi dengan palet warna, serta mengatur `strings.xml` dan `dimens.xml`.
- **Pembuatan layar awal dan navigasi** (`92700c9`, `2739c18`): Menambahkan layar kosong untuk autentikasi dan beranda serta memasang navigasi antarlayar di `uicontroller`.

### Minggu 2 (30 November 2026 - 6 Desember 2026)
- **Penyesuaian peran Asisten, beranda Super Admin, dan penghapusan Register** (`6df3acd`, `21fcccc`): Mengganti istilah Pendamping menjadi Asisten, menambahkan beranda Super Admin, serta menghapus layar Register.
- **Perbaikan navigasi dan pengelolaan back stack** (`2b1303a`): Membersihkan back stack saat berpindah antara layar login dan beranda.
- **Penerapan tema gelap dan perapian MainActivity** (`06d2acf`, `b67caad`, `ae98357`): Memasang palet warna dark MakanYuk ke tema Material, mengubah tema XML menjadi gelap agar tidak berkilat saat mulai, serta merapikan `MainActivity`.
- **Konfigurasi dependensi jaringan, serialisasi, DataStore, dan manifest** (`4ac47a6`, `0af046e`, `4ed8a68`, `561507f`): Menambahkan dependensi Retrofit, kotlinx serialization, dan DataStore Preferences, menyeragamkan versi lifecycle, serta memperbarui `AndroidManifest.xml`.
- **Pembuatan fondasi penyimpanan token dan klien HTTP** (`15906ae`, `bff2644`, `6116aaf`): Membuat `TokenStorage` berbasis DataStore Preferences, interface `ApiService` kosong, serta `RetrofitClient` dengan serialisasi JSON dan auth interceptor.
- **Penerapan dependency injection manual** (`5944342`, `d521d4e`): Membuat `ContainerApp` dan `DefaultContainerApp` beserta kelas `AplikasiMakanYuk` untuk inisialisasi container secara lazy.

## 9. Cara Menjalankan

Gunakan Android Studio versi terbaru yang mendukung AGP 9.5.3, buka folder project, tunggu Gradle sync, jalankan pada emulator/perangkat API 24 atau lebih tinggi. Konfigurasi base URL backend dan langkah menjalankan backend akan ditambahkan saat integrasi API dimulai. Alamat backend diatur pada konstanta `BASE_URL` di file `RetrofitClient.kt` (nilai awal adalah placeholder untuk emulator dan harus disesuaikan dengan alamat API), dan aplikasi baru menampilkan kerangka layar; login dan koneksi ke API belum diimplementasikan.
