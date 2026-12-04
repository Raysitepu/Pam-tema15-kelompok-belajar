package com.example.myfirstkmpapp

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.example.myfirstkmpapp.di.modulPlatformDesktop
import com.example.myfirstkmpapp.platform.PemberitahuDesktop

fun main() = application {
    val windowState = rememberWindowState(width = 800.dp, height = 950.dp)
    Window(
        onCloseRequest = ::exitApplication,
        state = windowState,
        title = "PAM - Tema 15 Kelompok Belajar",
    ) {
        val pemberitahu = remember { PemberitahuDesktop() }
        val modulPlatform = remember(pemberitahu) {
            modulPlatformDesktop(pemberitahu = pemberitahu)
        }
        DisposableEffect(pemberitahu) {
            onDispose { pemberitahu.tutup() }
        }
        App(modulTambahan = listOf(modulPlatform))
    }
}