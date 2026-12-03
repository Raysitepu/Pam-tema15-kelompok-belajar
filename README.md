# PAM — Tema 15: Kelompok Belajar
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
Branch `main` digunakan sebagai *base template* proyek. Setiap penambahan fitur dan tugas mingguan dikerjakan pada branch terpisah:
- `main`: Base template awal proyek KMP.
- `Tugas<minggu>`: Branch pengerjaan checkpoint/fitur berkala sebelum di-merge via Pull Request (contoh: `Tugas1`).

---

## Dokumentasi Checkpoint 1

Pada tahap **Checkpoint 1**, kelompok telah berhasil menyelesaikan target utama pertemuan pertama:

1. **Setup Lingkungan & KMP**:
    - Berhasil menginisialisasi proyek berbasis **Compose Multiplatform** yang dapat berjalan pada target **Desktop (JVM)** dan **Android**.
    - Menerapkan mekanisme **`expect` / `actual`** pada `Platform.kt` untuk menampilkan nama dan versi runtime platform aktif secara dinamis (`getPlatform().name`) pada header aplikasi.

2. **Tampilan Identitas & Tema**:
    - Menampilkan identitas **Tema 15: Kelompok Belajar** beserta deskripsinya pada header utama.
    - Menampilkan kartu profil seluruh anggota kelompok (`AnggotaCard`) yang memuat Nama, NIM, inisial avatar dinamis, dan penanda peran (Ketua/Anggota).

3. **Fitur Bonus Interaktivitas State & Animasi**:
    - Menerapkan **State Management** menggunakan `remember { mutableStateOf(false) }` untuk mengontrol tombol interaktif buka/tutup (*toggle*) informasi jadwal sesi belajar kelompok.
    - Mengintegrasikan komponen **`AnimatedVisibility`** agar kemunculan jadwal belajar memiliki efek transisi animasi yang halus dan responsif.

---

## Dokumentasi Checkpoint 2: Model Data, Coroutines, dan Flow

Checkpoint 2 menerapkan model data dan sumber data dummy untuk **Tema 15: Kelompok Belajar**. Pengambilan satu sesi dilakukan melalui fungsi `suspend`, sedangkan perubahan status sesi dikirim melalui `Flow`. Bukti berjalan diperoleh dengan mengeksekusi runner konsol.

### Rangkuman Pengerjaan

Seluruh kode Checkpoint 2 berada di `shared/src/commonMain/kotlin/com/example/myfirstkmpapp/` agar logika dapat digunakan bersama oleh target KMP.

| Bagian | Implementasi | Hasil pengerjaan |
|:---|:---|:---|
| Entitas utama | [`model/SesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/model/SesiBelajar.kt) | `data class SesiBelajar` menyimpan ID, judul, mata kuliah, waktu mulai, tautan pertemuan, dan status sesi. |
| Entitas pendukung | [`model/MataKuliah.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/model/MataKuliah.kt) | `data class MataKuliah` menyimpan kode, nama, dan jumlah SKS. |
| Status sesi | [`model/StatusSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/model/StatusSesiBelajar.kt) | `sealed class StatusSesiBelajar` membatasi status menjadi `Dijadwalkan`, `Berlangsung(ruang)`, dan `Selesai(catatan)`. |
| Kontrak sumber data | [`data/Sumber.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/Sumber.kt) | Interface generik `Sumber<T>` menyediakan `suspend fun ambil(id: Int): T` dan `fun pantau(id: Int): Flow<T>`. |
| Sumber data dummy | [`data/SumberSesiBelajarDummy.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/SumberSesiBelajarDummy.kt) | Mengimplementasikan `Sumber<SesiBelajar>`, menyediakan tiga sesi contoh, serta menyimulasikan pengambilan data dan perubahan status menggunakan `delay` dan `emit`. |
| Runner konsol | [`runner/Main.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/runner/Main.kt) | Menggunakan `runBlocking` untuk menjalankan `ambil(1)` dan mengoleksi `pantau(1)` dengan `collect`, lalu mencetak hasilnya ke konsol. |

Properti `tautanMeeting: String?` menandai bahwa tautan pertemuan boleh kosong (`null`). Model juga menyediakan extension function `SesiBelajar.ringkas()` dan `StatusSesiBelajar.label()` untuk menghasilkan ringkasan dan label status.

Pada sumber data dummy, `ambil(id)` menunggu 1.000 ms menggunakan `delay` sebelum mengembalikan sesi. Jika ID tidak ditemukan, sumber mengembalikan sesi belajar mandiri dengan ID tersebut. `pantau(id)` mengambil data dasar, memancarkan status `Dijadwalkan`, menunggu 1.500 ms, memancarkan `Berlangsung`, lalu menunggu 2.000 ms sebelum memancarkan `Selesai`. Setiap perubahan menggunakan `copy()` untuk membuat nilai sesi baru.

Flow yang dibangun dengan `flow { ... }` bersifat *cold*: pengambilan data dan pemancaran status baru dimulai saat `collect` dipanggil. Pada runner, `Sesudah collect flow` tercetak setelah ketiga status selesai diterima. Pengujian Checkpoint 2 ini memverifikasi logika model dan sumber data melalui konsol.

### Pembagian Tugas Anggota Kelompok

Urutan pengerjaan: **Marcel (Model) → Nadia (Data Source) → Ripaldy (Runner) → Ray (README)**.

| Urutan | Nama | NIM | Fokus | Tugas Checkpoint 2 |
|:---:|:---|:---:|:---|:---|
| 1 | Marcel Kevin Togap Siagian | 123140054 | Model | Menyiapkan `SesiBelajar`, `MataKuliah`, dan `StatusSesiBelajar`, termasuk tipe nullable dan extension function model. |
| 2 | Nadia Anatashiva | 123140060 | Data Source | Menyiapkan kontrak `Sumber<T>` dan `SumberSesiBelajarDummy` dengan fungsi `suspend`, `delay`, serta Flow perubahan status. |
| 3 | Ripaldy Saputra Lumbantoruan | 123140179 | Runner | Menyiapkan `runner/Main.kt` untuk menjalankan pengambilan sesi dan mencetak perubahan status dari Flow. |
| 4 | Ray Regan Sitepu | 123140047 | Dokumentasi README | Menulis rangkuman Checkpoint 2, memasukkan log keluaran konsol hasil eksekusi runner, serta mencantumkan tabel pembagian tugas. |

### Cara Menjalankan Runner Checkpoint 2

Runner konsol memiliki entry point `com.example.myfirstkmpapp.runner.MainKt`, berbeda dari entry point aplikasi Desktop. Untuk menjalankannya secara mandiri di Windows, siapkan JDK dan distribusi Kotlin CLI dengan `java` serta `kotlinc` tersedia di `PATH`, dan pastikan folder `lib` Kotlin memuat `kotlinx-coroutines-core-jvm.jar`.

Jalankan perintah PowerShell berikut dari direktori proyek yang berisi `settings.gradle.kts` dan `README.md`. Perintah ini mengompilasi berkas model, data, dan runner; hasil kompilasi disimpan di direktori sementara.

```powershell
$kotlinBin = Split-Path (Get-Command kotlinc).Source -Parent
$kotlinDir = Split-Path $kotlinBin -Parent
$coroutinesJar = Join-Path $kotlinDir 'lib/kotlinx-coroutines-core-jvm.jar'
$buildDir = Join-Path $env:TEMP 'pam-checkpoint2-runner-123140047'
New-Item -ItemType Directory -Path $buildDir -Force | Out-Null

$base = 'shared/src/commonMain/kotlin/com/example/myfirstkmpapp'
$sources = @(Get-ChildItem "$base/model/*.kt", "$base/data/*.kt", "$base/runner/*.kt" |
    ForEach-Object { $_.FullName })

kotlinc @sources -classpath $coroutinesJar -include-runtime -d (Join-Path $buildDir 'runner.jar')
if ($LASTEXITCODE -eq 0) {
    java -cp "${buildDir}/runner.jar;$coroutinesJar" com.example.myfirstkmpapp.runner.MainKt
}
```

### Bukti Keluaran Konsol

Berikut keluaran aktual dari eksekusi runner pada 20 Oktober 2026 menggunakan Kotlin CLI 2.4.20, JDK 25.0.1, dan `kotlinx-coroutines-core-jvm.jar` dari distribusi Kotlin lokal. Kompilasi dan eksekusi runner selesai dengan kode keluar `0`. Bukti eksekusi melalui Gradle yang diberikan kelompok juga disertakan pada screenshot di bawah.

```text
Mengambil data sesi belajar...
Judul: Belajar Bareng Coroutines & Flow KMP
Mata Kuliah: Pengembangan Aplikasi Mobile
Status awal: Dijadwalkan

Sebelum collect flow
Status berubah: Dijadwalkan
Status berubah: Berlangsung(ruang=Lab Komputer 3 / Google Meet)
Status berubah: Selesai(catatan=Materi Coroutines dan Flow selesai didiskusikan)
Sesudah collect flow
```

Keluaran tersebut membuktikan bahwa `ambil(1)` mengembalikan data sesi belajar dan `collect` menerima tiga perubahan status secara berurutan hingga Flow selesai.

### Screenshot Terminal Runner

Tangkapan layar yang diberikan kelompok berikut menunjukkan eksekusi runner melalui Gradle dengan perintah `./gradlew :shared:hotRunJvm "-PmainClass=com.example.myfirstkmpapp.runner.MainKt"`. Keluaran menampilkan perubahan status `Dijadwalkan`, `Berlangsung`, hingga `Selesai`, lalu diakhiri dengan `BUILD SUCCESSFUL in 10s`.

![Bukti eksekusi runner Checkpoint 2 melalui Gradle](./screenshoot/screenshot-terminal-checkpoint2.jpeg)

---

## Dokumentasi Checkpoint 3: Dasar Compose Multiplatform

Pada tahap **Checkpoint 3**, kelompok telah berhasil memvisualisasikan model data dari Checkpoint 2 ke dalam **Layar Pertama (Daftar Sesi Belajar)** menggunakan **Compose Multiplatform** untuk target Android dan Desktop (JVM).

### Rangkuman Pengerjaan

Seluruh kode antarmuka pengguna berada di `shared/src/commonMain/kotlin/com/example/myfirstkmpapp/` agar logika dan komponen tampilan dapat dibagikan secara utuh lintas platform.

| Bagian | Implementasi | Hasil pengerjaan |
|:---|:---|:---|
| Dataset & Fungsi Koleksi | [`data/DataContohSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/DataContohSesi.kt) | Menyediakan 12 data contoh sesi belajar unik dan fungsi koleksi Kotlin: `urutkanBerdasarkanWaktu`, `filterBerdasarkanStatus`, dan `cariSesi`. |
| Komponen Kartu & Status | [`ui/KartuSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/KartuSesiBelajar.kt) | Composable `KartuSesiBelajar` dengan elevasi, tata letak `Row` & `Column`, format waktu, serta badge visual status `LabelStatusSesi` (`Dijadwalkan`, `Berlangsung`, `Selesai`). |
| Layar Utama & Daftar | [`ui/LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt) | Menggunakan `Scaffold`, `LazyColumn` dengan `items(key)`, bilah pencarian (*search bar*), tombol *toggle sort*, dan deretan *FilterChip* status. |
| Aksi Tambah Sesi (FAB) | [`ui/DialogTambahSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogTambahSesi.kt) | Tombol *Floating Action Button* (FAB) pada `Scaffold` yang memunculkan dialog formulir untuk menambah sesi baru secara interaktif. |
| Interaktivitas Detail Sesi | [`ui/DialogDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogDetailSesi.kt) | Dialog pop-up yang muncul saat kartu sesi diklik, menampilkan rincian mata kuliah, waktu, status/ruang, serta tombol pembuka tautan *meeting*. |
| Pengujian Unit | [`commonTest/.../DataContohSesiTest.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/DataContohSesiTest.kt) | 8 test case pengujian unit JVM untuk memverifikasi validitas data contoh, fungsi pengurutan, penyaringan, pencarian, dan penambahan sesi baru. |

### Pembagian Tugas Anggota Kelompok

Urutan pengerjaan: **Ray (Dataset & Layar Daftar) → Ripaldy (Komponen Kartu) → Nadia (Aksi FAB & Formulir Tambah) → Marcel (Interaktivitas Detail, Validasi & README)**.

| Urutan | Nama | NIM | Fokus | Kontribusi Checkpoint 3 |
|:---:|:---|:---:|:---|:---|
| 1 | Ray Regan Sitepu | 123140047 | Dataset & Layar Utama | Menyiapkan dataset 12 sesi belajar & fungsi koleksi (`DataContohSesi.kt`), struktur awal layar daftar (`LazyColumn`), search bar, filter status, unit test awal, serta screenshot Android. |
| 2 | Ripaldy Saputra Lumbantoruan | 123140179 | Komponen Kartu & Status | Memisahkan dan merancang komponen modular [`KartuSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/KartuSesiBelajar.kt), badge status visual [`LabelStatusSesi`], format waktu lokal, dan styling elevasi kartu. |
| 3 | Nadia Anatashiva | 123140060 | Aksi FAB & Formulir Tambah | Menambahkan tombol *Extended Floating Action Button* (FAB) pada `Scaffold`, serta membuat dialog formulir interaktif [`DialogTambahSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogTambahSesi.kt) saat tombol tambah diklik. |
| 4 | Marcel Kevin Togap Siagian | 123140054 | Interaktivitas Kartu, Validasi & README | Mengintegrasikan aksi klik kartu ke dialog detail [`DialogDetailSesi.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/DialogDetailSesi.kt), memvalidasi kompilasi lintas platform, dan menyusun dokumentasi Checkpoint 3 di [README.md](README.md). |

### Tangkapan Layar Tampilan Layar Sesi Belajar (Checkpoint 3)

Berikut dokumentasi visual tampilan aplikasi pada target **Android** (diuji langsung pada perangkat fisik Android) dan **Desktop (JVM)**, mencakup layar daftar utama, aksi tombol tambah sesi (*Floating Action Button*), dan pop-up rincian sesi belajar:

#### 1. Layar Utama Sesi Belajar (Android & Desktop JVM)

| Target Android (Perangkat Fisik) | Target Desktop (JVM Compose) |
|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint3-android.png" width="360" alt="Layar Utama Android" /> | <img src="./screenshoot/screenshot-checkpoint3-desktop.png" width="460" alt="Layar Utama Desktop" /> |
| *Tampilan daftar sesi dengan bilah pencarian, filter status, sorting waktu, kartu sesi, dan Floating Action Button (+ Buat Sesi)* | *Tampilan responsif pada jendela Desktop (JVM) menggunakan basis kode Compose Multiplatform yang sama* |

#### 2. Interaktivitas Fitur: Dialog Tambah Sesi & Dialog Detail Sesi

| Aksi Tambah Sesi (Bagian Nadia) | Interaktivitas Detail Sesi (Bagian Marcel) |
|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint3-tambah.png" width="360" alt="Dialog Tambah Sesi" /> | <img src="./screenshoot/screenshot-checkpoint3-detail.png" width="360" alt="Dialog Detail Sesi" /> |
| *Dialog formulir interaktif `DialogTambahSesi` saat menekan tombol `+ Buat Sesi` (FAB)* | *Dialog detail `DialogDetailSesi` yang muncul saat salah satu kartu sesi diklik pada daftar* |

---

## Tangkapan Layar Aplikasi (Screenshots)

### 1. Checkpoint 3 - Tampilan Android & Desktop
- **Android (Perangkat Fisik)**: [`screenshoot/screenshot-checkpoint3-android.png`](./screenshoot/screenshot-checkpoint3-android.png)
- **Desktop (JVM)**: [`screenshoot/screenshot-checkpoint3-desktop.png`](./screenshoot/screenshot-checkpoint3-desktop.png)
- **Formulir Tambah Sesi (Nadia)**: [`screenshoot/screenshot-checkpoint3-tambah.png`](./screenshoot/screenshot-checkpoint3-tambah.png)
- **Modal Detail Sesi (Marcel)**: [`screenshoot/screenshot-checkpoint3-detail.png`](./screenshoot/screenshot-checkpoint3-detail.png)

### 2. Checkpoint 2 - Bukti Eksekusi Runner Terminal
![Bukti eksekusi runner Checkpoint 2](./screenshoot/screenshot-terminal-checkpoint2.jpeg)

### 3. Checkpoint 1 - Tampilan Awal Aplikasi
![Android View Checkpoint 1](./screenshoot/screenshot-android.jpeg)
---

## Cara Menjalankan Aplikasi
Pastikan Android Studio telah terpasang dengan plugin **Kotlin Multiplatform** serta **JDK 21** sesuai konfigurasi toolchain Gradle proyek.

### 1. Menjalankan di Desktop (JVM)
Cara paling cepat dan ringan untuk pengujian kode bersama tanpa emulator:
```bash
./gradlew :desktopApp:run
```

---

## Dokumentasi Checkpoint 4: State, MVVM, dan Form Sesi Belajar

Checkpoint 4 menghubungkan layar daftar dengan **Form Sesi Belajar** melalui tombol **Buat Sesi**. Input dikelola oleh ViewModel, tombol simpan mengikuti validasi terhitung, dan sesi yang berhasil disimpan langsung tersedia pada daftar melalui `StateFlow` penyimpanan bersama.

### Arsitektur dan Implementasi

```text
FormSesiScreen -- event ubah...() / simpan() --> FormSesiViewModel
       ^                                           |
       |--------- StateFlow<FormSesiUiState> --------|
                                                   |
                                      viewModelScope.launch
                                                   |
                                      PenyimpananSesiBelajar
                                                   |
                                   StateFlow<List<SesiBelajar>>
                                                   |
                                          LayarSesiBelajar
```

| Bagian | Berkas | Perilaku |
|:---|:---|:---|
| State immutable | [`FormSesiUiState.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiUiState.kt) | Menyimpan judul, daftar/pilihan mata kuliah, jadwal, moda, tempat/link, loading, serta pesan hasil. `mataKuliahTerpilih` dan `bisaSimpan` dihitung melalui getter. |
| ViewModel | [`FormSesiViewModel.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiViewModel.kt) | Mengekspos `StateFlow` hanya-baca; mutasi memakai `copy()` dan `update()`. Menyimpan lewat `viewModelScope.launch`, menangani error dan pembatalan lifecycle, serta mengabaikan simpan ganda saat loading. |
| Form dan state hoisting | [`FormSesiScreen.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/FormSesiScreen.kt), [`KolomTeks.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/KolomTeks.kt) | Membaca state menggunakan `collectAsState()`, mengirim event ke ViewModel, menampilkan pratinjau serta pesan hasil, dan mengunci input/navigasi saat menyimpan. |
| Penyimpanan bersama | [`PenyimpananSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/data/PenyimpananSesiBelajar.kt) | Menambahkan sesi di awal koleksi dan memancarkan daftar terbaru. Penyimpanan masih di memori dan kembali ke data contoh setelah aplikasi dimulai ulang. |
| Integrasi dua layar | [`App.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/App.kt), [`LayarSesiBelajar.kt`](shared/src/commonMain/kotlin/com/example/myfirstkmpapp/ui/LayarSesiBelajar.kt) | Tombol **Buat Sesi** membuka form MVVM. Batal kembali ke daftar, simpan sukses kembali setelah penulisan selesai, dan pembukaan form berikutnya mereset input. Dialog tambah Checkpoint 3 tetap disimpan sebagai kode historis. |

### Validasi dan Alur Simpan

`val bisaSimpan: Boolean get()` bernilai `true` apabila judul tidak kosong/whitespace dan maksimal 60 karakter, indeks mata kuliah menunjuk pilihan yang tersedia, jadwal serta tempat/link terisi, dan `sedangMenyimpan == false`. Getter dihitung ulang dari state sehingga tidak ada flag validasi terpisah yang harus disinkronkan. Jadwal menggunakan format input `yyyy-MM-dd'T'HH:mm`; validasi saat ini memeriksa keterisian, belum memvalidasi tanggal kalender atau alamat URL.

1. Fungsi `ubahJudul()`, `ubahIndeksMataKuliah()`, `ubahWaktuMulai()`, `ubahIsOnline()`, dan `ubahTempatAtauLink()` membuat salinan state dan membersihkan pesan hasil sebelumnya. Judul dibatasi 60 karakter; indeks di luar daftar diabaikan.
2. `simpan()` menolak form tidak valid dengan pesan error. Untuk form valid, loading diaktifkan sebelum coroutine dijadwalkan sehingga klik ganda tidak menambah sesi dua kali.
3. ViewModel membuat `SesiBelajar` dengan ID berikutnya, kode mata kuliah pada judul, dan input yang sudah di-`trim()`. Mengikuti model yang tersedia, sesi daring memakai `Dijadwalkan` dengan tautan, sedangkan sesi luring memakai `Berlangsung(ruang)` tanpa tautan.
4. Secara bawaan, fungsi simpan memanggil `PenyimpananSesiBelajar.tambah()`. Fungsi `suspend` ini dapat diganti dalam unit test untuk mensimulasikan penyimpanan lambat/gagal tanpa menambahkan jeda buatan pada aplikasi.
5. Sukses mereset form, menyiapkan pesan sukses, mengakhiri loading, lalu memanggil `onSelesai()` untuk kembali ke daftar. Pada alur aplikasi, pesan sukses berada pada state form dan navigasi langsung menampilkan daftar yang diperbarui. Kegagalan mempertahankan input dan menampilkan pesan agar pengguna dapat mencoba lagi. `CancellationException` diteruskan, sedangkan `finally` membersihkan loading.

### Unit Test JVM

| Kumpulan pengujian | Lokasi | Cakupan |
|:---|:---|:---|
| 6 test validasi form | [`FormSesiUiStateTest.kt`](shared/src/commonTest/kotlin/com/example/myfirstkmpapp/FormSesiUiStateTest.kt) | Default, setiap field kosong/whitespace, batas judul, loading dan perhitungan ulang `copy()`, daftar/indeks mata kuliah tidak valid, serta pilihan dan moda pertemuan. |
| 12 test ViewModel | [`FormSesiViewModelTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiViewModelTest.kt) | Mutasi immutable, batas judul/indeks, pergantian moda, penolakan form tidak valid, pembersihan error, simpan luring/daring, trim dan pemetaan model, urutan callback, loading dan simpan ganda, retry setelah gagal, pembatalan lifecycle, reset, serta ID unik pada simpan berurutan. |

Test coroutine menggunakan `kotlinx-coroutines-test`, `Dispatchers.setMain(StandardTestDispatcher())`, dan `runTest`. `runCurrent()` serta `advanceUntilIdle()` mengendalikan coroutine tanpa menunggu waktu nyata. Penyimpanan dan dispatcher direset setelah setiap test agar hasil antartest tidak saling memengaruhi. Test ViewModel ditempatkan di `jvmTest`, sedangkan validasi murni di `commonTest` agar dapat digunakan lintas platform.

Jalankan dari folder yang memuat `settings.gradle.kts` (JDK 21 dan Android SDK 36 sesuai konfigurasi proyek):

```powershell
.\gradlew.bat :shared:jvmTest :desktopApp:classes --console=plain
```

Pada macOS/Linux, gunakan `./gradlew` dengan argumen yang sama. Laporan pengujian tersedia di `shared/build/reports/tests/jvmTest/index.html`.

**Hasil verifikasi 26 Oktober 2026:** `:shared:jvmTest` dan `:desktopApp:classes` berhasil (`BUILD SUCCESSFUL`). Total **26 test lulus, 0 gagal, 0 error, 0 dilewati**: 18 test Checkpoint 4, 6 test dataset Checkpoint 3, serta 2 test dasar proyek. Verifikasi memakai Gradle Wrapper 9.4.1 dan JDK 21. Target iOS tidak diuji pada host Windows.

### Tangkapan Layar Checkpoint 4

Berikut tangkapan jendela aplikasi **Desktop (JVM Compose)** pada 26 Oktober 2026 menggunakan komponen aplikasi yang sama dengan target Android. Screenshot ini mendokumentasikan tampilan Desktop; tidak diklaim sebagai hasil pengujian perangkat Android.

| Form sesi sebelum input | Daftar sesi belajar |
|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint4-form-kosong.png" width="390" alt="Form MVVM dengan judul kosong dan tombol Simpan Sesi nonaktif" /> | <img src="./screenshoot/screenshot-checkpoint4-daftar.png" width="390" alt="Daftar sesi belajar dengan pencarian, filter, dan tombol Buat Sesi" /> |
| Judul kosong membuat `bisaSimpan` bernilai `false`; pratinjau dan pilihan mata kuliah/moda membaca state form. | Daftar membaca `PenyimpananSesiBelajar.daftar` dan menyediakan tombol **Buat Sesi** untuk membuka form. |

Setelah menyimpan sesi **Diskusi MVVM dan Unit Test** (27 Oktober 2026, 16.00, Lab Komputer 3), aplikasi kembali ke daftar dengan **13 sesi** dan kartu baru berada paling atas sesuai urutan waktu. Bukti ini diambil dari harness Desktop sementara yang mengisi form melalui fungsi `ubah...()` dan memanggil `simpan()` pada ViewModel, menggunakan callback navigasi aplikasi. Kode harness dipulihkan setelah pengambilan gambar.

<img src="./screenshoot/screenshot-checkpoint4-setelah-simpan.png" width="470" alt="Daftar diperbarui menjadi 13 sesi setelah ViewModel menyimpan Diskusi MVVM dan Unit Test" />

### Pembagian Kerja Checkpoint 4

| Nama | NIM | Tanggung jawab |
|:---|:---:|:---|
| Ray Regan Sitepu | 123140047 | Arsitektur `FormSesiUiState` dan validasi terhitung; `FormSesiViewModel` dengan coroutine, loading, error dan penyimpanan; unit test JVM; integrasi alur form ke daftar; README Checkpoint 4 dan bukti tampilan. |
| Nadia Anatashiva | 123140060 | Layar form `FormSesiScreen`, komponen input stateless `KolomTeks`, state hoisting, pilihan mata kuliah/moda, dan pratinjau sesi. |
| Ripaldy Saputra Lumbantoruan | 123140179 | Penyimpanan bersama `PenyimpananSesiBelajar` berbasis `StateFlow` dan komponen kartu/status sesi yang dipakai daftar. |
| Marcel Kevin Togap Siagian | 123140054 | Fondasi model sesi/mata kuliah/status, interaktivitas detail sesi, dan koordinasi integrasi kelompok. |

Tabel mencatat bagian Ray untuk Checkpoint 4 serta komponen pendukung anggota lain yang sudah ada dalam proyek. Riwayat kontribusi Checkpoint 1–3 tetap dicatat pada bagian masing-masing di atas.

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
- [`SesiBelajarDtoTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SesiBelajarDtoTest.kt) (4 test): konversi DTO <-> domain model.
- [`SumberSesiJaringanTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/SumberSesiJaringanTest.kt) (3 test): `SumberSesiJaringan.semua()`/`ambil()`/`pantau()`/`kirim()` via `MockEngine`, propagasi error HTTP 500, serta `SumberSesiBelajarDummy.semua()`/`kirim()`/`ambil()`.
- [`FormSesiKirimTest.kt`](shared/src/jvmTest/kotlin/com/example/myfirstkmpapp/FormSesiKirimTest.kt) (3 test): pengiriman sesi lewat `Sumber` & penanganan error kirim.
- Total hasil `:shared:jvmTest`: **43 test lulus, 0 gagal, 0 dilewati**.

### Tangkapan Layar Checkpoint 6 (Desktop JVM — Tiga Keadaan Jaringan)

Bukti tampilan aplikasi `App(baseUrl)` terhubung ke server HTTP lokal via `SumberSesiJaringan` + `SesiApi` (`GET /sesi`):

| State Memuat | State Berhasil | State Gagal (HTTP 500) |
|:---:|:---:|:---:|
| <img src="./screenshoot/screenshot-checkpoint6-memuat.png" width="260" alt="State Memuat menampilkan CircularProgressIndicator dan teks Memuat daftar sesi belajar" /> | <img src="./screenshoot/screenshot-checkpoint6-berhasil.png" width="260" alt="State Berhasil menampilkan daftar sesi hasil pemetaan DTO dari REST API" /> | <img src="./screenshoot/screenshot-checkpoint6-gagal.png" width="260" alt="State Gagal menampilkan pesan ramah pengguna tanpa stacktrace dan tombol Coba lagi" /> |
| `DaftarSesiUiState.Memuat` menampilkan indikator loading dan menonaktifkan tombol **Segarkan**. | `DaftarSesiUiState.Berhasil` menampilkan daftar sesi hasil konversi `SesiBelajarDto.keSesiBelajar()`. | `DaftarSesiUiState.Gagal` menampilkan pesan error ramah pengguna dan tombol **Coba lagi**. |
