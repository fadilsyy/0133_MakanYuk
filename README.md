# MakanYuk - Sistem Pengambilan MBG Asisten dan Instruktur

Aplikasi mobile Android (Jetpack Compose + MVVM) untuk mengelola pengambilan jatah makan siang bagi Asisten dan Instruktur melalui satu QR Code harian yang dibuat otomatis oleh sistem. Pengambilan hanya untuk Asisten dan Instruktur yang memiliki jadwal mengajar pada hari itu, satu kali per orang per hari. Project akhir mata kuliah Pengembangan Aplikasi Mobile 2026 (individu, A. Muh. Fadil Asytar, NIM 20240140133). Due date proyek: **1 Januari 2027**.

## 1. Peran Pengguna

| Peran | Hak Akses & Fitur |
| :--- | :--- |
| **Super Admin** | Satu akun, kontrol penuh; satu-satunya yang dapat membuat dan mengelola akun Admin; juga dapat melakukan semua fitur Admin. |
| **Admin** | Boleh lebih dari satu; mengelola akun Asisten dan Instruktur (Speed Dial: *Template CSV*, *Impor CSV*, dan *Tambah Manual*; reset password), mengelola mata kuliah, periode akademik, dan jadwal mengajar, menampilkan QR harian, memantau *Pengambilan Hari Ini*, mengirim broadcast makan siang, serta mengelola log broadcast. Tidak dapat membuat akun Admin. |
| **Asisten dan Instruktur** | Login, memindai QR untuk mengambil makan siang, melihat informasi sendiri (nama, jenis, hari mengajar, status pengambilan hari ini), mengganti password, mengatur *Kurangi Animasi* pada tab Akun (seragam lintas peran), dan menerima notifikasi makan siang. |

> **Catatan:** Akun Asisten dan Instruktur tidak dapat mendaftar sendiri; akun dibuat oleh Super Admin atau Admin.

## 2. Aturan Utama Sistem

1. Hak pengambilan ditentukan oleh hari mengajar pada jadwal (Senin-Sabtu; hari Minggu tidak ada makan siang).
2. Satu jatah per orang per hari, walaupun mengajar lebih dari satu mata kuliah/kelas.
3. QR Code dibuat otomatis oleh sistem setiap pukul 07.00 WIB (Senin sampai Sabtu), satu QR bersama, berlaku pukul 07.00–19.00 WIB lalu kedaluwarsa otomatis. QR tidak disimpan di database.
4. Jumlah makan siang mengikuti jumlah Asisten dan Instruktur berstatus Aktif yang berjadwal pada hari itu pada periode aktif.
5. Scan ditolak dengan pesan "QR tidak valid", "Hari ini bukan jadwal Anda", atau pesan jika sudah mengambil hari ini.
6. Broadcast makan siang dikirim manual oleh Admin/Super Admin, lalu sistem mengirim notifikasi Firebase setiap 1 jam hanya kepada yang berjadwal hari itu dan belum mengambil; berhenti otomatis saat QR kedaluwarsa (19.00 WIB) atau tidak ada lagi penerima.
7. Log broadcast tercatat otomatis saat notifikasi terkirim (read-only), dapat dicari berdasarkan nama atau hari, difilter 1/3/6/12 bulan terakhir dan > 12 bulan, menampilkan panel detail saat baris diketuk, dan dihapus (satuan atau massal) setelah melewati retensi 12 bulan.

## 3. Repositori

| Komponen | Repositori |
| :--- | :--- |
| **Aplikasi Mobile** | `0133_MakanYuk` (repo ini, branch `master`) |
| **REST API** | `0133_API_MakanYuk` (https://github.com/fadilsyy/0133_API_MakanYuk.git) |

## 4. Teknologi

| Kategori | Teknologi |
| :--- | :--- |
| **UI** | Jetpack Compose, Material 3 (tema terang — Editorial Espresso & Pandan, font Plus Jakarta Sans, dukungan *Reduced Motion*) |
| **Navigasi** | Navigation Compose |
| **Arsitektur** | MVVM |
| **Jaringan** | Retrofit dan OkHttp |
| **Serialisasi JSON** | kotlinx serialization |
| **Penyimpanan Token Lokal** | DataStore Preferences |
| **Autentikasi** | JWT: access token + refresh token (rotasi token, pencabutan sesi, dan pemeriksaan kedaluwarsa lokal) |
| **QR Code & Kamera** | ZXing Core (pembuatan QR), CameraX dan ML Kit Barcode Scanning (pemindaian QR) |
| **Backend** | Express (Node.js), REST API, JSON |
| **Database** | MySQL (Room tidak digunakan) |
| **Notifikasi** | Firebase Cloud Messaging (FCM) |
| **Min SDK** | API 24 |
| **Compile / Target SDK** | Compile API 37 / Target API 36 |
| **Kotlin** | 2.2.10 |
| **Android Gradle Plugin (AGP)** | 9.5.3 |

## 5. Struktur Data

Struktur data di sisi backend MySQL terdiri dari 7 tabel: `person` (Super Admin, Admin, Asisten Dosen, Instruktur), `periode_akademik`, `matakuliah`, `penugasan`, `pengambilan_harian`, `perangkat` (token FCM), dan `log_broadcast`.

## 6. Struktur Folder

Folder di dalam `app/src/main/java/com/example/makanyuk`:

| Folder | Keterangan |
| :--- | :--- |
| `apiservice` | `KonfigurasiApi` (alamat `BASE_URL`), `ApiService`, `PenyisipToken`, dan `PembaruToken` |
| `modeldata` | Data class `@Serializable` untuk permintaan/respons API dan `ResponsApi` |
| `notifikasi` | `PengelolaNotifikasi` (kanal & tampilan notifikasi) dan `LayananNotifikasiMakanYuk` (`FirebaseMessagingService`) |
| `repositori` | `AplikasiMakanYuk`, `AppContainer`, `HasilApi`, dan 10 repository (`Sesi`, `Auth`, `Admin`, `Anggota`, `Jadwal`, `Log`, `Saya`, `Qr`, `Master`, `Broadcast`) |
| `ui/theme` | Warna (Editorial Espresso & Pandan), tema Material 3 (`LocalReducedMotion`), dan tipografi (Plus Jakarta Sans) |
| `uicontroller` | `DestinasiNavigasi` dan `PetaNavigasi` (NavHost dan pengarah sesi) |
| `uicontroller/route` | Satu object untuk tiap rute (32 rute beserta argumen navigasi) |
| `view` | Layar Compose, komponen bersama (`KomponenBersama`), dan generator bitmap QR (`PembuatBitmapQr`) |
| `viewmodel` | Seluruh ViewModel layar (sesi, login, beranda, informasi, daftar, form), `PenyediaViewModel`, dan `Validasi` |

## 7. Status Fitur

Legenda status: ⬜ belum | 🔄 dikerjakan | ✅ selesai

Seluruh fitur utama (autentikasi dengan rotasi token, ringkasan beranda, pemantauan Pengambilan Hari Ini, CRUDS inti & master data, ekspor template & impor CSV terpisah, reset/ganti password, informasi, QR Harian, Scan QR, Broadcast FCM berkala, dan Log Broadcast read-only dengan retensi 12 bulan) telah terhubung ke REST API.

| No | Fitur | Status |
| :---: | :--- | :---: |
| 1 | Setup proyek, struktur MVVM, Navigation Compose, tema Material 3 (Editorial Espresso & Pandan), logo/ikon aplikasi, navigasi 4 tab Admin / 3 tab Pengguna, *Reduced Motion*, dan antarmuka seluruh layar | ✅ |
| 2 | Autentikasi (login satu pintu, logout pencabutan token, JWT access token + refresh token dengan rotasi & pemeriksaan kedaluwarsa lokal) | ✅ |
| 3 | Kelola Akun Admin (CRUDS, detail, reset password, khusus Super Admin) | ✅ |
| 4 | Kelola Akun Asisten dan Instruktur (CRUDS, reset password, Speed Dial: *Template CSV* dengan konfirmasi, *Impor CSV* 2 langkah, *Tambah Manual*) | ✅ |
| 5 | Kelola Mata Kuliah (urutan kode natural, `MKWU` di bawah), Periode Akademik (persiapan & aktivasi), dan Jadwal Mengajar (CRUDS, Speed Dial: *Template CSV* & *Impor CSV Jadwal*) | ✅ |
| 6 | Log Broadcast (read-only, cari nama/hari, filter `1/3/6/12 bulan terakhir` & `> 12 bulan`, panel detail bawah, retensi 12 bulan & hapus massal) | ✅ |
| 7 | QR Code harian otomatis (07.00–19.00 WIB, Senin–Sabtu) & unduh gambar QR harian (PNG) | ✅ |
| 8 | Scan QR, pencatatan pengambilan otomatis, dan pemantauan *Pengambilan Hari Ini* | ✅ |
| 9 | Broadcast makan siang dan notifikasi berkala (Firebase Cloud Messaging) | ✅ |
| 10 | Tab Akun seragam lintas peran, informasi Asisten/Instruktur, ganti password (*ModalBottomSheet*), dan *Kurangi Animasi* | ✅ |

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

### Minggu 5 (21 Desember 2026 - 27 Desember 2026)
- **Penambahan aset font Plus Jakarta Sans** (`02c3fb4`): Menyertakan berkas font `.ttf` Plus Jakarta Sans ke `app/src/main/res/font` untuk kelengkapan build.
- **Penyelarasan manifest, jadwal mata kuliah, validasi, dan status anggota** (`faf8fb8`): Menghapus `usesCleartextTraffic` dari manifest utama, menambah izin `CAMERA`, mendukung pilihan `kode_mk` dan pengelompokan `(uname, kode_mk)` pada Kelola/Form Jadwal, memperbaiki normalisasi `id_tele` numerik serta aturan validasi agar selaras dengan backend revisi, dan menampilkan badge/filter status `Nonaktif` pada Asisten dan Instruktur. *(Backend: endpoint `GET /api/v1/matakuliah`.)*
- **Fondasi dependensi, data layer QR, dan layar QR Harian** (`59cf61b`): Menambahkan dependensi ZXing Core, CameraX, dan ML Kit Barcode Scanning; membuat `QrModel`, `QrRepository`, endpoint `GET qr/harian` & `POST qr/scan` di `ApiService`, `DestinasiQrHarian`, `QrHarianViewModel`, `PembuatBitmapQr`, dan `QrHarianScreen`; serta menempatkan tombol **QR Harian** di Beranda Admin/Super Admin dan memindahkan Kelola Jadwal ke menu grup. *(Backend: `GET /api/v1/qr/harian` & `POST /api/v1/qr/scan` HMAC-SHA256 stateless dan transaksi atomik `pengambilan_harian`.)*
- **Fitur Scan QR in-app, navigasi bawah 3 tab, dan pembaruan status otomatis** (`baf570b`): Membuat `DestinasiScanQr`, `ScanQrViewModel`, dan `ScanQrScreen` (izin kamera runtime, preview CameraX + ML Kit `QR_CODE`, tombol senter/torch, guard anti-double-scan, dialog hasil semantik `Ke Beranda`/`Scan Lagi`), memperbarui `NavigasiBawah` menjadi 3 tab (`Beranda · Scan · Informasi`), serta menambahkan muat ulang otomatis `GET /saya` saat `ON_RESUME` di Beranda dan Informasi.
- **Mode tampilan QR penuh dan kecerahan layar otomatis** (`94a4ec6`): Menambahkan fitur perbesar QR fullscreen saat ikon extend atau gambar QR diketuk, serta kecerahan layar maksimal otomatis selama berada di layar QR Harian yang kembali ke pengaturan perangkat saat keluar.

### Minggu 6 (28 Desember 2026 - 1 Januari 2027 — Finalisasi & Due Date)
- **Master data, retensi, dan status anggota** (`a7847dc`, `8368bdf`): Menambahkan CRUDS Mata Kuliah dan Periode Akademik (termasuk periode persiapan dan aktivasi periode aktif), aturan retensi 12 bulan, serta penanda status anggota.
- **Log Broadcast read-only dan hapus massal** (`b4cf0a3`, `2cb75ed`, `da9babd`, `3b32754`): Mengubah Log Broadcast menjadi read-only dengan filter hingga `> 12 bulan` dan kunci retensi, serta menambahkan multi-select hapus massal (long-press) dan rubber pull-to-refresh.
- **Perbaikan temuan audit keamanan non-DB** (`b91513e`): Menambahkan reset password Admin, ganti password Admin/Super Admin, pencabutan token saat logout, rate limit autentikasi, dan penyelarasan batas hari QR.
- **Penyempurnaan detail dan pembersihan fitur** (`31e20bd`, `47102e3`, `4477848`, `ff9291f`): Menambahkan `DetailAdminScreen` dan `DetailJadwalScreen`, pencarian anggota/MK tanpa username, multi-pilih MK dengan chip, serta menghapus fitur Monitoring Pengambilan karena tidak ada di SRS.
- **Impor CSV dan unduh template CSV** (`377682d`, `1784644`): Mengimplementasikan unduh template CSV dan pemilihan berkas lewat SAF, impor atomik dengan laporan galat per baris, penyederhanaan dialog hasil scan, serta penyesuaian target SDK ke API 36.
- **Broadcast makan siang dan notifikasi berkala FCM** (`99e876a`): Mengintegrasikan Firebase Cloud Messaging (`POST_NOTIFICATIONS`, registrasi/hapus token otomatis saat login/logout Asisten dan Instruktur), mengaktifkan layar Broadcast dengan status harian, dan menyelaraskan jam operasional QR serta Broadcast ke `07.00–19.00 WIB`.
- **Perapian copywriting RC** (`cc9dd50`): Menyederhanakan teks antarmuka persiapan RC, menghapus string yang tidak terpakai, serta menyembunyikan ID internal dari tampilan.
- **Layar Pengambilan Hari Ini** (`150b1ab`): Menambahkan layar pemantauan *Pengambilan Hari Ini* beserta hitungan filter status pengambilan.
- **Penguatan autentikasi JWT dan netralisasi kartu beranda** (`37a59cf`): Menerapkan rotasi refresh token, pemeriksaan kedaluwarsa sesi lokal, serta menyelaraskan gaya kartu beranda agar netral.
- **Redesign UI Editorial Espresso & Pandan dan audit UI/UX** (`59bb57d`, `5f65176`): Merombak tampilan ke palet *Editorial Espresso & Pandan* dengan dukungan *Reduced Motion*, memisahkan alur *Template CSV* dan *Impor CSV* melalui Speed Dial, serta memperbaiki 10 temuan audit UI/UX dan perapian resource RC.
- **Perbaikan alur, keamanan sesi, penyeragaman akun, dan aset logo** (`a96e871`, `575ccf9`, `034e761`): Memperbaiki 10 bug alur/keamanan sesi dan hardening RC, menyeragamkan tab Akun antar peran beserta *silent refresh* dan konfirmasi keluar aplikasi, serta memasang logo bento MakanYuk pada ikon launcher, layar Login, dan ikon notifikasi.
- **Impor CSV Jadwal, perapian copywriting RC, dan unduh QR Harian** (`c1e0911`, `f23c90e`, `5123c2f`, `7a5aa3c`): Menambahkan alur unduh template & impor CSV jadwal, menghilangkan istilah teknis pada antarmuka RC, mempercepat logout secara instan beserta opsi keluar saat profil gagal dimuat, serta menambahkan unduh gambar QR harian (PNG).
- **Audit warna 60/30/10 dan pemolesan UI/UX lintas layar** (`79e473f`, `00a2ca3`, `72bf98a`): Menyelaraskan palet *Editorial Espresso & Pandan* ke proporsi 60/30/10, menata hierarki elevasi/bayangan permukaan, menyederhanakan dialog konfirmasi tanpa duplikasi judul, dan membersihkan elemen UI berlebih di seluruh layar.
- **Hierarki peran, urutan mata kuliah natural, pencarian cepat, dan filter log** (`00e5037`, `4b282b1`): Mengelompokkan *Pengambilan Hari Ini* (`Belum → Sudah`, `Instruktur → Asisten`), mengurutkan mata kuliah natural dengan `MKWU` di kelompok bawah, menambahkan tombol bersihkan input (`X`) pada kolom pencarian, serta memperjelas label chip filter kumulatif Log Broadcast.
- **Pengelompokan status akun, penyembunyian jadwal nonaktif, dan umpan balik mode pilih (Due Date — 1 Januari 2027)**: Memisahkan akun `Aktif` di atas dan `Nonaktif` di paling bawah pada Admin/Asisten/Instruktur, menyembunyikan akun `Nonaktif` dari daftar Jadwal Mengajar, menempatkan periode aktif di posisi teratas/terkiri chip, serta menampilkan snackbar alasan saat mengetuk item terkunci dalam mode pilih banyak.

## 9. Cara Menjalankan

Jalankan backend `0133_API_MakanYuk` dan database MySQL terlebih dahulu (pastikan `QR_HMAC_SECRET` dan `FIREBASE_SERVICE_ACCOUNT_PATH` terisi di `.env` backend; untuk pengujian cepat notifikasi berkala dapat mengatur `BROADCAST_INTERVAL_MS`). Tempatkan berkas `google-services.json` dari Firebase Console di `app/google-services.json` (**jangan di-commit ke repositori**). Buka proyek ini di Android Studio terbaru yang mendukung AGP 9.5.3, tunggu Gradle sync selesai, lalu atur konstanta `BASE_URL` di `app/src/main/java/com/example/makanyuk/apiservice/KonfigurasiApi.kt` ke alamat server backend (misalnya `http://10.0.2.2:<port>/api/v1/` untuk emulator; build debug sudah mengizinkan HTTP cleartext lewat `app/src/debug/AndroidManifest.xml`, dan kembalikan ke placeholder `<BASE-URL>` sebelum meng-commit ke repositori publik). Jalankan aplikasi pada emulator/perangkat API 24+ (gunakan image Google Play/Google APIs untuk FCM), lalu login menggunakan akun yang terdaftar di backend.
