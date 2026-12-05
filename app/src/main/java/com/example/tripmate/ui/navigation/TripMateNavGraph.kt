package com.example.tripmate.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.tripmate.ui.screens.activities.AddEditActivityScreen
import com.example.tripmate.ui.screens.budget.BudgetStatsScreen
import com.example.tripmate.ui.screens.detail.ActivityDetailScreen
import com.example.tripmate.ui.screens.home.HomeScreen
import com.example.tripmate.ui.screens.itinerary.ItineraryScreen
import com.example.tripmate.ui.screens.trips.TripManagerScreen

fun NavController.navigateToTab(screen: Screen) = navigate(screen.route) {
    popUpTo(graph.findStartDestination().id) {
        saveState = true
    }
    launchSingleTop = true
    restoreState = true
}

@Composable
fun TripMateNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {

        // Home
        composable(Screen.Home.route) {
            HomeScreen(
                onAddTrip = {
                    navController.navigateToTab(Screen.TripManager)
                },
                onViewItinerary = {
                    navController.navigateToTab(Screen.Itinerary)
                }
            )
        }

        // Trip Manager
        composable(Screen.TripManager.route) {
            TripManagerScreen()
        }

        // Add / Edit Activity
        composable(
            route = Screen.AddEditActivity.route,
            arguments = listOf(
                navArgument("activityId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->

            AddEditActivityScreen(
                onBack = {
                    navController.popBackStack()
                },
                onSaved = {
                    val id = entry.arguments?.getInt("activityId") ?: -1

                    val message = if (id == -1) {
                        "Activity added successfully"
                    } else {
                        "Activity updated successfully"
                    }

                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("message", message)

                    navController.popBackStack()
                }
            )
        }

        // Budget & Stats
        composable(Screen.BudgetStats.route) {
            BudgetStatsScreen()
        }

        // Itinerary
        composable(Screen.Itinerary.route) { entry ->

            val message by entry.savedStateHandle
                .getStateFlow<String?>("message", null)
                .collectAsStateWithLifecycle()

            ItineraryScreen(
                onActivityClick = { activityId ->
                    navController.navigate(
                        Screen.ActivityDetail.createRoute(activityId)
                    )
                },

                onAddActivity = {
                    navController.navigate(
                        Screen.AddEditActivity.createRoute()
                    )
                },

                message = message,

                onMessageShown = {
                    entry.savedStateHandle["message"] = null
                }
            )
        }

        // Activity Details
        composable(
            route = Screen.ActivityDetail.route,
            arguments = listOf(
                navArgument("activityId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val message by entry.savedStateHandle
                .getStateFlow<String?>("message", null)
                .collectAsStateWithLifecycle()

            ActivityDetailScreen(
                onBack = {
                    navController.popBackStack()
                },
                message = message,
                onMessageShown = {
                    entry.savedStateHandle["message"] = null
                },

                onEdit = { activityId ->
                    navController.navigate(
                        Screen.AddEditActivity.createRoute(activityId)
                    )
                },

                onDeleted = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("message", "Activity deleted")

                    navController.popBackStack()
                }
            )
        }
    }
}