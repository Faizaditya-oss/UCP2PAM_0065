package com.faiz.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")

    companion object {
        const val RootRoute = "ternakku_root"
    }
}
