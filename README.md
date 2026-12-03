# PAM — Tema 15: Kelompok Belajar (Checkpoint 3)
**IF25-22017 Pengembangan Aplikasi Mobile**  
Program Studi Teknik Informatika — Institut Teknologi Sumatera (ITERA)

---

## Anggota Kelompok

| No | NIM | Nama | Peran |
|:---:|:---:|:---|:---:|
| 1 | 123140054 | Marcel Kevin Togap Siagian | Ketua Kelompok |
| 2 | 123140060 | Nadia Anatashiva | Anggota |
| 3 | 123140047 | Ray Regan Sitepu | Anggota |
| 4 | 123140179 | Ripaldy Saputra Lumbantoruan | Anggota |

---

## Informasi Proyek
- **Nomor Tema**: 15
- **Topik Tema**: Kelompok Belajar
- **Fitur Platform Terintegrasi**: Notifikasi
- **Teknologi**: Kotlin Multiplatform (KMP) & Compose Multiplatform
- **Target Platform**: Android, Desktop (JVM), iOS
- **Branch Aktif**: `Tugas3` (Dasar Compose Multiplatform)

---

## Daftar Isi
- [Dokumentasi Checkpoint 3: Dasar Compose Multiplatform](#dokumentasi-checkpoint-3-dasar-compose-multiplatform)
- [Galeri Tangkapan Layar (Screenshots)](#galeri-tangkapan-layar-screenshots)
- [Cara Menjalankan Aplikasi](#cara-menjalankan-aplikasi)

---

## Dokumentasi Checkpoint 3: Dasar Compose Multiplatform

Pada tahap Checkpoint 3, kelompok mengembangkan antarmuka pengguna Layar Pertama (Layar Sesi Belajar) untuk Tema 15: Kelompok Belajar menggunakan Compose Multiplatform pada target Android dan Desktop (JVM).

1. **Komponen Kartu & Badge Status Visual:**
   - Membuat komponen modular [`KartuSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/KartuSesiBelajar.kt) menggunakan `Card`, `Row`, `Column`, serta `Modifier` untuk menyajikan mata kuliah, judul topik, jadwal waktu, dan lokasi secara terstruktur.
   - Mengembangkan composable `LabelStatusSesi` dengan badge warna adaptif untuk membedakan status `Dijadwalkan`, `Berlangsung`, dan `Selesai` secara konsisten lintas platform di `commonMain`.
2. **Layar Daftar, Koleksi Data & Aksi FAB:**
   - Menyiapkan 12 dataset contoh sesi belajar di [`DataContohSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/DataContohSesi.kt) beserta fungsi pembantu koleksi: `cariSesi`, `filterBerdasarkanStatus`, dan `urutkanBerdasarkanWaktu`.
   - Menyusun [`LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt) berbasis `Scaffold` yang dilengkapi bilah pencarian (*search bar*), deretan `FilterChip` status, tombol *toggle sort*, serta `LazyColumn` dengan parameter `key` untuk performa render daftar yang efisien.
   - Menambahkan tombol *Extended Floating Action Button* (`+ Buat Sesi`) pada `Scaffold` yang memunculkan pop-up formulir interaktif [`DialogTambahSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogTambahSesi.kt) untuk input sesi baru.
3. **Interaktivitas Detail Sesi, Pengujian Unit & Dokumentasi:**
   - Mengintegrasikan aksi klik kartu ke dialog pop-up [`DialogDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogDetailSesi.kt) untuk melihat rincian lengkap sesi dan membuka tautan pertemuan (*meeting link*) secara langsung via `LocalUriHandler`.
   - Menulis 8 kasus pengujian unit JVM pada [`DataContohSesiTest.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/DataContohSesiTest.kt) guna memastikan kebenaran fungsi pencarian, penyaringan status, pengurutan waktu, dan penambahan data.
   - Mengambil tangkapan layar langsung pada target Android dan Desktop (JVM Compose), lalu menatanya berdampingan pada dokumentasi.

### Rangkuman Komponen Checkpoint 3

| Komponen | Berkas Implementasi | Deskripsi / Peran |
|:---|:---|:---|
| Dataset & Koleksi | [`data/DataContohSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/DataContohSesi.kt) | 12 dataset contoh sesi belajar dan fungsi koleksi: `urutkanBerdasarkanWaktu`, `filterBerdasarkanStatus`, `cariSesi`. |
| Komponen Kartu & Status | [`ui/KartuSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/KartuSesiBelajar.kt) | Composable `KartuSesiBelajar` dengan tata letak modular dan badge status visual `LabelStatusSesi`. |
| Layar Utama Daftar | [`ui/LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt) | Layar berbasis `Scaffold`, `LazyColumn` dengan `key`, bilah pencarian, dan filter status. |
| Formulir Tambah (FAB) | [`ui/DialogTambahSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogTambahSesi.kt) | Extended Floating Action Button dan pop-up formulir interaktif tambah sesi belajar. |
| Rincian Detail Sesi | [`ui/DialogDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogDetailSesi.kt) | Dialog pop-up rincian kartu sesi belajar dan pembuka tautan pertemuan (*meeting link*). |
| Pengujian Unit | [`commonTest/.../DataContohSesiTest.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/DataContohSesiTest.kt) | 8 test case pengujian unit JVM untuk memverifikasi keandalan data dan fungsi logika. |

### Pembagian Tugas Checkpoint 3
Urutan pengerjaan: **Ray (Dataset & Layar Daftar) → Ripaldy (Komponen Kartu) → Nadia (Aksi FAB & Formulir Tambah) → Marcel (Interaktivitas Detail, Validasi & README)**.

| Urutan | Nama | NIM | Fokus | Kontribusi Checkpoint 3 |
|:---:|:---|:---:|:---|:---|
| 1 | Ray Regan Sitepu | 123140047 | Dataset & Layar Utama | Menyiapkan dataset 12 sesi belajar & fungsi koleksi (`DataContohSesi.kt`), struktur awal layar daftar (`LazyColumn`), search bar, filter status, unit test awal, serta screenshot Android. |
| 2 | Ripaldy Saputra Lumbantoruan | 123140179 | Komponen Kartu & Status | Memisahkan dan merancang komponen modular [`KartuSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/KartuSesiBelajar.kt), badge status visual `LabelStatusSesi`, format waktu lokal, dan styling elevasi kartu. |
| 3 | Nadia Anatashiva | 123140060 | Aksi FAB & Formulir Tambah | Menambahkan tombol *Extended Floating Action Button* (FAB) pada `Scaffold`, serta membuat dialog formulir interaktif [`DialogTambahSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogTambahSesi.kt) saat tombol tambah diklik. |
| 4 | Marcel Kevin Togap Siagian | 123140054 | Interaktivitas Kartu, Validasi & README | Mengintegrasikan aksi klik kartu ke dialog detail [`DialogDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogDetailSesi.kt), memvalidasi kompilasi lintas platform, dan menyusun dokumentasi Checkpoint 3 di [README.md](README.md). |

---

## Galeri Tangkapan Layar (Screenshots)

### Layar Sesi Belajar & Fitur Interaktif (Checkpoint 3)

| Layar Utama (Android) | Layar Utama (Desktop JVM) |
|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint3-android.png" width="260" alt="Layar Utama Android" /> | <img src="./screenshoot/screenshot-checkpoint3-desktop.png" width="360" alt="Layar Utama Desktop" /> |
| *Daftar sesi belajar dengan pencarian, filter status, sort waktu, badge status, dan FAB (+ Buat Sesi)* | *Tampilan responsif pada Desktop JVM menggunakan kode UI Compose Multiplatform yang sama* |
| **Formulir Tambah Sesi (Dialog)** | **Rincian Detail Sesi (Dialog)** |
| <img src="./screenshoot/screenshot-checkpoint3-tambah.png" width="260" alt="Dialog Tambah Sesi" /> | <img src="./screenshoot/screenshot-checkpoint3-detail.png" width="260" alt="Dialog Detail Sesi" /> |
| *Dialog formulir interaktif `DialogTambahSesi` saat menekan tombol `+ Buat Sesi` (FAB)* | *Dialog detail `DialogDetailSesi` yang muncul saat kartu sesi diklik pada daftar* |

---

## Cara Menjalankan Aplikasi

Pastikan lingkungan pengembangan Anda memenuhi spesifikasi berikut:
- **JDK 17 atau JDK 21** terpasang dan tervalidasi pada variabel lingkungan `JAVA_HOME`.
- **Android Studio** (disarankan Ladybug / Jellyfish) dengan plugin **Kotlin Multiplatform Mobile**.
- **Android SDK** terpasang dengan `compileSdk = 36` dan `minSdk = 24`.

### 1. Menjalankan di Desktop (JVM)
Metode tercepat dan paling ringan untuk pengujian kode antarmuka tanpa perlu menyalakan emulator:
```bash
./gradlew :desktopApp:run
```

### 2. Menjalankan di Android
* **Melalui Android Studio:**
  1. Buka proyek di Android Studio dan tunggu proses sinkronisasi Gradle selesai.
  2. Pada bilah konfigurasi *run*, pilih target **`androidApp`**.
  3. Pilih emulator Android atau hubungkan perangkat fisik Android melalui kabel USB dengan mode *USB Debugging* aktif.
  4. Klik tombol **Run**.
* **Melalui Terminal (CLI):**
  ```bash
  # Pasang aplikasi ke perangkat / emulator yang aktif
  ./gradlew :androidApp:installDebug

  # Buka aplikasi secara langsung lewat ADB
  adb shell am start -n com.example.myfirstkmpapp/com.example.myfirstkmpapp.MainActivity
  ```

### 3. Menjalankan Pengujian Unit (Unit Tests)
Proyek dilengkapi dengan 8 kasus pengujian unit JVM di modul shared untuk memastikan keandalan logika koleksi data:
```bash
# Menjalankan unit test khusus modul shared
./gradlew :shared:jvmTest

# Menjalankan verifikasi lengkap (unit test, linting, dan build check seluruh modul)
./gradlew check
```
