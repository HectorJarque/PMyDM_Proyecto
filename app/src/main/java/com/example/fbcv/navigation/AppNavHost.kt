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
import com.example.fbcv.ui.screens.clubs.ClubScreen
import com.example.fbcv.ui.screens.clubs.ClubSearchScreen
import com.example.fbcv.ui.screens.competitions.CompetitionsScreen
import com.example.fbcv.ui.screens.competitions.StandingsScreen
import com.example.fbcv.ui.screens.live.LiveScreen
import com.example.fbcv.ui.screens.live.MatchScreen
import com.example.fbcv.ui.screens.profile.ProfileScreen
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
            LoginScreen(onSuccess = { user ->
                scope.launch {
                    session.saveSession(user)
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
        composable(Routes.CLUBS) {
            ClubSearchScreen(onClub = { navController.navigate(Routes.club(it)) })
        }
        composable(Routes.CLUB_DETAIL) { entry ->
            ClubScreen(
                clubId = entry.arguments?.getString(Routes.CLUB_ID).orEmpty(),
                onMatch = { navController.navigate(Routes.match(it)) },
                onCompetition = { navController.navigate(Routes.standings(it)) }
            )
        }
        composable(Routes.COMPETITIONS) {
            CompetitionsScreen(onCompetition = { navController.navigate(Routes.standings(it)) })
        }
        composable(Routes.STANDINGS) { entry ->
            StandingsScreen(competitionId = entry.arguments?.getString(Routes.ID).orEmpty())
        }
        composable(Routes.LIVE) {
            LiveScreen(onMatch = { navController.navigate(Routes.match(it)) })
        }
        composable(Routes.MATCH) { entry ->
            MatchScreen(matchId = entry.arguments?.getString(Routes.ID).orEmpty())
        }
        composable(Routes.PROFILE) { ProfileScreen() }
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
