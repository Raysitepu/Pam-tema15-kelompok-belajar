package com.example.myfirstkmpapp

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.example.myfirstkmpapp.di.modulPlatformIos

fun MainViewController() = ComposeUIViewController {
    val modulPlatform = remember { modulPlatformIos() }
    App(modulTambahan = listOf(modulPlatform))
}