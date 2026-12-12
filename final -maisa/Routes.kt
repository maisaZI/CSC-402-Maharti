package com.example.maharti.navigation

sealed class ScreenRoute(val route: String) {
    object Login : ScreenRoute("login")
    object Search : ScreenRoute("search")
    object Filters : ScreenRoute("filters")
    object ForgotPassword : ScreenRoute("forgot_password")
}