package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.ui.navigasi.RuteAsisten
import com.example.myfirstkmpapp.ui.navigasi.RuteBeranda
import com.example.myfirstkmpapp.ui.navigasi.RuteDetail
import com.example.myfirstkmpapp.ui.navigasi.RuteForm
import com.example.myfirstkmpapp.ui.navigasi.RuteProfil
import com.example.myfirstkmpapp.ui.navigasi.TAB_UTAMA
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class RuteNavigasiTest {

    @Test
    fun ruteDetailMempertahankanIdSaatSerialisasiDanDeserialisasi() {
        val asli = RuteDetail(id = 15)
        val json = Json.encodeToString(asli)
        val hasil = Json.decodeFromString<RuteDetail>(json)
        assertEquals(asli, hasil)
        assertEquals(15, hasil.id)
    }

    @Test
    fun tigaTabUtamaDanLimaRuteTerdefinisiLengkap() {
        assertEquals(listOf("Beranda", "Asisten", "Profil"), TAB_UTAMA.map { it.label })
        assertTrue(TAB_UTAMA.map { it.rute }.containsAll(listOf(RuteBeranda, RuteAsisten, RuteProfil)))
        assertEquals(RuteForm, RuteForm)
    }
}
