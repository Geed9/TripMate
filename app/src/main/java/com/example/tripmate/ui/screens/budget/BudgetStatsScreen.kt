package com.example.tripmate.ui.screens.budget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripmate.ui.components.DatePickerModal
import com.example.tripmate.ui.components.TripTagBadge
import com.example.tripmate.util.formatDate
import com.example.tripmate.util.money

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetStatsScreen(
    viewModel: BudgetStatsViewModel = viewModel(
        factory = BudgetStatsViewModel.Factory
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val totalBudget = state.trips.sumOf { it.totalBudget }
    val totalPlanned = state.activities.sumOf { it.estimatedCost }
    val remaining = totalBudget - totalPlanned

    // Filter selections
    var selectedTripId by remember { mutableStateOf<Int?>(null) }
    var fromDate by remember { mutableStateOf<Long?>(null) }
    var toDate by remember { mutableStateOf<Long?>(null) }

    // Applied filters
    var appliedTripId by remember { mutableStateOf<Int?>(null) }
    var appliedFromDate by remember { mutableStateOf<Long?>(null) }
    var appliedToDate by remember { mutableStateOf<Long?>(null) }

    var tripMenuExpanded by remember { mutableStateOf(false) }
    var showFromDatePicker by remember { mutableStateOf(false) }
    var showToDatePicker by remember { mutableStateOf(false) }
    var dateError by remember { mutableStateOf<String?>(null) }

    // Filter activities using the applied selections
    val filteredActivities = state.activities.filter { activity ->
        val matchesTrip =
            appliedTripId == null || activity.tripId == appliedTripId

        val matchesFromDate =
            appliedFromDate == null || activity.date >= appliedFromDate!!

        val endOfToDate = appliedToDate?.plus(86_400_000L - 1)

        val matchesToDate =
            endOfToDate == null || activity.date <= endOfToDate

        matchesTrip && matchesFromDate && matchesToDate
    }.sortedBy { it.date }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget & Stats") }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Overall Budget
            item {
                Text(
                    "Overall Budget",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        title = "Total Budget",
                        amount = totalBudget,
                        modifier = Modifier.weight(1f)
                    )

                    SummaryCard(
                        title = "Planned Costs",
                        amount = totalPlanned,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (remaining >= 0)
                            MaterialTheme.colorScheme.secondaryContainer
                        else
                            MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Budget Remaining",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            remaining.money(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )

                        if (remaining < 0) {
                            Text("Your planned costs exceed the total budget.")
                        }
                    }
                }
            }

            // Spending per Trip
            item {
                Text(
                    "Spending per Trip",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            if (state.trips.isEmpty()) {
                item {
                    Text("No trips available yet.")
                }
            } else {
                items(
                    items = state.trips,
                    key = { "trip_${it.id}" }
                ) { trip ->

                    val tripActivities = state.activities.filter {
                        it.tripId == trip.id
                    }

                    val planned = tripActivities.sumOf {
                        it.estimatedCost
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TripTagBadge(trip)

                            Text(
                                trip.destination,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Budget: ${trip.totalBudget.money()}")
                            Text("Planned costs: ${planned.money()}")

                            Text(
                                "Remaining: ${(trip.totalBudget - planned).money()}",
                                color = if (trip.totalBudget - planned >= 0)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Filter Activities
            item {
                Text(
                    "Filter Activities",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        // Trip filter
                        Text(
                            "Select Trip",
                            style = MaterialTheme.typography.labelLarge
                        )

                        ExposedDropdownMenuBox(
                            expanded = tripMenuExpanded,
                            onExpandedChange = {
                                tripMenuExpanded = !tripMenuExpanded
                            }
                        ) {
                            val selectedTripName =
                                state.trips.firstOrNull {
                                    it.id == selectedTripId
                                }?.name ?: "All Trips"

                            OutlinedTextField(
                                value = selectedTripName,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(
                                        expanded = tripMenuExpanded
                                    )
                                },
                                colors = ExposedDropdownMenuDefaults.textFieldColors()
                            )

                            ExposedDropdownMenu(
                                expanded = tripMenuExpanded,
                                onDismissRequest = {
                                    tripMenuExpanded = false
                                }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All Trips") },
                                    onClick = {
                                        selectedTripId = null
                                        tripMenuExpanded = false
                                    }
                                )

                                state.trips.forEach { trip ->
                                    DropdownMenuItem(
                                        text = { Text(trip.name) },
                                        onClick = {
                                            selectedTripId = trip.id
                                            tripMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        // From Date
                        Text(
                            "From Date",
                            style = MaterialTheme.typography.labelLarge
                        )

                        OutlinedTextField(
                            value = fromDate?.formatDate() ?: "",
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { Text("Select start date") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        showFromDatePicker = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.CalendarMonth,
                                        contentDescription = "Select start date"
                                    )
                                }
                            }
                        )

                        // To Date
                        Text(
                            "To Date",
                            style = MaterialTheme.typography.labelLarge
                        )

                        OutlinedTextField(
                            value = toDate?.formatDate() ?: "",
                            onValueChange = {},
                            readOnly = true,
                            placeholder = { Text("Select end date") },
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        showToDatePicker = true
                                    }
                                ) {
                                    Icon(
                                        Icons.Filled.CalendarMonth,
                                        contentDescription = "Select end date"
                                    )
                                }
                            }
                        )

                        if (dateError != null) {
                            Text(
                                dateError!!,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        // Search button
                        Button(
                            onClick = {
                                if (
                                    fromDate != null &&
                                    toDate != null &&
                                    fromDate!! > toDate!!
                                ) {
                                    dateError = "From Date cannot be after To Date."
                                } else {
                                    appliedTripId = selectedTripId
                                    appliedFromDate = fromDate
                                    appliedToDate = toDate
                                    dateError = null
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Search Activities")
                        }

                        // Clear filters
                        TextButton(
                            onClick = {
                                selectedTripId = null
                                fromDate = null
                                toDate = null

                                appliedTripId = null
                                appliedFromDate = null
                                appliedToDate = null

                                dateError = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Clear Filters")
                        }
                    }
                }
            }

            // Filtered Activities
            item {
                Text(
                    "Filtered Activities",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    "${filteredActivities.size} activities found",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (filteredActivities.isEmpty()) {
                item {
                    Text(
                        "No activities found for the selected filters.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(
                    items = filteredActivities,
                    key = { "activity_${it.id}" }
                ) { activity ->

                    val tripName = state.trips.firstOrNull {
                        it.id == activity.tripId
                    }?.name ?: "Unknown trip"

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                activity.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                tripName,
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            Text(
                                "${activity.date.formatDate()} • ${activity.time}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Text(
                                "Estimated cost: ${activity.estimatedCost.money()}",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // From Date Picker
    if (showFromDatePicker) {
        DatePickerModal(
            initial = fromDate,
            onPick = { selectedDate ->
                fromDate = selectedDate
                dateError = null
            },
            onDismiss = {
                showFromDatePicker = false
            }
        )
    }

    // To Date Picker
    if (showToDatePicker) {
        DatePickerModal(
            initial = toDate,
            onPick = { selectedDate ->
                toDate = selectedDate
                dateError = null
            },
            onDismiss = {
                showToDatePicker = false
            }
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    amount: Double,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                amount.money(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}