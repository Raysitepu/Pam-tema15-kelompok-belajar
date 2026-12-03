package com.example.myfirstkmpapp.ai

/** Kontrak asisten AI untuk menyusun saran sesi belajar dari catatan bebas pengguna. */
interface AsistenSesi {
    suspend fun sarankan(catatan: String): Result<SaranSesi>
}

/** Mengembalikan [AsistenGemini] jika kunci tersedia, atau [AsistenPalsu] untuk mode luring/uji. */
fun buatAsistenSesi(kunci: String): AsistenSesi =
    if (kunci.isNotBlank()) AsistenGemini(kunci = kunci) else AsistenPalsu()
