package com.example.myfirstkmpapp

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.example.myfirstkmpapp.di.modulPlatformAndroid
import com.example.myfirstkmpapp.platform.PemberitahuAndroid
import kotlinx.coroutines.CompletableDeferred

class MainActivity : ComponentActivity() {

    private var permintaanIzinMenunggu: CompletableDeferred<Boolean>? = null

    private val launcherIzinNotifikasi =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { diizinkan ->
            permintaanIzinMenunggu?.complete(diizinkan)
            permintaanIzinMenunggu = null
        }

    private val pemberitahu by lazy {
        PemberitahuAndroid(
            activity = this,
            mintaIzinLauncher = {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    true
                } else {
                    permintaanIzinMenunggu?.cancel()
                    val deferred = CompletableDeferred<Boolean>()
                    permintaanIzinMenunggu = deferred
                    launcherIzinNotifikasi.launch(Manifest.permission.POST_NOTIFICATIONS)
                    deferred.await()
                }
            },
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val modulPlatform = remember {
                modulPlatformAndroid(
                    context = applicationContext,
                    pemberitahu = pemberitahu,
                    kunciGemini = BuildConfig.GEMINI_API_KEY,
                )
            }
            App(modulTambahan = listOf(modulPlatform))
        }
    }

    override fun onResume() {
        super.onResume()
        pemberitahu.perbaruiStatus()
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}