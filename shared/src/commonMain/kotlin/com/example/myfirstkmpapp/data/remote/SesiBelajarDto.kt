package com.example.myfirstkmpapp.data.remote

import com.example.myfirstkmpapp.model.MataKuliah
import com.example.myfirstkmpapp.model.SesiBelajar
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MataKuliahDto(
    val kode: String,
    val nama: String,
    val sks: Int = 3,
)

@Serializable
data class SesiBelajarDto(
    val id: Int,
    val judul: String,
    @SerialName("mata_kuliah") val mataKuliah: MataKuliahDto? = null,
    @SerialName("mata_kuliah_kode") val mataKuliahKode: String? = null,
    @SerialName("mata_kuliah_nama") val mataKuliahNama: String? = null,
    @SerialName("mata_kuliah_sks") val mataKuliahSks: Int = 3,
    @SerialName("waktu_mulai") val waktuMulai: String,
    @SerialName("tautan_meeting") val tautanMeeting: String? = null,
    val status: String = "Dijadwalkan",
    val ruang: String? = null,
    val catatan: String? = null,
)

@Serializable
data class SesiBelajarBaruDto(
    val judul: String,
    @SerialName("mata_kuliah_kode") val mataKuliahKode: String,
    @SerialName("mata_kuliah_nama") val mataKuliahNama: String,
    @SerialName("mata_kuliah_sks") val mataKuliahSks: Int = 3,
    @SerialName("waktu_mulai") val waktuMulai: String,
    @SerialName("tautan_meeting") val tautanMeeting: String? = null,
    val status: String = "Dijadwalkan",
    val ruang: String? = null,
    val catatan: String? = null,
)

/** Memetakan DTO respons REST API ke model domain [SesiBelajar] tanpa membocorkan skema JSON. */
fun SesiBelajarDto.keSesiBelajar(): SesiBelajar {
    val matkul = mataKuliah?.let { MataKuliah(it.kode, it.nama, it.sks) }
        ?: MataKuliah(
            kode = mataKuliahKode.orEmpty().ifBlank { "IF-UMUM" },
            nama = mataKuliahNama.orEmpty().ifBlank { "Mata Kuliah Umum" },
            sks = mataKuliahSks,
        )
    val statusDomain = when (status.trim().lowercase()) {
        "berlangsung" -> StatusSesiBelajar.Berlangsung(ruang.orEmpty())
        "selesai" -> StatusSesiBelajar.Selesai(catatan.orEmpty())
        else -> StatusSesiBelajar.Dijadwalkan
    }
    return SesiBelajar(
        id = id,
        judul = judul,
        mataKuliah = matkul,
        waktuMulai = waktuMulai,
        tautanMeeting = tautanMeeting,
        status = statusDomain,
    )
}

/** Mengonversi model domain [SesiBelajar] menjadi payload POST ke server. */
fun SesiBelajar.keDtoBaru(): SesiBelajarBaruDto = when (val st = status) {
    StatusSesiBelajar.Dijadwalkan -> SesiBelajarBaruDto(
        judul = judul,
        mataKuliahKode = mataKuliah.kode,
        mataKuliahNama = mataKuliah.nama,
        mataKuliahSks = mataKuliah.sks,
        waktuMulai = waktuMulai,
        tautanMeeting = tautanMeeting,
        status = "Dijadwalkan",
    )
    is StatusSesiBelajar.Berlangsung -> SesiBelajarBaruDto(
        judul = judul,
        mataKuliahKode = mataKuliah.kode,
        mataKuliahNama = mataKuliah.nama,
        mataKuliahSks = mataKuliah.sks,
        waktuMulai = waktuMulai,
        tautanMeeting = tautanMeeting,
        status = "Berlangsung",
        ruang = st.ruang,
    )
    is StatusSesiBelajar.Selesai -> SesiBelajarBaruDto(
        judul = judul,
        mataKuliahKode = mataKuliah.kode,
        mataKuliahNama = mataKuliah.nama,
        mataKuliahSks = mataKuliah.sks,
        waktuMulai = waktuMulai,
        tautanMeeting = tautanMeeting,
        status = "Selesai",
        catatan = st.catatan,
    )
}
