# PAM — Tema 15: Kelompok Belajar (Checkpoint 4)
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
- `Tugas4`: Branch pengerjaan Checkpoint 4 (State, MVVM, dan Form Sesi Belajar).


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

Tabel mencatat bagian Ray untuk Checkpoint 4 serta komponen pendukung anggota lain pada tahap ini.

---

## Cara Menjalankan Aplikasi
Pastikan Android Studio telah terpasang dengan plugin **Kotlin Multiplatform** serta **JDK 21** sesuai konfigurasi toolchain Gradle proyek.

### 1. Menjalankan di Desktop (JVM)
Cara paling cepat dan ringan untuk pengujian kode bersama tanpa emulator:
```bash
./gradlew :desktopApp:run
```

