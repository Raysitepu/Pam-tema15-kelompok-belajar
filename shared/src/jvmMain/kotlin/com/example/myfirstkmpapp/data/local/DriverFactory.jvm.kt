package com.example.myfirstkmpapp.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase

actual class DriverFactory(private val url: String = "jdbc:sqlite:kelompok_belajar.db") {
    actual fun buatDriver(): SqlDriver = JdbcSqliteDriver(
        url = url,
        schema = KelompokBelajarDatabase.Schema,
    )
}
