package com.example.myfirstkmpapp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Konfigurasi HttpClient bersama untuk pemanggilan REST API Sesi Belajar. */
fun buatClient(
    engine: HttpClientEngine? = null,
    timeoutMs: Long = 15_000,
): HttpClient {
    val konfigurasi: HttpClientConfig<*>.() -> Unit = {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = timeoutMs
        }
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    println("[Ktor] $message")
                }
            }
            level = LogLevel.INFO
        }
    }
    return if (engine != null) HttpClient(engine, konfigurasi) else HttpClient(konfigurasi)
}

/** Mengubah exception HTTP/jaringan menjadi pesan ringkas dan aman bagi pengguna. */
fun pesanUntuk(e: Throwable): String = when (e) {
    is HttpRequestTimeoutException -> "Server terlalu lama menjawab. Coba lagi."
    is ClientRequestException ->
        if (e.response.status.value == 404) "Sesi belajar tidak ditemukan."
        else "Permintaan ditolak server (${e.response.status.value})."
    is ServerResponseException -> "Server sedang bermasalah (${e.response.status.value}). Coba lagi nanti."
    else -> "Tidak bisa terhubung ke server. Periksa koneksi internet."
}
