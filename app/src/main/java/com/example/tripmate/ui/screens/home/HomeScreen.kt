package com.example.tripmate.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripmate.ui.components.SummaryStatCard
import com.example.tripmate.ui.components.TripMateTopBar
import com.example.tripmate.ui.components.TripTagBadge
import com.example.tripmate.util.formatDate
import com.example.tripmate.util.money

@Composable
fun HomeScreen(
    onAddTrip: () -> Unit,
    onViewItinerary: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { TripMateTopBar("TripMate") }) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryStatCard(
                        title = "Next trip",
                        value = state.daysUntilNextTrip?.toString() ?: "-",
                        subtitle = "days to go",
                        icon = Icons.Filled.Flight,
                        modifier = Modifier.weight(1f),
                    )
                    SummaryStatCard(
                        title = "Activities",
                        value = state.totalActivities.toString(),
                        subtitle = "planned",
                        icon = Icons.Filled.Event,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item { BudgetCard(state.budgetUsed, state.budgetTotal) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = onAddTrip, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Add, null)
                        Text(" Add trip")
                    }
                    OutlinedButton(onClick = onViewItinerary, modifier = Modifier.weight(1f)) {
                        Text("Itinerary")
                    }
                }
            }
            item { Text("Your trips", style = MaterialTheme.typography.titleMedium) }
            if (state.trips.isEmpty()) item { Text("No trips yet. Tap Add trip to create one.") }
            items(state.trips, key = { it.trip.id }) { TripCard(it, onViewItinerary) }
        }
    }
}

@Composable
private fun BudgetCard(used: Double, total: Double) {
    val progress = if (total > 0) (used / total).toFloat().coerceIn(0f, 1f) else 0f
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Budget used", style = MaterialTheme.typography.labelLarge)
            Text("${used.money()} of ${total.money()}", style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun TripCard(item: TripSummary, onViewItinerary: () -> Unit) {
    val trip = item.trip
    val next = item.nextActivity
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            TripTagBadge(trip)
            Text(trip.destination, style = MaterialTheme.typography.titleMedium)
            Text("Starts ${trip.startDate.formatDate()}", style = MaterialTheme.typography.bodyMedium)
            Text(
                "Budget: ${item.spent.money()} / ${trip.totalBudget.money()}",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                if (next != null) "Next: ${next.title} (${next.date.formatDate()} ${next.time})"
                else "No upcoming activities",
                style = MaterialTheme.typography.bodySmall,
            )
            TextButton(onClick = onViewItinerary) { Text("View itinerary") }
        }
    }
}
