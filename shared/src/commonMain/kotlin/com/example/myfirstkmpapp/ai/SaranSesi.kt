package com.example.myfirstkmpapp.ai

import kotlinx.serialization.Serializable

/** Keluaran terstruktur saran sesi belajar dari asisten AI. */
@Serializable
data class SaranSesi(
    val mataKuliahKode: String,
    val judulSaran: String,
    val rekomendasiJadwal: String,
    val agendaRingkas: String,
    val alasan: String = "",
)
