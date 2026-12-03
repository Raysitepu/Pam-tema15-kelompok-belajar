# PAM — Tema 15: Kelompok Belajar (Checkpoint 7)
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
- **Nomor Tema**: 15 — **Kelompok Belajar**
- **Fitur Platform Terintegrasi**: Notifikasi
- **Teknologi**: Kotlin Multiplatform (KMP), Compose Multiplatform, SQLDelight, Ktor Client
- **Target Platform**: Android, Desktop (JVM), iOS
- **Branch Aktif**: `Tugas7` (Penyimpanan Lokal & Offline-First)

---

## Ringkasan Checkpoint 7: Penyimpanan Lokal & Offline-First (SQLDelight)

Checkpoint 7 menerapkan arsitektur **Single Source of Truth (SSOT)** berbasis **SQLDelight** agar daftar sesi belajar dan draf pengisian form tetap bertahan setelah aplikasi ditutup maupun saat perangkat berada dalam mode offline / mode pesawat.

### 1. Arsitektur Single Source of Truth (SSOT)

- **Skema SQLDelight**:
  - [`SesiBelajar.sq`](shared/src/commonMain/sqldelight/com/example/myfirstkmpapp/data/local/db/SesiBelajar.sq): tabel `sesi_belajar` dengan query `semua`, `cariById`, `simpan`, dan `hapusSemua`.
  - [`DrafSesi.sq`](shared/src/commonMain/sqldelight/com/example/myfirstkmpapp/data/local/db/DrafSesi.sq): tabel `draf_sesi` berbaris tunggal (`id = 1`) dengan query `ambil`, `simpan`, dan `hapus`.
- **Driver Lintas Platform (`expect` / `actual`)**:
  - [`DriverFactory.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/local/DriverFactory.kt) diimplementasikan pada Android ([`DriverFactory.android.kt`](shared/src/androidMain/kotlin/com/example/myfirstkmpapp/data/local/DriverFactory.android.kt) — `AndroidSqliteDriver`), iOS ([`DriverFactory.ios.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/data/local/DriverFactory.ios.kt) — `NativeSqliteDriver`), dan Desktop JVM ([`DriverFactory.jvm.kt`](shared/src/jvmMain/kotlin/com/example/myfirstkmpapp/data/local/DriverFactory.jvm.kt) — `JdbcSqliteDriver` berkas `kelompok_belajar.db`).
- **Sinkronisasi Atomik & Reaktif**:
  - [`SumberSesiOffline`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/local/SumberSesiOffline.kt): `pantauSemua()` mengalirkan perubahan tabel langsung lewat `.asFlow().mapToList()`, sedangkan `segarkan()` mengambil data dari REST API **lebih dulu** lalu menulis secara atomik via `queries.transaction { hapusSemua(); ... }`. Jika jaringan gagal, cache lokal lama tetap utuh.
  - [`DaftarSesiViewModel`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DaftarSesiViewModel.kt) & [`LayarSesiBelajar`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt): tetap menampilkan cache lokal disertai banner peringatan offline dan tombol **Coba lagi** saat server gagal dihubungi.
- **Auto-Save Draf Form (`debounce(500)`)**:
  - [`PenyimpanDrafSql`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/local/PenyimpanDraf.kt) membungkus `DrafSesiQueries` agar UI/ViewModel tidak bergantung langsung pada objek SQLDelight.
  - [`FormSesiViewModel`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiViewModel.kt) & [`FormSesiScreen`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiScreen.kt) memuat draf tersimpan saat form dibuka, menyimpan perubahan otomatis setelah jeda `debounce(500)`, mempertahankan draf ketika pengiriman gagal, dan menghapus draf setelah simpan berhasil atau saat tombol **Hapus draf** ditekan.
- **Integrasi Entry Point**:
  - [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt), [`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt), dan [`main.kt`](desktopApp/src/main/kotlin/com/example/myfirstkmpapp/main.kt) menghubungkan `DriverFactory`, `SumberSesiOffline`, dan `PenyimpanDrafSql`.

---

### 2. Pembagian Kerja Checkpoint 7

| Nama | NIM | Tanggung Jawab |
|:---|:---:|:---|
| **Ray Regan Sitepu** | `123140047` | Konfigurasi Gradle SQLDelight, skema [`SesiBelajar.sq`](shared/src/commonMain/sqldelight/com/example/myfirstkmpapp/data/local/db/SesiBelajar.sq) & [`DrafSesi.sq`](shared/src/commonMain/sqldelight/com/example/myfirstkmpapp/data/local/db/DrafSesi.sq), `expect`/`actual` [`DriverFactory`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/local/DriverFactory.kt) 3 platform, dan [`DriverFactoryTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DriverFactoryTest.kt). |
| **Ripaldy Saputra Lumbantoruan** | `123140179` | Implementasi [`SumberSesiOffline`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/local/SumberSesiOffline.kt) (transaksi atomik), pembaruan [`DaftarSesiViewModel`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DaftarSesiViewModel.kt) & [`LayarSesiBelajar`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt) untuk banner offline, serta wiring [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt) + entry point. |
| **Nadia Anatashiva** | `123140060` | Implementasi [`PenyimpanDraf.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/local/PenyimpanDraf.kt), pemuatan & auto-save `debounce(500)` di [`FormSesiViewModel`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiViewModel.kt), indikator/tombol hapus draf di [`FormSesiScreen`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiScreen.kt), serta [`PenyimpanDrafTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PenyimpanDrafTest.kt). |
| **Marcel Kevin Togap Siagian** | `123140054` | Unit test SQLite *in-memory* [`SumberSesiOfflineTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SumberSesiOfflineTest.kt), pengujian skenario restart aplikasi mode offline, dan penyusunan dokumentasi Checkpoint 7. |

---

### 3. Cara Menjalankan & Menguji

```bash
# Jalankan unit test JVM dan verifikasi kompilasi Android + Desktop
./gradlew :shared:jvmTest :androidApp:compileDebugKotlin :desktopApp:compileKotlin --console=plain

# Jalankan aplikasi Desktop (SQLite file: kelompok_belajar.db)
./gradlew :desktopApp:run
```

---

### 4. Verifikasi Unit Test SQLite In-Memory

Seluruh test di `:shared:jvmTest` menggunakan `DriverFactory(JdbcSqliteDriver.IN_MEMORY)` dan `StandardTestDispatcher`:

- [`DriverFactoryTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DriverFactoryTest.kt) (2 test): upsert/cari/hapus tabel `sesi_belajar` & `draf_sesi`, serta persistensi berkas SQLite antar buka-ulang driver.
- [`PenyimpanDrafTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PenyimpanDrafTest.kt) (3 test): `PenyimpanDrafSql` in-memory, auto-save `debounce(500)`, mempertahankan draf saat gagal simpan, dan menghapus draf saat sukses atau klik **Hapus draf**.
- [`SumberSesiOfflineTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SumberSesiOfflineTest.kt) (2 test): `segarkan()` atomik, cache lama utuh saat API error, `kirim()`, serta `DaftarSesiViewModel` menampilkan banner offline bersama cache lokal.
- **Total hasil `:shared:jvmTest`**: **36 test lulus, 0 gagal, 0 dilewati** (termasuk test model, form, dan API sebelumnya).

---

### 5. Bukti Uji Restart Aplikasi dalam Mode Offline (Desktop JVM)

Pengujian dijalankan dalam dua proses Desktop terpisah terhadap berkas SQLite yang sama: proses pertama menyinkronkan 3 data sesi ke SQLite dan menyimpan draf form; proses kedua dimulai ulang saat server mati (`ConnectException: Connection refused`):

| Daftar Sesi + Banner Offline | Form Memulihkan Draf Tersimpan |
|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint7-offline.png" width="380" alt="Daftar sesi tetap muncul dari SQLite bersama banner Mode offline dan tombol Coba lagi" /> | <img src="./screenshoot/screenshot-checkpoint7-draf.png" width="380" alt="Form menampilkan teks Draf tersimpan otomatis dan isi draf yang dipulihkan setelah restart" /> |
| 3 sesi dari cache SQLite tetap tampil disertai banner `"Mode offline: tidak dapat terhubung ke server. Data tersimpan lokal tetap ditampilkan."` dan tombol **Coba lagi**. | Saat membuka form setelah restart offline, input **Diskusi Offline Mode Pesawat** otomatis terpulihkan beserta indikator **Draf tersimpan otomatis** dan tombol **Hapus draf**. |
