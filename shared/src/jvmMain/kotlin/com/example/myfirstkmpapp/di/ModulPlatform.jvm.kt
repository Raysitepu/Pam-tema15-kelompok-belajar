package com.example.myfirstkmpapp.di

import com.example.myfirstkmpapp.ai.bacaKunciGeminiEnv
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.PemberitahuDesktop
import org.koin.core.module.Module
import org.koin.dsl.module

fun modulPlatformDesktop(
    pemberitahu: Pemberitahu = PemberitahuDesktop(),
    kunciGemini: String = bacaKunciGeminiEnv(),
    dbUrl: String = "jdbc:sqlite:kelompok_belajar.db",
): Module = module {
    single { DriverFactory(dbUrl) }
    single<Pemberitahu> { pemberitahu }
    if (kunciGemini.isNotBlank()) {
        single { KonfigurasiKunciGemini(kunciGemini) }
    }
}