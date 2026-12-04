# PAM — Tema 15: Kelompok Belajar (Checkpoint 10)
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
- **Teknologi**: Kotlin Multiplatform (KMP), Compose Multiplatform, Ktor, SQLDelight, Gemini AI, **Koin DI (`4.1.1`)**, **Kover (`0.9.11`)**
- **Target Platform**: Android, Desktop (JVM), iOS
- **Branch Aktif**: `Tugas10` (Testing, Dependency Injection Koin, & Kover Coverage)

---

## Ringkasan Checkpoint 10: Koin DI, Unit & UI Testing, serta Kover Coverage

### 1. Arsitektur Dependency Injection (Koin)
Seluruh konstruksi dependensi data, jaringan, penyimpanan SQLDelight, AI, notifikasi, dan ViewModel dipusatkan ke modul Koin tanpa konstruksi manual di [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt):
- [`ModulAplikasi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/di/ModulAplikasi.kt): mendefinisikan `dataModule` (`HttpClient`, `SesiApi`, `SumberDayaLokal`, `SumberDaftarSesi`, `Sumber<SesiBelajar>`, `AsistenSesi`, `Pemberitahu`), `uiModule` (`DaftarSesiViewModel`, `FormSesiViewModel`, `DetailSesiViewModel`, `AsistenViewModel`), serta `daftarModulAplikasi(...)` (mendukung `modulTambahan` untuk `ModulPlatform`).
- `ModulPlatform` 3 target ([`ModulPlatform.android.kt`](shared/src/androidMain/kotlin/com/example/myfirstkmpapp/di/ModulPlatform.android.kt), [`ModulPlatform.jvm.kt`](shared/src/jvmMain/kotlin/com/example/myfirstkmpapp/di/ModulPlatform.jvm.kt), [`ModulPlatform.ios.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/di/ModulPlatform.ios.kt)): menyuntikkan `DriverFactory`, `Pemberitahu`, dan `KonfigurasiKunciGemini` dari entry point [`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt), [`main.kt`](desktopApp/src/main/kotlin/com/example/myfirstkmpapp/main.kt), dan [`MainViewController.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/MainViewController.kt).
- [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt): dibungkus `KoinApplication` dengan injeksi `koinViewModel()` dan `koinInject()`.

---

### 2. Pembagian Kerja Checkpoint 10

| Nama | NIM | Tanggung Jawab | Status |
|:---|:---:|:---|:---|
| **Nadia Anatashiva** | `123140060` | **Lead DI P10**: Setup Koin & Kover (`minBound(60)`) di [`libs.versions.toml`](gradle/libs.versions.toml) & [`shared/build.gradle.kts`](shared/build.gradle.kts), [`ModulAplikasi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/di/ModulAplikasi.kt), refactor [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt), dan [`ModulAplikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/ModulAplikasiTest.kt). | Selesai |
| **Marcel Kevin Togap Siagian** | `123140054` | `FormSesiTestTag` di [`FormSesiScreen.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiScreen.kt), `DetailSesiTestTag` di [`LayarDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/detail/LayarDetailSesi.kt), perluasan [`FormSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiViewModelTest.kt) & [`DetailSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiViewModelTest.kt), [`FormSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiUiTest.kt), [`DetailSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiUiTest.kt), audit Kover `>= 60%`, dan dokumentasi `README.md` Checkpoint 10. | Selesai |
| **Ray Regan Sitepu** | `123140047` | [`AsistenTestTag.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/AsistenTestTag.kt) di [`KartuSaran.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/KartuSaran.kt) & [`LayarAsisten.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/LayarAsisten.kt), [`AsistenViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenViewModelTest.kt), dan [`AsistenUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenUiTest.kt). | Selesai |
| **Ripaldy Saputra Lumbantoruan** | `123140179` | `ModulPlatform` 3 target ([`ModulPlatform.android.kt`](shared/src/androidMain/kotlin/com/example/myfirstkmpapp/di/ModulPlatform.android.kt) & [`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt), [`ModulPlatform.jvm.kt`](shared/src/jvmMain/kotlin/com/example/myfirstkmpapp/di/ModulPlatform.jvm.kt) & [`main.kt`](desktopApp/src/main/kotlin/com/example/myfirstkmpapp/main.kt), [`ModulPlatform.ios.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/di/ModulPlatform.ios.kt) & [`MainViewController.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/MainViewController.kt)), fake bersama [`SumberUji.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/fakes/SumberUji.kt) & [`DrafUji.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/fakes/DrafUji.kt), [`DaftarSesiTestTag.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DaftarSesiTestTag.kt) di [`LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt), [`DaftarSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DaftarSesiViewModelTest.kt), dan [`DaftarSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DaftarSesiUiTest.kt). | Selesai |

---

### 3. Verifikasi Unit Test, UI Test, & Kover Coverage

```bash
./gradlew :shared:jvmTest :shared:koverVerify :shared:koverXmlReport :shared:koverHtmlReport :androidApp:compileDebugKotlin :desktopApp:compileKotlin --console=plain
```

- **Modul, DI, & Fakes**: [`ModulAplikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/ModulAplikasiTest.kt) (2 test) — verifikasi resolusi Koin fallback & mode nyata (`DriverFactory`, `SumberSesiOffline`, `PenyimpanDrafSql`, `AsistenGemini`, `PemberitahuPalsu`) + `@AfterTest { stopKoin() }`, didukung fake bersama [`SumberUji.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/fakes/SumberUji.kt) & [`DrafUji.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/fakes/DrafUji.kt).
- **Unit Test ViewModel**: [`DaftarSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DaftarSesiViewModelTest.kt) (5 test), [`FormSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiViewModelTest.kt) (16 test), [`DetailSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiViewModelTest.kt) (5 test), [`AsistenViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenViewModelTest.kt) (4 test), ditambah suite test P2–P9 (`SesiApi`, `MockEngine`, SQLDelight in-memory, notifikasi, prompt AI).
- **UI Test Compose (`runComposeUiTest` + `testTag`)**:
  - [`DaftarSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DaftarSesiUiTest.kt) (3 test): daftar sesi, pencarian, callback tambah/pilih sesi, banner offline saat server gagal dengan cache, dan pemulihan daftar dari kartu gagal (**Coba Lagi**).
  - [`FormSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiUiTest.kt) (2 test): validasi judul kosong, toggling moda daring/luring, submit valid, pesan error simpan gagal, dan hapus draf.
  - [`DetailSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiUiTest.kt) (4 test): state `Memuat`, `TidakDitemukan`, status `Berlangsung`/`Selesai`, tombol tautan meeting, dan navigasi kembali.
  - [`AsistenUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenUiTest.kt) (3 test): input catatan, tampilnya badge *"Saran AI (dapat diedit sebelum disimpan)"*, **Abaikan**, dan **Pakai di Form**.
- **Hasil `:shared:jvmTest`**: **110 total test** (**109 lulus**, 1 dilewati pada [`EvaluasiGeminiLiveTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/EvaluasiGeminiLiveTest.kt) yang hanya aktif dengan `-PrunGeminiEvaluation=true`, **0 gagal**).
- **Hasil `:shared:koverVerify` (`minBound(60)`)**: **LULUS — 1647/2324 baris terliput (70.87%)**.

### 4. Tangkapan Layar Verifikasi Platform

| Platform | Tangkapan Layar | Keterangan |
|:---|:---:|:---|
| **Android Emulator** (`Pixel_API_36`) | <img src="./screenshoot/screenshot-checkpoint10-android.png" width="180" alt="Aplikasi berjalan dengan Koin DI di Android Emulator" /> | Beranda Koin DI (`modulPlatformAndroid`) + cache SQLDelight |
| **Desktop JVM** (`:desktopApp:run`) | <img src="./screenshoot/screenshot-checkpoint10-desktop.png" width="220" alt="Aplikasi berjalan dengan Koin DI di Desktop JVM" /> | Beranda Koin DI (`modulPlatformDesktop`) + cache SQLDelight |
