package com.example.fbcv.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.fbcv.navigation.Routes
import com.example.fbcv.ui.theme.FbcvBlue
import com.example.fbcv.ui.theme.FbcvOrange

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Inicio", Icons.Default.Home),
    BottomItem(Routes.PROFILE, "Ficha", Icons.Default.Person),
    BottomItem(Routes.FAVORITES, "Favoritos", Icons.Default.Star),
    BottomItem(Routes.NOTIFICATIONS, "Avisos", Icons.Default.Notifications),
    BottomItem(Routes.MENU, "Menu", Icons.Default.Menu)
)

@Composable
fun FbcvBottomBar(currentRoute: String?, onItemClick: (String) -> Unit) {
    NavigationBar(containerColor = FbcvBlue) {
        bottomItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onItemClick(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = FbcvOrange,
                    unselectedIconColor = Color.White,
                    indicatorColor = FbcvBlue
                )
            )
        }
    }
}
