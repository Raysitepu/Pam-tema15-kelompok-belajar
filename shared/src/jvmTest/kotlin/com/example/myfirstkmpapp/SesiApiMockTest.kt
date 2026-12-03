package com.example.myfirstkmpapp

import com.example.myfirstkmpapp.data.remote.*
import io.ktor.client.engine.mock.*
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.*
import io.ktor.http.content.TextContent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.*
import kotlin.test.*

class SesiApiMockTest {
    private val respons = """{"id":42,"judul":"Diskusi REST","mata_kuliah_kode":"IF25-22017","mata_kuliah_nama":"PAM","waktu_mulai":"2026-12-05T19:30"}"""
    private val headers = headersOf(HttpHeaders.ContentType, "application/json")

    @Test fun getDaftarDanDetail200Diparse() = runTest {
        val paths = mutableListOf<String>()
        val client = buatClient(MockEngine { request ->
            assertEquals(HttpMethod.Get, request.method)
            paths += request.url.encodedPath
            respond(if (request.url.encodedPath.endsWith("/42")) respons else "[$respons]", HttpStatusCode.OK, headers)
        })
        try {
            val api = SesiApi(client, "https://uji.example/")
            assertEquals(42, api.semua().single().id)
            assertEquals("Diskusi REST", api.ambil(42).judul)
            assertEquals(listOf("/sesi", "/sesi/42"), paths)
        } finally { client.close() }
    }

    @Test fun postMengirimJsonDanMenggunakanIdDariServer() = runTest {
        val client = buatClient(MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("/sesi", request.url.encodedPath)
            val body = Json.parseToJsonElement((request.body as TextContent).text).jsonObject
            assertEquals("IF25-22017", body["mata_kuliah_kode"]?.jsonPrimitive?.content)
            assertEquals("Diskusi REST", body["judul"]?.jsonPrimitive?.content)
            assertFalse("id" in body)
            respond(respons, HttpStatusCode.Created, headers)
        })
        try {
            val hasil = SesiApi(client, "https://uji.example").kirim(SesiBelajarBaruDto(
                "Diskusi REST", "IF25-22017", "PAM", waktuMulai = "2026-12-05T19:30"))
            assertEquals(42, hasil.id)
        } finally { client.close() }
    }

    @Test fun http500TidakDianggapBerhasil() = runTest {
        val client = buatClient(MockEngine { respond("{}", HttpStatusCode.InternalServerError, headers) })
        try { assertFailsWith<ServerResponseException> { SesiApi(client).semua() } }
        finally { client.close() }
    }

    @Test fun jsonRusakDitolak() = runTest {
        val client = buatClient(MockEngine { respond("{bukan-json", HttpStatusCode.OK, headers) })
        try { assertFails { SesiApi(client).semua() } }
        finally { client.close() }
    }
}
