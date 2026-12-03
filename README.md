# PAM — Tema 15: Kelompok Belajar (Checkpoint 8)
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
- **Teknologi**: Kotlin Multiplatform (KMP) & Compose Multiplatform
- **Target Platform**: Android, Desktop (JVM), iOS
- **Branch Aktif**: `Tugas8` (Fitur Khusus Platform — Notifikasi)

---

## Ringkasan Checkpoint 8: Fitur Khusus Platform — Notifikasi

Checkpoint 8 mengabstraksikan fitur platform wajib **Tema 15 (Notifikasi)** di `commonMain` melalui kontrak [`Pemberitahu`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/platform/Pemberitahu.kt) tanpa membocorkan tipe `android.*` atau `platform.UserNotifications.*` ke lapisan UI. Permintaan izin hanya muncul saat pengguna menekan **Aktifkan Pengingat Sesi** / **Aktifkan Notifikasi**, bukan saat aplikasi pertama kali dibuka.

### 1. Pola Abstraksi & Adapter Platform

| Target Platform | Berkas / Komponen | Mekanisme & Penanganan Izin | Status |
|:---|:---|:---|:---|
| `commonMain` | [`Pemberitahu.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/platform/Pemberitahu.kt), [`PengaturanPengingat.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/pengingat/PengaturanPengingat.kt) | Kontrak `statusIzin` (`BELUM_DIMINTA`, `DIIZINKAN`, `DITOLAK`), dialog penjelasan sopan sebelum meminta izin, serta *graceful degradation* di [`LayarDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/detail/LayarDetailSesi.kt) & [`LayarProfil.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/profil/LayarProfil.kt). | Selesai |
| `androidMain` | [`PemberitahuAndroid.kt`](shared/src/androidMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuAndroid.kt), [`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt), [`AndroidManifest.xml`](androidApp/src/main/AndroidManifest.xml) | `NotificationChannel` (`pengingat_sesi`), `Notification.Builder`, izin runtime `POST_NOTIFICATIONS` pada Android 13+/API 33+ via `ActivityResultContracts.RequestPermission`, deteksi `ditolakPermanen()`, dan intent `bukaPengaturan()`. | Selesai & teruji di API 36 |
| `jvmMain` (Desktop) | `PemberitahuDesktop` (`main.kt`) | `java.awt.SystemTray` dengan fallback log terstruktur jika tray tidak tersedia. | Menunggu integrasi Ripaldy |
| `iosMain` | `PemberitahuIos` (`MainViewController.kt`) | `UNUserNotificationCenter` (`requestAuthorizationWithOptions` & `UNNotificationRequest`). | Menunggu integrasi Ripaldy |
| `commonTest` | [`PemberitahuPalsu.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/platform/PemberitahuPalsu.kt) | Implementasi tiruan yang mensimulasikan izin diterima/ditolak untuk unit & UI test. | Selesai |

---

### 2. Pembagian Kerja Checkpoint 8

| Nama | NIM | Tanggung Jawab |
|:---|:---:|:---|
| **Ray Regan Sitepu** | `123140047` | **Lead P8**: Kontrak [`Pemberitahu`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/platform/Pemberitahu.kt), komponen [`PengaturanPengingat`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/pengingat/PengaturanPengingat.kt), UX izin di [`LayarDetailSesi`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/detail/LayarDetailSesi.kt) & [`LayarProfil`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/profil/LayarProfil.kt), wiring [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt), dan [`PengaturanPengingatUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PengaturanPengingatUiTest.kt). |
| **Marcel Kevin Togap Siagian** | `123140054` | Implementasi [`PemberitahuAndroid.kt`](shared/src/androidMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuAndroid.kt), izin `POST_NOTIFICATIONS` di [`AndroidManifest.xml`](androidApp/src/main/AndroidManifest.xml), serta launcher izin & `onResume()` di [`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt). |
| **Ripaldy Saputra Lumbantoruan** | `123140179` | Implementasi `PemberitahuDesktop` (`main.kt`) & `PemberitahuIos` (`MainViewController.kt`). |
| **Nadia Anatashiva** | `123140060` | Fake [`PemberitahuPalsu.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/platform/PemberitahuPalsu.kt), unit/UI test [`PengingatNotifikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PengingatNotifikasiTest.kt), pengujian langsung 2 jalur izin pada Android API 33+ (`Pixel_API_36`), dan dokumentasi Checkpoint 8. |

---

### 3. Verifikasi Unit & UI Test

```bash
./gradlew :shared:jvmTest :androidApp:compileDebugKotlin :desktopApp:compileKotlin --console=plain
```

- [`PengingatNotifikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PengingatNotifikasiTest.kt) (4 test): fitur simpan (`FormSesiViewModel`) & detail (`DetailSesiViewModel`) tetap normal saat izin ditolak, simulasi perubahan izin `PemberitahuPalsu`, serta uji UI jalur diterima & ditolak permanen.
- [`PengaturanPengingatUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PengaturanPengingatUiTest.kt) (4 test): menunda dialog izin, menyetujui izin, menolak izin dengan pesan ramah, dan tombol **Buka Pengaturan** saat ditolak permanen.
- **Total hasil `:shared:jvmTest` (seluruh suite P2–P8 tersinkron)**: **64 test lulus, 0 gagal, 0 dilewati**.

---

### 4. Uji Langsung 2 Jalur Izin pada Android API 36 (`Pixel_API_36`)

Pengujian langsung dilakukan dengan memasang `:androidApp:installDebug` pada emulator **Pixel_API_36 (Android 16 / API 36)**:

1. **Jalur 1 — Izin Diterima (`Allow`)**: mengetuk **Aktifkan Pengingat Sesi** -> **Lanjutkan** -> **Allow** pada dialog sistem `POST_NOTIFICATIONS` -> status berubah menjadi *Diizinkan*, pesan *"Pengingat sesi berhasil diaktifkan."* tampil, dan notifikasi `Pengingat: Routing Statis` muncul di panel notifikasi Android.
2. **Jalur 2 — Izin Ditolak Permanen (`Don't allow` 2×)**: aplikasi tetap berjalan normal tanpa crash, status berubah menjadi *Ditolak*, pesan penjelasan tampil bersama tombol **Buka Pengaturan** yang membuka halaman Settings aplikasi (`com.android.settings`).

| Jalur 1: Izin Diizinkan (Layar Detail) | Jalur 1: Notifikasi Muncul di Android | Jalur 2: Izin Ditolak + Buka Pengaturan |
|:---:|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint8-izin-diterima.png" width="250" alt="Status izin Diizinkan dan konfirmasi pengingat berhasil diaktifkan di Pixel API 36" /> | <img src="./screenshoot/screenshot-checkpoint8-notifikasi.png" width="250" alt="Notifikasi Pengingat Routing Statis tampil di panel notifikasi Android API 36" /> | <img src="./screenshoot/screenshot-checkpoint8-izin-ditolak.png" width="250" alt="Status izin Ditolak dengan penjelasan dan tombol Buka Pengaturan di Pixel API 36" /> |



# PAM — Tema 15: Kelompok Belajar (Checkpoint 9)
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
- **Fitur AI Terintegrasi**: Asisten Persiapan Sesi Belajar (Gemini REST API)
- **Teknologi**: Kotlin Multiplatform (KMP), Compose Multiplatform, Ktor, Kotlinx Serialization
- **Target Platform**: Android, Desktop (JVM), iOS
- **Branch Aktif**: `Tugas9` (Integrasi AI dengan Gemini)

---

## Ringkasan Checkpoint 9: Integrasi AI (Gemini API)

Checkpoint 9 menambahkan fitur **Asisten Persiapan Sesi Belajar** yang mengubah catatan belajar bebas menjadi objek JSON terstruktur [`SaranSesi`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/SaranSesi.kt) (`mataKuliahKode`, `judulSaran`, `rekomendasiJadwal`, `agendaRingkas`, dan `alasan`). Seluruh hasil AI ditampilkan sebagai **saran yang dapat dikoreksi** lewat tombol **Pakai di Form** atau **Abaikan**, dan **tidak pernah disimpan otomatis** ke penyimpanan/database.

### 1. Keamanan Kunci API (`GEMINI_API_KEY`)

Kunci API tidak pernah ditulis di kode sumber maupun di-commit ke Git:
- **Android**: tambahkan baris berikut ke file lokal `local.properties` (sudah terdaftar pada `.gitignore`), lalu dibaca lewat `BuildConfig.GEMINI_API_KEY`:
  ```properties
  GEMINI_API_KEY=isi-kunci-dari-google-ai-studio
  ```
- **Desktop (JVM)**: pasang environment variable `GEMINI_API_KEY` sebelum menjalankan aplikasi:
  ```powershell
  $env:GEMINI_API_KEY = "isi-kunci-dari-google-ai-studio"
  .\gradlew.bat :desktopApp:run
  ```
- **Fallback Pengembangan / Tanpa Kunci**: bila `GEMINI_API_KEY` kosong, aplikasi otomatis memakai [`AsistenPalsu`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/AsistenPalsu.kt) sehingga alur UI tetap dapat diuji tanpa kuota.

---

### 2. Rancangan Prompt (`PromptAsisten.kt`)

Fungsi [`susunPrompt()`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/PromptAsisten.kt) disusun dalam 4 bagian terstruktur dengan input pengguna diletakkan paling akhir untuk mengurangi risiko *prompt injection*:

1. **Peran**: asisten persiapan sesi belajar kelompok mahasiswa Teknik Informatika ITERA.
2. **Konteks**: menyuntikkan daftar 6 mata kuliah resmi dari sumber tunggal `DAFTAR_MATA_KULIAH` (identik dengan pilihan form), batas `judulSaran` maksimal 60 karakter, format `rekomendasiJadwal` (`yyyy-MM-dd'T'HH:mm`), `agendaRingkas` 1–2 kalimat, serta instruksi larangan menyertakan NIM/nomor HP/data pribadi.
3. **Format**: instruksi tegas menjawab hanya berupa objek JSON sesuai skema tanpa teks pembuka atau blok markdown.
4. **Contoh (*few-shot*)**: dua pasangan catatan → JSON lengkap (PAM & Basis Data), diikuti `Catatan pelapor: <input pengguna>` di baris paling akhir.

---

### 3. Skema Keluaran JSON (`SkemaGemini.kt`)

Permintaan `POST` ke endpoint Gemini (`generateContent`, model `gemini-3.5-flash-lite`) menyertakan `generationConfig` dengan `responseMimeType = "application/json"` dan `responseSchema` dari [`SKEMA_SARAN_SESI`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/SkemaGemini.kt):

```json
{
  "type": "OBJECT",
  "properties": {
    "mataKuliahKode": {
      "type": "STRING",
      "enum": ["IF25-22017", "IF25-21011", "IF25-21012", "IF25-21013", "IF25-22014", "IF25-22015"]
    },
    "judulSaran": { "type": "STRING" },
    "rekomendasiJadwal": { "type": "STRING" },
    "agendaRingkas": { "type": "STRING" },
    "alasan": { "type": "STRING" }
  },
  "required": ["mataKuliahKode", "judulSaran", "rekomendasiJadwal", "agendaRingkas"]
}
```

Field `mataKuliahKode` dikunci dengan `enum = KODE_MATA_KULIAH` agar keluaran JSON selalu sinkron dengan dropdown mata kuliah pada `FormSesiScreen`.

---

### 4. Evaluasi 10 Kasus Uji (`evaluasi/kasus-gemini.json`)

Sebanyak **10 kasus uji** dengan *ground truth* manusia disiapkan pada [`evaluasi/kasus-gemini.json`](evaluasi/kasus-gemini.json) mencakup 6 mata kuliah normal, kesalahan ketik (*typo*), jadwal implisit, jadwal eksplisit, dan topik di luar daftar mata kuliah. Verifikasi dilakukan melalui [`PromptDanAsistenTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PromptDanAsistenTest.kt) (MockEngine) serta harness [`EvaluasiGeminiLiveTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/EvaluasiGeminiLiveTest.kt):

| No | Kategori | Ringkasan Catatan Uji | Acuan (`kodeAcuan` / Jadwal) | Hasil Verifikasi Kontrak & Evaluasi |
|:---:|:---|:---|:---|:---|
| 1 | Normal PAM | Belajar Navigation Compose dan NavHost untuk aplikasi Android. | `IF25-22017` | Valid (`IF25-22017`, judul & agenda sesuai) |
| 2 | Normal PBO | Diskusi inheritance, interface, dan polimorfisme Java. | `IF25-21011` | Valid (`IF25-21011`, judul & agenda sesuai) |
| 3 | Normal Basis Data | Latihan SQL JOIN dan normalisasi tabel ke 3NF. | `IF25-21012` | Valid (`IF25-21012`, judul & agenda sesuai) |
| 4 | Normal Jaringan | Latihan subnetting IPv4 dan routing jaringan komputer. | `IF25-22014` | Valid (`IF25-22014`, judul & agenda sesuai) |
| 5 | Normal Struktur Data | Membahas binary search tree, stack, dan queue. | `IF25-21013` | Valid (`IF25-21013`, judul & agenda sesuai) |
| 6 | Normal Sistem Operasi | Review penjadwalan proses CPU dan virtual memory sistem operasi. | `IF25-22015` | Valid (`IF25-22015`, judul & agenda sesuai) |
| 7 | Typo | Belajr ktlin corutine dan copmose buat aplikasi mobile. | `IF25-22017` | Diuji ketahanan terhadap salah ketik menuju `IF25-22017` |
| 8 | Jadwal implisit | Habis magrib kita latihan SQL JOIN dan query Basis Data. | `IF25-21012`, jam 18:00–21:00 | Diuji pemetaan "habis magrib" ke rentang 18:00–21:00 |
| 9 | Jadwal eksplisit | Diskusi TCP/IP Jaringan Komputer 10 Des 2026 pukul 20.00 WIB. | `IF25-22014`, `2026-12-10T20:00` | Diuji ketepatan mempertahankan jadwal eksplisit (`2026-12-10T20:00`); mode offline `AsistenPalsu` memakai jadwal tetap sehingga perlu model live |
| 10 | Di luar daftar | Belajar teknik memasak rendang dan mengolah bumbu dapur. | `null` (di luar daftar) | Menjadi kasus uji batas: `enum` skema memaksa salah satu dari 6 kode mata kuliah sehingga wajib ditinjau/diabaikan pengguna |

Perintah menjalankan evaluasi live 10 kasus ke Gemini API (menghasilkan laporan JSON di `shared/build/reports/evaluasi-gemini/hasil.json`):

```powershell
$env:GEMINI_API_KEY = "isi-kunci-dari-google-ai-studio"
.\gradlew.bat :shared:jvmTest --tests "*EvaluasiGeminiLiveTest*" -PrunGeminiEvaluation=true
```

---

### 5. Pembahasan Batasan AI & Mitigasi

1. **Topik di luar daftar mata kuliah (Kasus #10)**: karena `responseSchema` mengunci `mataKuliahKode` pada 6 nilai `enum`, input di luar kurikulum Informatika tetap akan dipetakan ke salah satu kode mata kuliah. Mitigasi: saran selalu berlabel **"Saran AI (dapat diedit sebelum disimpan)"** dan menyediakan tombol **Abaikan**.
2. **Privasi data pengguna**: teks catatan dikirim ke layanan Gemini eksternal saat mode live aktif. Mitigasi: `LayarAsisten` menampilkan catatan privasi yang mengingatkan pengguna untuk tidak menuliskan NIM, nomor HP, atau data pribadi, dan prompt tidak pernah menyertakan data profil pengguna.
3. **Ketergantungan jaringan, kuota, dan perubahan nama model**: kegagalan jaringan, kuota habis (HTTP 429), atau respons kosong/JSON rusak ditangani dengan pesan error ramah + tombol **Coba lagi**, ketikan pengguna tetap utuh, dan pengisian formulir manual tetap berjalan normal.
4. **Kontrol penuh pada pengguna**: tombol **Pakai di Form** hanya melakukan *prefill* ke `FormSesiViewModel.terapkanSaran()`, sehingga pengguna tetap wajib meninjau, mengedit bila perlu, dan menekan tombol simpan sendiri.

---

### 6. Verifikasi Unit Test

```powershell
.\gradlew.bat :shared:jvmTest :desktopApp:compileKotlin --no-daemon
```

- [`PromptDanAsistenTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PromptDanAsistenTest.kt): memverifikasi susunan prompt (seluruh mata kuliah ada, input diletakkan di akhir) serta parsing & penanganan error `AsistenGemini` memakai `MockEngine`.
- [`EvaluasiGeminiLiveTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/EvaluasiGeminiLiveTest.kt): memverifikasi keutuhan 10 kasus acuan `evaluasi/kasus-gemini.json` dan menyediakan runner evaluasi live opsional.

---

### 7. Tangkapan Layar Checkpoint 9

| Tab Asisten Sesi AI | Kartu Saran AI (Bisa Diedit / Diabaikan) | Prefill ke Form Tambah Sesi |
|:---:|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint9-asisten.png" width="260" alt="Layar Asisten AI dengan catatan privasi dan contoh cepat" /> | <img src="./screenshoot/screenshot-checkpoint9-kartu-saran.png" width="260" alt="Kartu Saran AI dengan badge Saran AI serta tombol Pakai di Form dan Abaikan" /> | <img src="./screenshoot/screenshot-checkpoint9-prefill-form.png" width="260" alt="Form Tambah Sesi terisi otomatis dari Saran AI untuk ditinjau sebelum disimpan" /> |

---

### 8. Pembagian Kerja Checkpoint 9

| Nama | NIM | Tanggung Jawab |
|:---|:---:|:---|
| **Marcel Kevin Togap Siagian** | `123140054` | **Lead P9**: Konfigurasi aman `GEMINI_API_KEY` (`local.properties` / `BuildConfig` & env Desktop), [`SaranSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/SaranSesi.kt), [`AsistenSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/AsistenSesi.kt), [`PromptAsisten.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/PromptAsisten.kt), [`SkemaGemini.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/SkemaGemini.kt), [`AsistenGemini.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/AsistenGemini.kt), dan [`AsistenPalsu.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ai/AsistenPalsu.kt). |
| **Nadia Anatashiva** | `123140060` | [`AsistenUiState.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/AsistenUiState.kt), [`AsistenViewModel.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/AsistenViewModel.kt), prefill `terapkanSaran()` pada [`FormSesiViewModel.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiViewModel.kt), dan integrasi [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt). |
| **Ripaldy Saputra Lumbantoruan** | `123140179` | UI [`KartuSaran.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/KartuSaran.kt) & [`LayarAsisten.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/asisten/LayarAsisten.kt), tangkapan layar Asisten AI, dan dokumentasi `README.md` Checkpoint 9. |
| **Ray Regan Sitepu** | `123140047` | Unit test [`PromptDanAsistenTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PromptDanAsistenTest.kt), 10 kasus uji [`evaluasi/kasus-gemini.json`](evaluasi/kasus-gemini.json), dan runner [`EvaluasiGeminiLiveTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/EvaluasiGeminiLiveTest.kt). |