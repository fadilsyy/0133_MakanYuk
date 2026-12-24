# MakanYuk - Sistem Pengambilan MBG Asisten dan Instruktur

Aplikasi mobile Android (Jetpack Compose + MVVM) untuk mengelola pengambilan jatah makan siang bagi Asisten dan Instruktur melalui satu QR Code harian yang dibuat otomatis oleh sistem. Pengambilan hanya untuk Asisten dan Instruktur yang memiliki jadwal mengajar pada hari itu, satu kali per orang per hari. Project akhir mata kuliah Pengembangan Aplikasi Mobile 2026 (individu, A. Muh. Fadil Asytar, NIM 20240140133).

## 1. Peran Pengguna

| Peran | Hak Akses & Fitur |
| :--- | :--- |
| **Super Admin** | Satu akun, kontrol penuh; satu-satunya yang dapat membuat dan mengelola akun Admin; juga dapat melakukan semua fitur Admin. |
| **Admin** | Boleh lebih dari satu; mengelola akun Asisten dan Instruktur (manual atau impor CSV, unduh template CSV, reset password), mengelola jadwal mengajar, mengirim broadcast makan siang, mengelola log broadcast. Tidak dapat membuat akun Admin. |
| **Asisten dan Instruktur** | Login, memindai QR untuk mengambil makan siang, melihat informasi sendiri (nama, jenis, hari mengajar, status pengambilan hari ini), mengganti password, menerima notifikasi makan siang. |

> **Catatan:** Akun Asisten dan Instruktur tidak dapat mendaftar sendiri; akun dibuat oleh Super Admin atau Admin.

## 2. Aturan Utama Sistem

1. Hak pengambilan ditentukan oleh hari mengajar pada jadwal (Senin-Sabtu; hari Minggu tidak ada makan siang).
2. Satu jatah per orang per hari, walaupun mengajar lebih dari satu mata kuliah/kelas.
3. QR Code dibuat otomatis oleh sistem setiap pukul 07.00 (Senin sampai Sabtu), satu QR bersama, berlaku 24 jam sejak dibuat, lalu kedaluwarsa otomatis. QR tidak disimpan di database.
4. Jumlah makan siang mengikuti jumlah Asisten dan Instruktur yang berjadwal pada hari itu.
5. Scan ditolak dengan pesan "QR tidak valid", "Hari ini bukan jadwal Anda", atau pesan jika sudah mengambil hari ini.
6. Broadcast makan siang dikirim manual oleh Admin/Super Admin, lalu sistem mengirim notifikasi Firebase setiap 1 jam hanya kepada yang berjadwal hari itu dan belum mengambil; berhenti jika QR kedaluwarsa atau tidak ada penerima.
7. Log broadcast dapat dicari berdasarkan nama atau hari, difilter 1/2/3 bulan, ditambah, diubah keterangannya, dan dihapus.

## 3. Repositori

| Komponen | Repositori |
| :--- | :--- |
| **Aplikasi Mobile** | `0133_MakanYuk` (repo ini, branch `eksperimen`) |
| **REST API** | `0133_API_MakanYuk` (https://github.com/fadilsyy/0133_API_MakanYuk.git) |

## 4. Teknologi

| Kategori | Teknologi |
| :--- | :--- |
| **UI** | Jetpack Compose, Material 3 (tema terang — Warm Culinary Daylight, font Plus Jakarta Sans) |
| **Navigasi** | Navigation Compose |
| **Arsitektur** | MVVM |
| **Jaringan** | Retrofit dan OkHttp |
| **Serialisasi JSON** | kotlinx serialization |
| **Penyimpanan Token Lokal** | DataStore Preferences |
| **Autentikasi** | JWT: access token + refresh token |
| **Backend** | Express (Node.js), REST API, JSON |
| **Database** | MySQL (Room tidak digunakan) |
| **Notifikasi** | Firebase Cloud Messaging (direncanakan) |
| **Min SDK** | API 24 |
| **Compile / Target SDK** | API 37 |
| **Kotlin** | 2.2.10 |
| **Android Gradle Plugin (AGP)** | 9.5.3 |

## 5. Struktur Data

Struktur data sistem mencakup entitas **Akun**, **Admin**, **Asisten**, dan **Jadwal** (detail ERD ada di dokumen SRS Appendix B). Log dikelola sebagai fitur CRUDS tetapi bukan entitas ERD.

## 6. Struktur Folder

Folder di dalam `app/src/main/java/com/example/makanyuk`:

| Folder | Keterangan |
| :--- | :--- |
| `apiservice` | `KonfigurasiApi` (alamat `BASE_URL`), `ApiService`, `PenyisipToken`, dan `PembaruToken` |
| `modeldata` | Data class `@Serializable` untuk permintaan/respons API dan `ResponsApi` |
| `repositori` | `AplikasiMakanYuk`, `AppContainer`, `HasilApi`, dan 7 repository (`Sesi`, `Auth`, `Admin`, `Anggota`, `Jadwal`, `Log`, `Saya`) |
| `ui/theme` | Warna (Warm Culinary Daylight), tema Material 3, dan tipografi (Plus Jakarta Sans) |
| `uicontroller` | `DestinasiNavigasi` dan `PetaNavigasi` (NavHost dan pengarah sesi) |
| `uicontroller/route` | Satu object untuk tiap rute (23 rute beserta argumen navigasi) |
| `view` | Layar Compose dan komponen bersama (`KomponenBersama`) |
| `viewmodel` | Seluruh ViewModel layar (sesi, login, beranda, informasi, daftar, form), `PenyediaViewModel`, dan `Validasi` |

## 7. Status Fitur

Legenda status: ⬜ belum | 🔄 dikerjakan | ✅ selesai

Autentikasi, ringkasan beranda, seluruh CRUDS inti, reset password, informasi, dan ganti password sudah terhubung ke REST API. Layar Impor CSV dan Broadcast sudah tersedia sebagai placeholder (`"Belum tersedia"`), sedangkan QR Harian, Scan QR, dan notifikasi Firebase dijadwalkan pada Minggu 5–6.

| No | Fitur | Status |
| :---: | :--- | :---: |
| 1 | Setup proyek, struktur MVVM, Navigation Compose, tema Material 3 (Warm Culinary Daylight v2), dan antarmuka seluruh layar | ✅ |
| 2 | Autentikasi (login satu pintu, logout, JWT access token + refresh token) | ✅ |
| 3 | Kelola Akun Admin (CRUDS, khusus Super Admin) | ✅ |
| 4 | Kelola Akun Asisten dan Instruktur (CRUDS & reset password selesai; impor CSV dan unduh template CSV belum) | 🔄 |
| 5 | Kelola Jadwal Mengajar (CRUDS) | ✅ |
| 6 | Log Broadcast (CRUDS, cari dengan filter 1/2/3 bulan dan nama/hari) | ✅ |
| 7 | QR Code harian otomatis | ⬜ |
| 8 | Scan QR dan pencatatan pengambilan otomatis | ⬜ |
| 9 | Broadcast makan siang dan notifikasi berkala (Firebase) | ⬜ |
| 10 | Informasi Asisten/Instruktur dan ganti password | ✅ |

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

### Minggu 3 (7 Desember 2026 - 13 Desember 2026)
- **Perombakan ulang proyek** (`895594f`): Memulai ulang dari proyek kosong di branch `eksperimen` dengan riwayat commit lama tetap dipertahankan.
- **Dependensi dan tema gelap** (`528aa29`): Menata ulang dependensi serta menyiapkan resource warna, dimensi, string, tema, dan tipografi.
- **Komponen bersama** (`b4659d5`): Membuat komponen Compose yang dipakai ulang, seperti kartu kaca, tombol, kolom input, chip, dan navigasi bawah.
- **Arsitektur, login, dan beranda** (`f5e3011`): Menyusun package, rute, dan navigasi, serta layar Login, beranda tiap peran, dan Informasi.
- **Layar daftar, impor CSV, dan broadcast** (`5e3ccd8`): Membuat layar Kelola Admin, Asisten, Instruktur, Jadwal, dan Log Broadcast beserta ViewModel, serta layar Impor CSV dan Broadcast.
- **Form tambah dan ubah** (`783d73c`): Membuat seluruh form tambah dan ubah serta menyambungkan navigasinya.

### Minggu 4 (14 Desember 2026 - 20 Desember 2026)
- **Fondasi API, model data, dan repository** (`ac2afcf`): Menambahkan model `@Serializable`, `ResponsApi`, `ApiService` (26 endpoint), `HasilApi`, 7 repository, `AppContainer`, dan penyimpanan sesi DataStore Preferences.
- **Fondasi UI bersama, validasi, dan ViewModel factory** (`7ec4a19`): Menambahkan komponen UI bersama, `Validasi.kt`, argumen route navigasi (`uname`, `hari`, `id_log`), resource `strings.xml`, `PenyediaViewModel`, serta halaman placeholder Impor CSV dan Broadcast.
- **Autentikasi, persistensi sesi, dan pembaruan token otomatis** (`f90514a`): Mengimplementasikan login ke REST API, penyimpanan sesi di DataStore, `PenyisipToken`, `PembaruToken` (refresh JWT otomatis), `SesiViewModel` penentu layar awal, serta logout dengan dialog konfirmasi.
- **CRUDS Admin, Asisten, Instruktur, dan reset password** (`af2c191`): Menghubungkan layar daftar dan form Admin (khusus Super Admin), Asisten, dan Instruktur ke API beserta pencarian, hapus, dan reset password.
- **CRUDS Jadwal Mengajar dan Log Broadcast** (`eaa3fb2`): Menghubungkan layar daftar dan form Jadwal dan Log Broadcast ke API, termasuk pencarian dan filter 1/2/3 bulan.
- **Ringkasan beranda, profil pengguna, dan ganti password** (`644afd4`): Menghubungkan ringkasan beranda Admin/Super Admin, beranda Asisten/Instruktur, layar Informasi, serta fitur ganti password ke API.
- **Redesign UI ke Material 3 Warm Culinary Daylight v2** (`9a195c0`, `8c4dc0d`, `c57a461`): Merombak tampilan dari tema gelap ke tema terang Warm Culinary Daylight dengan tipografi Plus Jakarta Sans, pembaruan tata letak, state muat/kosong/gagal, copywriting, dan perbaikan badge peran admin.

### Minggu 5 (21 Desember 2026 - 27 Desember 2026 — Sedang Berjalan)
**Sudah dikerjakan:**
- **Penambahan aset font Plus Jakarta Sans** (`02c3fb4`): Menyertakan berkas font `.ttf` Plus Jakarta Sans ke `app/src/main/res/font` untuk kelengkapan build.

**Target selanjutnya (diprioritaskan, termasuk lanjutan pengujian dari Minggu 4):**
- **[Prioritas 0]** Menyelesaikan verifikasi dan pengujian menyeluruh fitur berjalan (autentikasi, refresh token, CRUDS Admin/Asisten/Instruktur/Jadwal/Log, informasi, dan ganti password) bersama backend REST API.
- **[Prioritas 1] QR Code harian otomatis:** Mengintegrasikan endpoint dan tampilan QR harian (otomatis pukul 07.00, Senin–Sabtu, berlaku 24 jam) pada sisi Admin/Super Admin.
- **[Prioritas 1] Scan QR dan pencatatan pengambilan otomatis:** Mengintegrasikan pemindai QR di sisi Asisten/Instruktur, validasi jadwal dan jatah 1x/hari beserta pesan penolakan, serta pembaruan otomatis status pengambilan di Beranda dan Informasi.

### Rencana Minggu 6 (28 Desember 2026 - 3 Januari 2027)
- **[Prioritas 2] Impor CSV dan unduh template CSV:** Mengaktifkan unduh template, pemilihan berkas CSV, unggah ke API, dan pelaporan hasil/galat pada layar Impor CSV untuk menuntaskan fitur Kelola Asisten dan Instruktur (`🔄` → `✅`).
- **[Prioritas 3] Broadcast makan siang dan notifikasi berkala (Firebase):** Menyiapkan Firebase Cloud Messaging, registrasi token perangkat, mengaktifkan layar Broadcast, dan memverifikasi pengingat berkala tiap 1 jam berhenti otomatis setelah pengguna scan atau QR kedaluwarsa.
- **[Prioritas 4] Pengujian end-to-end dan finalisasi:** Menguji seluruh skenario 4 peran beserta kasus tepi (token kedaluwarsa, hari Minggu, scan ganda, koneksi terputus), memeriksa build release, dan menyelaraskan dokumentasi akhir.

## 9. Cara Menjalankan

Jalankan backend `0133_API_MakanYuk` dan database MySQL terlebih dahulu. Buka proyek ini di Android Studio terbaru yang mendukung AGP 9.5.3, tunggu Gradle sync selesai, lalu atur konstanta `BASE_URL` di `app/src/main/java/com/example/makanyuk/apiservice/KonfigurasiApi.kt` ke alamat server backend (misalnya `http://10.0.2.2:<port>/api/v1/` untuk emulator; build debug sudah mengizinkan HTTP cleartext lewat `app/src/debug/AndroidManifest.xml`, dan jangan meng-commit alamat server asli ke repositori). Jalankan aplikasi pada emulator/perangkat API 24 atau lebih tinggi, lalu login menggunakan akun yang terdaftar di backend. Fitur autentikasi, ringkasan beranda, seluruh CRUDS inti, reset password, informasi, dan ganti password sudah aktif; fitur QR harian, Scan QR, Impor CSV, dan Broadcast FCM dijadwalkan pada Minggu 5–6.
