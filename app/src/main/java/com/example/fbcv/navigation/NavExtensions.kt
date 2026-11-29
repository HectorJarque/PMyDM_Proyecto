package com.example.fbcv.navigation

import androidx.navigation.NavHostController

fun NavHostController.goTo(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME)
        launchSingleTop = true
    }
}
