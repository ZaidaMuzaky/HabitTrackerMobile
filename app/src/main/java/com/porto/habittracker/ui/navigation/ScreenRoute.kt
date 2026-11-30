package com.porto.habittracker.ui.navigation

sealed class ScreenRoute(val route: String) {
    object Home : ScreenRoute("home")
    object Calendar : ScreenRoute("calendar")
    object Statistics : ScreenRoute("statistics")
    object Form : ScreenRoute("form?habitId={habitId}") {
        fun createRoute(habitId: Long? = null): String {
            return if (habitId != null) "form?habitId=$habitId" else "form"
        }
    }
    object Detail : ScreenRoute("detail/{habitId}") {
        fun createRoute(habitId: Long): String {
            return "detail/$habitId"
        }
    }
}
