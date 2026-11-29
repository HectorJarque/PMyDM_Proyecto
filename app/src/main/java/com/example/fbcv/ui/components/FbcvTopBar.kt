package com.example.fbcv.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.fbcv.ui.theme.FbcvBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FbcvTopBar(canGoBack: Boolean, onBack: () -> Unit, onHome: () -> Unit) {
    CenterAlignedTopAppBar(
        title = { Text("FBCV", color = Color.White) },
        navigationIcon = {
            if (canGoBack) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White)
                }
            }
        },
        actions = {
            IconButton(onClick = onHome) {
                Icon(Icons.Default.Home, "Inicio", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = FbcvBlue)
    )
}
