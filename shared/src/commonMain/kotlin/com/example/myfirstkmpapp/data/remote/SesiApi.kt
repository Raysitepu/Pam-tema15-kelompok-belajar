package com.example.myfirstkmpapp.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

const val BASE_URL_DEFAULT = "http://127.0.0.1:18080"

/** Klien endpoint REST API untuk operasi GET daftar, GET detail, dan POST tambah sesi belajar. */
class SesiApi(
    private val client: HttpClient,
    baseUrl: String = BASE_URL_DEFAULT,
) {
    private val root = baseUrl.trimEnd('/')

    suspend fun semua(): List<SesiBelajarDto> =
        client.get("$root/sesi").body()

    suspend fun ambil(id: Int): SesiBelajarDto =
        client.get("$root/sesi/$id").body()

    suspend fun kirim(baru: SesiBelajarBaruDto): SesiBelajarDto =
        client.post("$root/sesi") {
            contentType(ContentType.Application.Json)
            setBody(baru)
        }.body()
}
