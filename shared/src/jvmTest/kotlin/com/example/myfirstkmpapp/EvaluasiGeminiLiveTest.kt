package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.ai.*
import java.io.File
import java.time.LocalDateTime
import java.time.Instant
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assume.assumeTrue
import kotlin.test.*

@Serializable
data class KasusEvaluasiGemini(
    val id: Int, val kategori: String, val catatan: String,
    val kodeAcuan: String?, val jadwalAcuan: String? = null,
    val jamMinimal: Int? = null, val jamMaksimal: Int? = null,
)
@Serializable
data class HasilEvaluasiGemini(
    val kasus: KasusEvaluasiGemini, val keluaran: SaranSesi?,
    val lulus: Boolean, val alasan: String,
)
@Serializable
data class LaporanEvaluasiGemini(
    val waktuUtc: String, val model: String, val benar: Int,
    val total: Int, val akurasi: Double, val hasil: List<HasilEvaluasiGemini>,
)

/** Evaluasi API dengan flag runGeminiEvaluation. */
class EvaluasiGeminiLiveTest {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    @Test fun acuanMemuatSepuluhKasusUnikDanEnamMataKuliahForm() {
        val root = File(System.getProperty("evaluasiProjectRoot"))
        val kasus = json.decodeFromString<List<KasusEvaluasiGemini>>(File(root, "evaluasi/kasus-gemini.json").readText())
        assertEquals((1..10).toList(), kasus.map { it.id })
        assertEquals(KODE_MATA_KULIAH.toSet(), kasus.mapNotNull { it.kodeAcuan }.toSet())
        assertTrue(kasus.all { it.catatan.isNotBlank() })
        assertEquals(1, kasus.count { it.kodeAcuan == null })
        assertTrue(kasus.any { it.kategori == "typo" })
        assertTrue(kasus.any { it.kategori == "jadwal implisit" })
    }

    @Test fun evaluasiSepuluhKasusKeGeminiNyata() = runBlocking {
        assumeTrue("Aktifkan hanya dengan -PrunGeminiEvaluation=true", System.getProperty("runGeminiEvaluation") == "true")
        val key = System.getenv("GEMINI_API_KEY").orEmpty()
        check(key.isNotBlank()) { "Pasang GEMINI_API_KEY pada environment lokal sebelum menjalankan evaluasi live." }
        val root = File(System.getProperty("evaluasiProjectRoot"))
        val kasus = json.decodeFromString<List<KasusEvaluasiGemini>>(File(root, "evaluasi/kasus-gemini.json").readText())
        assertEquals(10, kasus.size)
        val client = buatClientGemini()
        val hasil = try {
            val asisten = AsistenGemini(client, key)
            kasus.map { kasusUji ->
                val result = asisten.sarankan(kasusUji.catatan)
                val saran = result.getOrNull()
                val jadwal = saran?.let { runCatching { LocalDateTime.parse(it.rekomendasiJadwal) }.getOrNull() }
                val alasan = when {
                    saran == null -> "Permintaan gagal; tidak dihitung sebagai jawaban benar."
                    kasusUji.kodeAcuan == null -> "Topik di luar daftar mata kuliah."
                    saran.mataKuliahKode != kasusUji.kodeAcuan -> "Kode mata kuliah berbeda dari acuan."
                    saran.judulSaran.isBlank() || saran.judulSaran.length > 60 || saran.agendaRingkas.isBlank() -> "Judul/agenda tidak memenuhi kontrak."
                    jadwal == null -> "Jadwal bukan tanggal kalender ISO yang valid."
                    kasusUji.jadwalAcuan != null && saran.rekomendasiJadwal != kasusUji.jadwalAcuan -> "Jadwal eksplisit tidak dipertahankan."
                    kasusUji.jamMinimal != null && jadwal.hour < kasusUji.jamMinimal -> "Jam sebelum rentang acuan."
                    kasusUji.jamMaksimal != null && jadwal.hour > kasusUji.jamMaksimal -> "Jam setelah rentang acuan."
                    else -> "Kode, struktur, dan batas jadwal sesuai acuan; agenda perlu diperiksa manual."
                }
                HasilEvaluasiGemini(kasusUji, saran, alasan.startsWith("Kode, struktur"), alasan)
            }
        } finally { client.close() }
        val benar = hasil.count { it.lulus }
        val laporan = LaporanEvaluasiGemini(Instant.now().toString(), GEMINI_MODEL, benar, kasus.size,
            benar.toDouble() / kasus.size, hasil)
        val output = File(root, "shared/build/reports/evaluasi-gemini/hasil.json")
        output.parentFile.mkdirs(); output.writeText(json.encodeToString(laporan))
        println("Evaluasi live Gemini: $benar/${kasus.size}; laporan: ${output.absolutePath}")
        assertEquals(10, hasil.size)
    }
}
