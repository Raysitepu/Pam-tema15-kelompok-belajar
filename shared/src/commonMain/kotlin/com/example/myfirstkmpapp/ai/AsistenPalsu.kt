package com.example.myfirstkmpapp.ai

import kotlinx.coroutines.delay

/** Implementasi offline deterministik tanpa kuota maupun kunci API untuk pengembangan & pengujian. */
class AsistenPalsu(private val tundaMs: Long = 0L) : AsistenSesi {
    override suspend fun sarankan(catatan: String): Result<SaranSesi> {
        if (catatan.isBlank()) {
            return Result.failure(IllegalArgumentException("Catatan sesi belajar tidak boleh kosong."))
        }
        if (tundaMs > 0L) delay(tundaMs)
        val teks = catatan.lowercase()
        val kode = when {
            listOf("compose", "kotlin", "ktor", "pam", "navigation").any { it in teks } -> "IF25-22017"
            listOf("pbo", "oop", "polimorfisme", "inheritance").any { it in teks } -> "IF25-21011"
            listOf("sql", "basis data", "database", "3nf", "join").any { it in teks } -> "IF25-21012"
            listOf("tree", "stack", "queue", "struktur").any { it in teks } -> "IF25-21013"
            listOf("jaringan", "subnet", "routing", "tcp").any { it in teks } -> "IF25-22014"
            listOf("memori", "sistem operasi", "scheduling", "process").any { it in teks } -> "IF25-22015"
            else -> KODE_MATA_KULIAH.firstOrNull() ?: "IF25-22017"
        }
        val matkul = DAFTAR_MATA_KULIAH.firstOrNull { it.kode == kode }
        return Result.success(
            SaranSesi(
                mataKuliahKode = kode,
                judulSaran = "Diskusi ${matkul?.nama ?: kode}".take(60),
                rekomendasiJadwal = "2026-10-28T19:30",
                agendaRingkas = "Membahas ${catatan.trim().take(80)}.",
                alasan = "Saran offline sesuai kata kunci topik pada catatan.",
            )
        )
    }
}

/** Implementasi tiruan yang selalu gagal untuk menguji fallback form manual dan error recovery. */
class AsistenGagal(
    private val pesan: String = "Layanan AI tidak tersedia saat ini. Isi form secara manual.",
) : AsistenSesi {
    override suspend fun sarankan(catatan: String): Result<SaranSesi> =
        Result.failure(IllegalStateException(pesan))
}
