# PAM — Tema 15: Kelompok Belajar (Checkpoint 6)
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

---

## Branching
Branch `Tugas6` digunakan untuk pengerjaan **Checkpoint 6** (*Networking & REST API dengan Ktor*) sebelum di-merge via Pull Request.

---

## Dokumentasi Checkpoint 6: Networking & REST API dengan Ktor

Checkpoint 6 menghubungkan **Tema 15: Kelompok Belajar** ke lapisan jaringan REST API menggunakan **Ktor Client** multiplatform (`okhttp` Android, `darwin` iOS, `cio` Desktop/JVM), pemetaan DTO -> domain model, serta kontrak repository `Sumber<T>`.

### Konfigurasi Base URL & Endpoint REST API

- **Base URL default**: `BASE_URL_DEFAULT = "http://127.0.0.1:18080"` pada [`SesiApi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/remote/SesiApi.kt) (dapat disuntikkan lewat parameter `baseUrl` untuk server lokal/staging/MockEngine).
- **Endpoint utama**:
  - `GET /sesi` — mengambil seluruh daftar sesi belajar (`SesiApi.semua()`).
  - `GET /sesi/{id}` — mengambil detail satu sesi berdasarkan `id` (`SesiApi.ambil(id)`).
  - `POST /sesi` — mengirim sesi belajar baru berformat JSON (`SesiApi.kirim(baru)`).
- **Izin Android**: `<uses-permission android:name="android.permission.INTERNET" />` pada `androidApp/src/main/AndroidManifest.xml`.

### Ringkasan Lapisan Jaringan & Repository

| Bagian | Berkas | Tanggung Jawab |
|:---|:---|:---|
| Ktor Client & pesan error | [`data/remote/BuatClient.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/remote/BuatClient.kt) | `buatClient()` (`expectSuccess = true`, `ContentNegotiation` JSON `ignoreUnknownKeys = true`, `HttpTimeout` 15 detik, `Logging` level `INFO`) serta `pesanUntuk(e)` untuk menerjemahkan timeout / HTTP 4xx / 5xx / offline menjadi pesan ramah pengguna. |
| DTO & Mapper | [`data/remote/SesiBelajarDto.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/remote/SesiBelajarDto.kt) | `SesiBelajarDto`, `SesiBelajarBaruDto`, `keSesiBelajar()`, dan `keDtoBaru()` yang menjaga skema JSON server tidak bocor ke UI/domain. |
| API Client | [`data/remote/SesiApi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/remote/SesiApi.kt) | Pembungkus endpoint `GET /sesi`, `GET /sesi/{id}`, dan `POST /sesi`. |
| Kontrak & Dummy | [`data/Sumber.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/Sumber.kt), [`data/SumberSesiBelajarDummy.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/SumberSesiBelajarDummy.kt) | Memperluas `Sumber<T>` (`semua()`, `ambil(id)`, `pantau(id)`, `kirim(baru)`) dan menyesuaikan implementasi dummy agar kompatibel untuk fallback & runner. |
| Repository Jaringan | [`data/remote/SumberSesiJaringan.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/remote/SumberSesiJaringan.kt) | Mengimplementasikan `Sumber<SesiBelajar>` lewat `SesiApi` dan memetakan DTO <-> domain model. |
| State & VM Daftar | [`ui/DaftarSesiUiState.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DaftarSesiUiState.kt), [`ui/DaftarSesiViewModel.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DaftarSesiViewModel.kt), [`ui/LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt) | State eksklusif `Memuat`, `Berhasil`, `Gagal(pesan)` dengan `muatUlang()`, tombol **Coba lagi** / segarkan, serta rethrow `CancellationException`. |
| Kirim Form & Wiring | [`ui/FormSesiViewModel.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiViewModel.kt), [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt) | Pengiriman sesi baru melalui `Sumber.kirim()` dengan guard `sedangMengirim` anti *double-submit* serta wiring `SumberSesiJaringan` di `App.kt`. |

### Verifikasi Unit Test P6 (`MockEngine`)

Pengujian lapisan jaringan, repository, dan integrasi ViewModel dijalankan melalui `./gradlew :shared:jvmTest :androidApp:compileDebugKotlin :desktopApp:compileKotlin --console=plain`:

- [`SesiApiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SesiApiTest.kt) (3 test) & [`SesiApiMockTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SesiApiMockTest.kt) (4 test): pemetaan status, `GET`/`POST` via `MockEngine` (200/500/JSON rusak), serta `expectSuccess` + `pesanUntuk()`.
- [`SesiBelajarDtoTest.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/SesiBelajarDtoTest.kt) (4 test): konversi DTO <-> domain model.
- [`SumberSesiJaringanTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SumberSesiJaringanTest.kt) (3 test): `SumberSesiJaringan.semua()`/`ambil()`/`pantau()`/`kirim()` via `MockEngine`, propagasi error HTTP 500, serta `SumberSesiBelajarDummy.semua()`/`kirim()`/`ambil()`.
- [`FormSesiKirimTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiKirimTest.kt) (3 test): pengiriman sesi lewat `Sumber` & penanganan error kirim.
- Total hasil `:shared:jvmTest`: **49 test lulus, 0 gagal, 0 dilewati** (termasuk suite P5 tersinkron).

### Tangkapan Layar Checkpoint 6 (Desktop JVM — Tiga Keadaan Jaringan)

Bukti tampilan aplikasi `App(baseUrl)` terhubung ke server HTTP lokal via `SumberSesiJaringan` + `SesiApi` (`GET /sesi`):

| State Memuat | State Berhasil | State Gagal (HTTP 500) |
|:---:|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint6-memuat.png" width="260" alt="State Memuat menampilkan CircularProgressIndicator dan teks Memuat daftar sesi belajar" /> | <img src="./screenshoot/screenshot-checkpoint6-berhasil.png" width="260" alt="State Berhasil menampilkan daftar sesi hasil pemetaan DTO dari REST API" /> | <img src="./screenshoot/screenshot-checkpoint6-gagal.png" width="260" alt="State Gagal menampilkan pesan ramah pengguna tanpa stacktrace dan tombol Coba lagi" /> |
| `DaftarSesiUiState.Memuat` menampilkan indikator loading dan menonaktifkan tombol **Segarkan**. | `DaftarSesiUiState.Berhasil` menampilkan daftar sesi hasil konversi `SesiBelajarDto.keSesiBelajar()`. | `DaftarSesiUiState.Gagal` menampilkan pesan error ramah pengguna dan tombol **Coba lagi**. |
