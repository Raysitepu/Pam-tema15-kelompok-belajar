package com.example.myfirstkmpapp

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase
import java.nio.file.Files
import kotlin.test.*

class DriverFactoryTest {
    @Test fun skemaMemoriMendukungUpsertCariHapusDanDrafTunggal() {
        val driver = DriverFactory(JdbcSqliteDriver.IN_MEMORY).buatDriver()
        try {
            val db = KelompokBelajarDatabase(driver)
            val sesi = db.sesiBelajarQueries
            sesi.simpan(1, "Awal", "IF25-22017", "PAM", 3, "2026-12-05T19:30", null, "Berlangsung", "Lab IF", null)
            sesi.simpan(1, "Diubah", "IF25-22017", "PAM", 3, "2026-12-05T19:30", null, "Selesai", null, "Tuntas")
            assertEquals(1, sesi.semua().executeAsList().size)
            assertEquals("Diubah", sesi.cariById(1).executeAsOne().judul)
            assertEquals("Tuntas", sesi.cariById(1).executeAsOne().catatan)
            assertNull(sesi.cariById(99).executeAsOneOrNull())
            val draf = db.drafSesiQueries
            draf.simpan("Judul awal", "IF25-22017", "2026-12-05T19:30", false, "Lab")
            draf.simpan("Draf diperbarui", "IF25-22017", "2026-12-06T19:30", true, "https://meet.example")
            assertEquals("Draf diperbarui", draf.ambil().executeAsOne().judul)
            assertTrue(draf.ambil().executeAsOne().is_online)
            draf.hapus(); sesi.hapusSemua()
            assertNull(draf.ambil().executeAsOneOrNull())
            assertTrue(sesi.semua().executeAsList().isEmpty())
        } finally { driver.close() }
    }

    @Test fun membukaUlangDatabaseTidakMenghapusDrafAtauMengulangCreate() {
        val directory = Files.createTempDirectory("kelompok15-driver-")
        val file = directory.resolve("sesi.db")
        try {
            val factory = DriverFactory("jdbc:sqlite:${file.toAbsolutePath()}")
            factory.buatDriver().let { driver ->
                try { KelompokBelajarDatabase(driver).drafSesiQueries.simpan("Tetap tersimpan", "IF25-22017", "2026-12-05T19:30", false, "Lab") }
                finally { driver.close() }
            }
            factory.buatDriver().let { driver ->
                try { assertEquals("Tetap tersimpan", KelompokBelajarDatabase(driver).drafSesiQueries.ambil().executeAsOne().judul) }
                finally { driver.close() }
            }
        } finally {
            Files.deleteIfExists(file)
            Files.deleteIfExists(directory)
        }
    }
}
