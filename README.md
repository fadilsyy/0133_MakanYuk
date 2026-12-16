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
| **UI** | Jetpack Compose, Material 3 (tema gelap) |
| **Navigasi** | Navigation Compose |
| **Arsitektur** | MVVM |
| **Jaringan** | Retrofit dan OkHttp (terpasang, belum dipakai) |
| **Serialisasi JSON** | kotlinx serialization (terpasang, belum dipakai) |
| **Penyimpanan Token Lokal** | DataStore Preferences (direncanakan) |
| **Autentikasi** | JWT: access token + refresh token (direncanakan) |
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
| `apiservice` | `KonfigurasiApi` (alamat `BASE_URL`) |
| `modeldata` | Data class dan data contoh |
| `repositori` | Kelas `Application` (`AplikasiMakanYuk`) dan `AppContainer` |
| `ui/theme` | Warna, tema, dan tipografi |
| `uicontroller` | `DestinasiNavigasi` dan `PetaNavigasi` (NavHost) |
| `uicontroller/route` | Satu object untuk tiap rute (23 rute) |
| `view` | Layar Compose dan komponen bersama |
| `viewmodel` | ViewModel untuk layar daftar |

## 7. Status Fitur

Legenda status: ⬜ belum | 🔄 dikerjakan | ✅ selesai

Status fitur 2 sampai 10 menunjukkan fungsinya. Tampilan statisnya sudah tersedia, kecuali QR Harian dan Scan QR.

| No | Fitur | Status |
| :---: | :--- | :---: |
| 1 | Setup proyek, struktur MVVM, Navigation Compose, tema, dan UI/UX statis seluruh layar | ✅ |
| 2 | Autentikasi (login satu pintu, logout, JWT access token + refresh token) | ⬜ |
| 3 | Kelola Akun Admin (CRUDS, khusus Super Admin) | ⬜ |
| 4 | Kelola Akun Asisten dan Instruktur (CRUDS, impor CSV, unduh template CSV, reset password) | ⬜ |
| 5 | Kelola Jadwal Mengajar (CRUDS) | ⬜ |
| 6 | Log Broadcast (CRUDS, cari dengan filter 1/2/3 bulan dan nama/hari) | ⬜ |
| 7 | QR Code harian otomatis | ⬜ |
| 8 | Scan QR dan pencatatan pengambilan otomatis | ⬜ |
| 9 | Broadcast makan siang dan notifikasi berkala (Firebase) | ⬜ |
| 10 | Informasi Asisten/Instruktur dan ganti password | ⬜ |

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

### Rencana Minggu 4 (14 Desember 2026 - 20 Desember 2026)
- Menambahkan validasi form, pesan kesalahan, dan dialog konfirmasi (hapus, reset password).
- Menambahkan `PenyediaViewModel` dan repository.
- Menyiapkan database MySQL dan REST API.
- Mengintegrasikan aplikasi dengan backend, termasuk login dan penyimpanan token.
- Menguji fitur CRUDS (tambah, lihat, ubah, hapus, cari, filter).

## 9. Cara Menjalankan

Gunakan Android Studio versi terbaru yang mendukung AGP 9.5.3, buka folder project, tunggu Gradle sync, lalu jalankan pada emulator/perangkat API 24 atau lebih tinggi. Alamat backend diatur pada konstanta `BASE_URL` di file `apiservice/KonfigurasiApi.kt` (nilai awal `10.0.2.2` untuk emulator). Saat ini aplikasi menampilkan UI statis: pilih peran di layar Login untuk melihat beranda masing-masing. Login, CRUDS, dan koneksi ke API belum diimplementasikan.
