package com.example.tripmate.ui.screens.itinerary

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripmate.ui.components.DatePickerModal
import com.example.tripmate.ui.components.TripMateTopBar
import com.example.tripmate.ui.components.TripTagBadge
import com.example.tripmate.util.formatDate
import com.example.tripmate.util.money
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon

private enum class DateField { From, To }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ItineraryScreen(
    onActivityClick: (Int) -> Unit,
    onAddActivity: () -> Unit,
    message: String?,
    onMessageShown: () -> Unit,
    viewModel: ItineraryViewModel = viewModel(factory = ItineraryViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var pickingDate by remember { mutableStateOf<DateField?>(null) }
    val filter = state.filter

    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        topBar = { TripMateTopBar("Itinerary") },

        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddActivity
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Add activity"
                )
            }
        },

        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = filter.tripId == null,
                            onClick = { viewModel.selectTrip(null) },
                            label = { Text("All trips") },
                        )
                        state.trips.forEach { trip ->
                            FilterChip(
                                selected = filter.tripId == trip.id,
                                onClick = { viewModel.selectTrip(trip.id) },
                                label = { Text(trip.name) },
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { pickingDate = DateField.From }) {
                            Text("From: ${filter.fromDate?.formatDate() ?: "Any"}")
                        }
                        OutlinedButton(onClick = { pickingDate = DateField.To }) {
                            Text("To: ${filter.toDate?.formatDate() ?: "Any"}")
                        }
                        if (filter.fromDate != null || filter.toDate != null) {
                            TextButton(onClick = viewModel::clearDates) { Text("Clear") }
                        }
                    }
                    val count = state.items.size
                    Text(if (count == 1) "1 activity" else "$count activities", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (state.items.isEmpty()) item { Text("No activities match the filters.") }
            items(state.items, key = { it.activity.id }) { ActivityCard(it, onActivityClick) }
        }
    }

    pickingDate?.let { field ->
        DatePickerModal(
            initial = if (field == DateField.From) filter.fromDate else filter.toDate,
            onPick = { if (field == DateField.From) viewModel.setFromDate(it) else viewModel.setToDate(it) },
            onDismiss = { pickingDate = null },
        )
    }
}

@Composable
private fun ActivityCard(item: ActivityItem, onClick: (Int) -> Unit) {
    val a = item.activity
    ElevatedCard(onClick = { onClick(a.id) }, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            item.trip?.let { TripTagBadge(it) }
            Text(a.title, style = MaterialTheme.typography.titleMedium)
            Text("${a.date.formatDate()} at ${a.time}", style = MaterialTheme.typography.bodyMedium)
            Text("Estimated cost: ${a.estimatedCost.money()}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
