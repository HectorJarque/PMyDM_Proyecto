package com.example.fbcv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// La app original es siempre clara y con los colores de la federación: ni modo oscuro
// ni colores del fondo de pantalla.
private val FbcvColorScheme = lightColorScheme(
    primary = FbcvBlue,
    onPrimary = Color.White,
    secondary = FbcvOrange,
    onSecondary = Color.White,
    secondaryContainer = FbcvGrey,
    onSecondaryContainer = FbcvBlue,
    background = Color.White,
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = FbcvGrey
)

@Composable
fun FbcvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FbcvColorScheme, typography = Typography, content = content)
}
