package com.example.tripmate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tripmate.ui.components.TripMateBottomBar
import com.example.tripmate.ui.components.bottomBarRoutes
import com.example.tripmate.ui.navigation.TripMateNavGraph
import com.example.tripmate.ui.navigation.navigateToTab
import com.example.tripmate.ui.theme.TripMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { TripMateTheme { TripMateRoot() } }
    }
}

@Composable
private fun TripMateRoot() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val entry by navController.currentBackStackEntryAsState()
            val route = entry?.destination?.route
            if (route in bottomBarRoutes) {
                TripMateBottomBar(route) { navController.navigateToTab(it) }
            }
        },
        contentWindowInsets = WindowInsets.navigationBars,
    ) { padding ->
        TripMateNavGraph(navController, Modifier.padding(padding).consumeWindowInsets(padding))
    }
}
