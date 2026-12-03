package com.example.myfirstkmpapp

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController
import com.example.myfirstkmpapp.data.local.DriverFactory

fun MainViewController() = ComposeUIViewController {
    val driverFactory = remember { DriverFactory() }
    App(driverFactory = driverFactory)
}