package com.example.fbcv.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.fbcv.data.SessionManager
import com.example.fbcv.ui.screens.PlaceholderScreen
import com.example.fbcv.ui.screens.home.HomeScreen
import com.example.fbcv.ui.screens.login.LoginScreen
import com.example.fbcv.ui.screens.menu.MenuScreen
import com.example.fbcv.ui.screens.splash.SplashScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun AppNavHost(navController: NavHostController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val session = remember { SessionManager(context.applicationContext) }
    val scope = rememberCoroutineScope()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(onFinished = {
                scope.launch {
                    val logged = session.isLoggedIn.first()
                    val destination = if (logged) Routes.HOME else Routes.LOGIN
                    navController.navigate(destination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            })
        }
        composable(Routes.LOGIN) {
            LoginScreen(onSuccess = { name ->
                scope.launch {
                    session.saveSession(name)
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            })
        }
        composable(Routes.HOME) {
            HomeScreen(
                onProfile = { navController.navigate(Routes.PROFILE) },
                onClubs = { navController.navigate(Routes.CLUBS) },
                onCompetitions = { navController.navigate(Routes.COMPETITIONS) },
                onLive = { navController.navigate(Routes.LIVE) }
            )
        }
        composable(Routes.CLUBS) { PlaceholderScreen("Clubes") }
        composable(Routes.COMPETITIONS) { PlaceholderScreen("Competiciones") }
        composable(Routes.LIVE) { PlaceholderScreen("Partidos en directo") }
        composable(Routes.PROFILE) { PlaceholderScreen("Perfil del jugador") }
        composable(Routes.FAVORITES) { PlaceholderScreen("Favoritos") }
        composable(Routes.NOTIFICATIONS) { PlaceholderScreen("Notificaciones") }
        composable(Routes.MENU) {
            MenuScreen(onLogout = {
                scope.launch {
                    session.clearSession()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            })
        }
    }
}
