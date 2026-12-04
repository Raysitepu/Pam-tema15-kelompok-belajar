package com.example.myfirstkmpapp.ai

import kotlinx.serialization.Serializable

@Serializable
data class SkemaProperti(
    val type: String,
    val properties: Map<String, SkemaProperti>? = null,
    val enum: List<String>? = null,
    val required: List<String>? = null,
)

val SKEMA_SARAN_SESI = SkemaProperti(
    type = "OBJECT",
    properties = mapOf(
        "mataKuliahKode" to SkemaProperti("STRING", enum = KODE_MATA_KULIAH),
        "judulSaran" to SkemaProperti("STRING"),
        "rekomendasiJadwal" to SkemaProperti("STRING"),
        "agendaRingkas" to SkemaProperti("STRING"),
        "alasan" to SkemaProperti("STRING"),
    ),
    required = listOf("mataKuliahKode", "judulSaran", "rekomendasiJadwal", "agendaRingkas"),
)

@Serializable
data class PartGemini(val text: String)

@Serializable
data class ContentGemini(val parts: List<PartGemini>)

@Serializable
data class GenerationConfigGemini(
    val responseMimeType: String,
    val responseSchema: SkemaProperti,
)

@Serializable
data class GeminiRequest(
    val contents: List<ContentGemini>,
    val generationConfig: GenerationConfigGemini,
)

@Serializable
data class CandidateGemini(val content: ContentGemini? = null)

@Serializable
data class GeminiResponse(val candidates: List<CandidateGemini>? = null)

fun permintaanGemini(prompt: String): GeminiRequest = GeminiRequest(
    contents = listOf(ContentGemini(listOf(PartGemini(prompt)))),
    generationConfig = GenerationConfigGemini(
        responseMimeType = "application/json",
        responseSchema = SKEMA_SARAN_SESI,
    ),
)
