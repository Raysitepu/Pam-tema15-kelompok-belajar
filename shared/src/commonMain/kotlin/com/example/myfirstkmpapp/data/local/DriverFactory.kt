package com.example.myfirstkmpapp.data.local

import app.cash.sqldelight.db.SqlDriver

/** Kontrak driver tanpa tipe platform di commonMain. Pemanggil bertanggung jawab menutup driver. */
expect class DriverFactory {
    fun buatDriver(): SqlDriver
}
