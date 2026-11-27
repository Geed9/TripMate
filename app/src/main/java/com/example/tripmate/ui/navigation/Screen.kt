package com.example.tripmate.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object TripManager : Screen("trip_manager")
    data object BudgetStats : Screen("budget_stats")
    data object Itinerary : Screen("itinerary")

    data object AddEditActivity : Screen("add_edit_activity?activityId={activityId}") {
        fun createRoute(activityId: Int = -1) = "add_edit_activity?activityId=$activityId"
    }

    data object ActivityDetail : Screen("activity_detail/{activityId}") {
        fun createRoute(activityId: Int) = "activity_detail/$activityId"
    }
}
