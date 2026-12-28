package com.example.fbcv.navigation

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val HOME = "home"
    const val CLUBS = "clubs"

    const val CLUB_ID = "clubId"
    const val CLUB_DETAIL = "clubs/{$CLUB_ID}"
    fun club(id: String) = "clubs/$id"

    const val ID = "id"
    const val STANDINGS = "competitions/{$ID}"
    fun standings(id: String) = "competitions/$id"
    const val MATCH = "matches/{$ID}"
    fun match(id: String) = "matches/$id"

    const val COMPETITIONS = "competitions"
    const val LIVE = "live"
    const val PROFILE = "profile"
    const val FAVORITES = "favorites"
    const val NOTIFICATIONS = "notifications"
    const val MENU = "menu"
}
