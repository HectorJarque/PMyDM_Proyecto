package com.example.fbcv

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fbcv.navigation.AppNavHost
import com.example.fbcv.navigation.Routes
import com.example.fbcv.navigation.goTo
import com.example.fbcv.ui.components.FbcvBottomBar
import com.example.fbcv.ui.components.FbcvTopBar
import com.example.fbcv.ui.theme.FbcvBlue

@Composable
fun FbcvApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBars = currentRoute != Routes.SPLASH && currentRoute != Routes.LOGIN

    Scaffold(
        topBar = {
            if (showBars) {
                FbcvTopBar(
                    canGoBack = currentRoute != Routes.HOME,
                    onBack = { navController.popBackStack() },
                    onHome = { navController.goTo(Routes.HOME) }
                )
            } else {
                // Sin barra, la zona del reloj sigue siendo azul (sus iconos son blancos).
                Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(FbcvBlue))
            }
        },
        bottomBar = {
            if (showBars) {
                FbcvBottomBar(
                    currentRoute = currentRoute,
                    onItemClick = { navController.goTo(it) }
                )
            }
        }
    ) { padding ->
        AppNavHost(navController = navController, modifier = Modifier.padding(padding))
    }
}
