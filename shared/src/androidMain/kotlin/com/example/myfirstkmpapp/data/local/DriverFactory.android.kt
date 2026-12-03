package com.example.myfirstkmpapp.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.myfirstkmpapp.data.local.db.KelompokBelajarDatabase

actual class DriverFactory(context: Context) {
    private val appContext = context.applicationContext
    actual fun buatDriver(): SqlDriver = AndroidSqliteDriver(
        KelompokBelajarDatabase.Schema, appContext, "kelompok_belajar.db",
    )
}
