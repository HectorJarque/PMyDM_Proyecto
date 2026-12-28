package com.example.fbcv.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import com.example.fbcv.R
import com.example.fbcv.navigation.Routes
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvOrange

private class BottomItem(val route: String, val label: String, val icon: @Composable () -> Painter)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Inicio") { painterResource(R.drawable.ic_ball) },
    BottomItem(Routes.PROFILE, "Ficha") { painterResource(R.drawable.ic_card) },
    BottomItem(Routes.FAVORITES, "Favoritos") { rememberVectorPainter(Icons.Default.Star) },
    BottomItem(Routes.NOTIFICATIONS, "Avisos") { rememberVectorPainter(Icons.Default.Notifications) },
    BottomItem(Routes.MENU, "Menu") { rememberVectorPainter(Icons.Default.Menu) }
)

@Composable
fun FbcvBottomBar(currentRoute: String?, onItemClick: (String) -> Unit) {
    // El balón queda marcado en el inicio y en todo lo que cuelga de él.
    val selected = bottomItems.firstOrNull { it.route == currentRoute }?.route ?: Routes.HOME
    NavigationBar(containerColor = FbcvBlue) {
        bottomItems.forEach { item ->
            NavigationBarItem(
                selected = selected == item.route,
                onClick = { onItemClick(item.route) },
                icon = { Icon(item.icon(), contentDescription = item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FbcvOrange,
                    unselectedIconColor = Color.White,
                    indicatorColor = FbcvBlue
                )
            )
        }
    }
}
