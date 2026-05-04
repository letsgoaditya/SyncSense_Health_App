package com.learning.syncsense

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.learning.syncsense.navigation.Screens
import com.learning.syncsense.screens.homescreen.HomeScreen
import com.learning.syncsense.screens.insightscreen.InsightsScreen
import com.learning.syncsense.screens.trackscreen.TrackScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = Screens.Home.route
            ) {
                composable(Screens.Home.route) {
                    HomeScreen( navController)
                }
                composable(Screens.Track.route) {
                    TrackScreen( navController)
                }
                composable(Screens.Insights.route) {
                    InsightsScreen( navController)
                }
            }

        }
    }
}