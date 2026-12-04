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
| `jvmMain` (Desktop) | [`PemberitahuDesktop.kt`](shared/src/jvmMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuDesktop.kt), [`main.kt`](desktopApp/src/main/kotlin/com/example/myfirstkmpapp/main.kt) | `java.awt.SystemTray` dengan fallback log terstruktur `[PemberitahuDesktop]` jika tray tidak tersedia. | Selesai & teruji di Desktop JVM |
| `iosMain` | [`PemberitahuIos.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuIos.kt), [`MainViewController.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/MainViewController.kt) | `UNUserNotificationCenter` (`requestAuthorizationWithOptions` & `UNNotificationRequest`) + `openURL(UIApplicationOpenSettingsURLString)`. | Selesai |
| `commonTest` | [`PemberitahuPalsu.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/platform/PemberitahuPalsu.kt) | Implementasi tiruan yang mensimulasikan izin diterima/ditolak untuk unit & UI test. | Selesai |

---

### 2. Pembagian Kerja Checkpoint 8

| Nama | NIM | Tanggung Jawab |
|:---|:---:|:---|
| **Ray Regan Sitepu** | `123140047` | **Lead P8**: Kontrak [`Pemberitahu`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/platform/Pemberitahu.kt), komponen [`PengaturanPengingat`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/pengingat/PengaturanPengingat.kt), UX izin di [`LayarDetailSesi`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/detail/LayarDetailSesi.kt) & [`LayarProfil`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/profil/LayarProfil.kt), wiring [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt), dan [`PengaturanPengingatUiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PengaturanPengingatUiTest.kt). |
| **Marcel Kevin Togap Siagian** | `123140054` | Implementasi [`PemberitahuAndroid.kt`](shared/src/androidMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuAndroid.kt), izin `POST_NOTIFICATIONS` di [`AndroidManifest.xml`](androidApp/src/main/AndroidManifest.xml), serta launcher izin & `onResume()` di [`MainActivity.kt`](androidApp/src/main/kotlin/com/example/myfirstkmpapp/MainActivity.kt). |
| **Ripaldy Saputra Lumbantoruan** | `123140179` | Implementasi [`PemberitahuDesktop.kt`](shared/src/jvmMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuDesktop.kt) ([`main.kt`](desktopApp/src/main/kotlin/com/example/myfirstkmpapp/main.kt)) & [`PemberitahuIos.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/platform/PemberitahuIos.kt) ([`MainViewController.kt`](shared/src/iosMain/kotlin/com/example/myfirstkmpapp/MainViewController.kt)). |
| **Nadia Anatashiva** | `123140060` | Fake [`PemberitahuPalsu.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/platform/PemberitahuPalsu.kt), unit/UI test [`PengingatNotifikasiTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/PengingatNotifikasiTest.kt), pengujian langsung 2 jalur izin Android API 36 + verifikasi Desktop JVM, dan dokumentasi Checkpoint 8. |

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

### 5. Uji Langsung Pengingat pada Desktop JVM (`:desktopApp:run`)

Pengingat diuji melalui `:desktopApp:run`: mengetuk kartu sesi **Routing Statis** lalu menekan **Aktifkan Pengingat Sesi** menghasilkan status *Diizinkan*, konfirmasi *"Pengingat sesi berhasil diaktifkan."*, serta keluaran terstruktur `[PemberitahuDesktop] Pengingat Sesi Belajar: Jaringan Komputer: Routing Statis · Jaringan Komputer (2026-10-27T19:00)`.

<img src="./screenshoot/screenshot-checkpoint8-desktop.png" width="520" alt="Tampilan Detail Sesi Belajar pada Desktop JVM menunjukkan pengingat sesi berhasil diaktifkan lewat PemberitahuDesktop" />
