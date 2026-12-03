package com.example.myfirstkmpapp

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.example.myfirstkmpapp.data.local.DriverFactory
import com.example.myfirstkmpapp.platform.PemberitahuIos

fun MainViewController() = ComposeUIViewController {
    val driverFactory = remember { DriverFactory() }
    val pemberitahu = remember { PemberitahuIos() }
    App(
        pemberitahu = pemberitahu,
        driverFactory = driverFactory,
    )
}