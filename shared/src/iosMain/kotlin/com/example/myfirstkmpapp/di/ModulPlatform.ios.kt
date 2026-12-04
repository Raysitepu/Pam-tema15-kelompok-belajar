package com.example.myfirstkmpapp.di

import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.platform.Pemberitahu
import com.example.myfirstkmpapp.platform.PemberitahuIos
import org.koin.core.module.Module
import org.koin.dsl.module

fun modulPlatformIos(
    pemberitahu: Pemberitahu = PemberitahuIos(),
    kunciGemini: String = "",
): Module = module {
    single { DriverFactory() }
    single<Pemberitahu> { pemberitahu }
    if (kunciGemini.isNotBlank()) {
        single { KonfigurasiKunciGemini(kunciGemini) }
    }
}