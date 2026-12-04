package com.example.myfirstkmpapp.ai

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json

const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
const val GEMINI_MODEL = "gemini-3.5-flash-lite"
const val URL_GEMINI = "$GEMINI_BASE_URL/$GEMINI_MODEL:generateContent"

/** Membuat HttpClient khusus Gemini API dengan timeout memadai dan JSON lenient parsing. */
fun buatClientGemini(
    engine: HttpClientEngine? = null,
    timeoutMs: Long = 30_000,
): HttpClient {
    val konfigurasi: HttpClientConfig<*>.() -> Unit = {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = timeoutMs
        }
    }
    return if (engine != null) HttpClient(engine, konfigurasi) else HttpClient(konfigurasi)
}

/** Implementasi [AsistenSesi] memakai Gemini REST API dengan keluaran JSON terstruktur. */
class AsistenGemini(
    private val client: HttpClient = buatClientGemini(),
    private val kunci: String,
    private val url: String = URL_GEMINI,
) : AsistenSesi {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    override suspend fun sarankan(catatan: String): Result<SaranSesi> {
        if (kunci.isBlank()) {
            return Result.failure(IllegalStateException("GEMINI_API_KEY belum diisi."))
        }
        if (catatan.isBlank()) {
            return Result.failure(IllegalArgumentException("Catatan sesi belajar tidak boleh kosong."))
        }
        return try {
            val response = client.post(url) {
                parameter("key", kunci)
                contentType(ContentType.Application.Json)
                setBody(permintaanGemini(susunPrompt(catatan)))
            }
            if (!response.status.isSuccess()) {
                return Result.failure(
                    IllegalStateException("Gagal menghubungi AI (HTTP ${response.status.value}). Coba lagi nanti.")
                )
            }
            val jawab = response.body<GeminiResponse>()
            val teks = jawab.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?: return Result.failure(IllegalStateException("AI tidak memberi jawaban (mungkin terblokir filter)."))
            Result.success(json.decodeFromString<SaranSesi>(teks))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val pesanAman = e.message?.replace(kunci, "[REDACTED]") ?: "Gagal menghubungi Gemini API."
            Result.failure(IllegalStateException(pesanAman))
        }
    }
}
