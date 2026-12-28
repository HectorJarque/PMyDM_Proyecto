package com.example.fbcv

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.fbcv.ui.theme.FbcvTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Iconos blancos en la barra de estado: debajo siempre hay azul.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        requestLocalNetworkAccess()
        setContent {
            FbcvTheme {
                FbcvApp()
            }
        }
    }

    // Solo en debug, donde el servidor está en el PC: desde Android 17 hay que pedirlo.
    private fun requestLocalNetworkAccess() {
        if (BuildConfig.DEBUG && Build.VERSION.SDK_INT >= 37) {
            requestPermissions(arrayOf("android.permission.ACCESS_LOCAL_NETWORK"), 0)
        }
    }
}