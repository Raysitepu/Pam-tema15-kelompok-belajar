package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.data.remote.*
import com.example.myfirstkmpapp.model.StatusSesiBelajar
import kotlinx.serialization.json.Json
import kotlin.test.*

class SesiBelajarDtoTest {
    private fun dto(status: String = "Dijadwalkan") = SesiBelajarDto(
        id = 17, judul = "Diskusi", mataKuliahKode = "IF25-22017",
        mataKuliahNama = "PAM", waktuMulai = "2026-12-05T19:30", status = status,
        ruang = "Lab IF", catatan = "Tuntas",
    )

    @Test fun memetakanSemuaStatusDanNilaiKhususnya() {
        assertEquals(StatusSesiBelajar.Dijadwalkan, dto().keSesiBelajar().status)
        assertEquals(StatusSesiBelajar.Berlangsung("Lab IF"), dto(" berlangsung ").keSesiBelajar().status)
        assertEquals(StatusSesiBelajar.Selesai("Tuntas"), dto("SELESAI").keSesiBelajar().status)
        assertEquals(StatusSesiBelajar.Dijadwalkan, dto("baru-dari-server").keSesiBelajar().status)
    }

    @Test fun mataKuliahBersarangDidahulukanDanFallbackAman() {
        val sesi = dto().copy(mataKuliah = MataKuliahDto("BD", "Basis Data", 4)).keSesiBelajar()
        assertEquals("BD", sesi.mataKuliah.kode)
        assertEquals(4, sesi.mataKuliah.sks)
        val umum = dto().copy(mataKuliahKode = null, mataKuliahNama = "").keSesiBelajar()
        assertEquals("IF-UMUM", umum.mataKuliah.kode)
        assertEquals("Mata Kuliah Umum", umum.mataKuliah.nama)
    }

    @Test fun payloadPostMempertahankanRuangCatatanDanLink() {
        for (status in listOf("Dijadwalkan", "Berlangsung", "Selesai")) {
            val sesi = dto(status).copy(tautanMeeting = "https://meet.example/sesi").keSesiBelajar()
            val payload = sesi.keDtoBaru()
            assertEquals(sesi.judul, payload.judul)
            assertEquals(sesi.mataKuliah.kode, payload.mataKuliahKode)
            assertEquals(sesi.waktuMulai, payload.waktuMulai)
            assertEquals(sesi.tautanMeeting, payload.tautanMeeting)
            assertEquals(status, payload.status)
            if (status == "Berlangsung") assertEquals("Lab IF", payload.ruang)
            if (status == "Selesai") assertEquals("Tuntas", payload.catatan)
        }
    }

    @Test fun serialNameMembacaJsonApi() {
        val data = Json.decodeFromString<SesiBelajarDto>("""{"id":7,"judul":"REST","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-12-05T19:30","tautan_meeting":null}""")
        assertEquals("IF25-22017", data.keSesiBelajar().mataKuliah.kode)
        assertEquals(7, data.id)
    }
}
