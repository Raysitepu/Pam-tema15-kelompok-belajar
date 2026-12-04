package com.example.myfirstkmpapp.di

import android.content.Context
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.platform.Pemberitahu
import org.koin.core.module.Module
import org.koin.dsl.module

fun modulPlatformAndroid(
    context: Context,
    pemberitahu: Pemberitahu,
    kunciGemini: String = "",
): Module = module {
    single { DriverFactory(context.applicationContext) }
    single<Pemberitahu> { pemberitahu }
    if (kunciGemini.isNotBlank()) {
        single { KonfigurasiKunciGemini(kunciGemini) }
    }
}