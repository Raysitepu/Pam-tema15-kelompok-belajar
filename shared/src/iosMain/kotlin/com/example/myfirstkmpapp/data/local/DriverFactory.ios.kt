package com.example.myfirstkmpapp.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase

actual class DriverFactory {
    actual fun buatDriver(): SqlDriver = NativeSqliteDriver(
        KelompokBelajarDatabase.Schema, "kelompok_belajar.db",
    )
}
