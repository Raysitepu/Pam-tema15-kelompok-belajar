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
- [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt): dibungkus `KoinApplication` dengan injeksi `koinViewModel()` dan `koinInject()`.

---

### 2. Pembagian Kerja Checkpoint 10

| Nama | NIM | Tanggung Jawab | Status |
|:---|:---:|:---|:---|
| **Nadia Anatashiva** | `123140060` | **Lead DI P10**: Setup Koin & Kover (`minBound(60)`) di [`libs.versions.toml`](gradle/libs.versions.toml) & [`shared/build.gradle.kts`](shared/build.gradle.kts), [`ModulAplikasi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/di/ModulAplikasi.kt), refactor [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt), dan [`ModulAplikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/ModulAplikasiTest.kt). | Selesai |
| **Marcel Kevin Togap Siagian** | `123140054` | `FormSesiTestTag` di [`FormSesiScreen.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiScreen.kt), `DetailSesiTestTag` di [`LayarDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/detail/LayarDetailSesi.kt), perluasan [`FormSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiViewModelTest.kt) & [`DetailSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiViewModelTest.kt), [`FormSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiUiTest.kt), [`DetailSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiUiTest.kt), audit Kover `>= 60%`, dan dokumentasi `README.md` Checkpoint 10. | Selesai |
| **Ray Regan Sitepu** | `123140047` | [`AsistenTestTag.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/AsistenTestTag.kt) di [`KartuSaran.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/KartuSaran.kt) & [`LayarAsisten.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/LayarAsisten.kt), [`AsistenViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenViewModelTest.kt), dan [`AsistenUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenUiTest.kt). | Selesai |
| **Ripaldy Saputra Lumbantoruan** | `123140179` | `ModulPlatform` 3 target ([`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt), [`main.kt`](desktopApp/src/main/kotlin/com/example/myfirstkmpapp/main.kt), [`MainViewController.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/MainViewController.kt)), fake bersama `SumberUji` & `DrafUji`, `testTag` di [`LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt), `DaftarSesiViewModelTest`, dan `DaftarSesiUiTest`. | Menunggu integrasi Ripaldy |

---

### 3. Verifikasi Unit Test, UI Test, & Kover Coverage

```bash
./gradlew :shared:jvmTest :shared:koverVerify :shared:koverXmlReport :androidApp:compileDebugKotlin :desktopApp:compileKotlin --console=plain
```

- **Modul & DI**: [`ModulAplikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/ModulAplikasiTest.kt) (2 test) — verifikasi resolusi Koin fallback & mode nyata (`DriverFactory`, `SumberSesiOffline`, `PenyimpanDrafSql`, `AsistenGemini`, `PemberitahuPalsu`) + `@AfterTest { stopKoin() }`.
- **Unit Test ViewModel**: [`FormSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiViewModelTest.kt) (16 test), [`DetailSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiViewModelTest.kt) (5 test), [`AsistenViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenViewModelTest.kt) (4 test), ditambah suite test P2–P9 (`SesiApi`, `MockEngine`, SQLDelight in-memory, notifikasi, prompt AI).
- **UI Test Compose (`runComposeUiTest` + `testTag`)**:
  - [`FormSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiUiTest.kt) (2 test): validasi judul kosong, toggling moda daring/luring, submit valid, pesan error simpan gagal, dan hapus draf.
  - [`DetailSesiUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/DetailSesiUiTest.kt) (4 test): state `Memuat`, `TidakDitemukan`, status `Berlangsung`/`Selesai`, tombol tautan meeting, dan navigasi kembali.
  - [`AsistenUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/AsistenUiTest.kt) (3 test): input catatan, tampilnya badge *"Saran AI (dapat diedit sebelum disimpan)"*, **Abaikan**, dan **Pakai di Form**.
- **Hasil `:shared:jvmTest`**: **102 total test** (**101 lulus**, 1 dilewati pada [`EvaluasiGeminiLiveTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/EvaluasiGeminiLiveTest.kt) yang hanya aktif dengan `-PrunGeminiEvaluation=true`, **0 gagal**).
- **Hasil `:shared:koverVerify` (`minBound(60)`)**: **LULUS — 1380/2294 baris terliput (60.16%)**.
