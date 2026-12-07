package com.faiz.ternakku.ui.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object HewanDetail : Screen("hewan_detail/{id}")
    data object HewanForm : Screen("hewan_form")
    data object HewanFormEdit : Screen("hewan_form/{id}")

    companion object {
        const val RootRoute = "ternakku_root"

        fun hewanDetail(id: Int): String = "hewan_detail/$id"
        fun hewanFormEdit(id: Int): String = "hewan_form/$id"
    }
}
