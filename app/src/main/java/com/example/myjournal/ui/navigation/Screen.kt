package com.example.myjournal.ui.navigation

sealed class Screen(val route: String, val title: String, val iconName: String) {
    object Home : Screen("home", "Home", "home")
    object Calendar : Screen("calendar", "Calendar", "calendar_month")
    object History : Screen("history", "History", "history")
    object Insights : Screen("insights", "Insights", "bar_chart")
    object Settings : Screen("settings", "Settings", "settings")
    object ProfileSettings : Screen("settings/profile", "Profile", "person")
    object SecuritySettings : Screen("settings/security", "Security", "shield")
    object DataManagementSettings : Screen("settings/data", "Data Management", "storage")
    object AboutSettings : Screen("settings/about", "About", "info")
    object Themes : Screen("themes", "Themes", "palette")
    object Editor : Screen("editor?entryId={entryId}", "Editor", "edit") {
        fun createRoute(entryId: Long = -1L) = "editor?entryId=$entryId"
    }

    companion object {
        val bottomNavItems = listOf(Home, Calendar, History, Insights, Settings)
    }
}
