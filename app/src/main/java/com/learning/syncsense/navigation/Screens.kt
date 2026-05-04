package com.learning.syncsense.navigation

sealed class Screens(val route: String) {
    object Home : Screens("Home")
    object Insights : Screens("Insights")
    object Track : Screens("Track")
}