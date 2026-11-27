package com.example.tripmate.ui.screens.activities

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripmate.ui.components.DatePickerModal
import com.example.tripmate.ui.components.TripMateTopBar
import com.example.tripmate.util.formatDate
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditActivityScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddEditActivityViewModel = viewModel(
        factory = AddEditActivityViewModel.Factory
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var tripMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TripMateTopBar(
                title = if (state.isEditing) "Edit Activity" else "Add Activity",
                onBack = onBack
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // Choose Trip
            ExposedDropdownMenuBox(
                expanded = tripMenuExpanded,
                onExpandedChange = {
                    tripMenuExpanded = !tripMenuExpanded
                }
            ) {

                OutlinedTextField(
                    value = state.trips.firstOrNull {
                        it.id == state.selectedTripId
                    }?.name ?: "",

                    onValueChange = {},

                    readOnly = true,

                    label = {
                        Text("Choose Trip")
                    },

                    placeholder = {
                        Text("Select your trip")
                    },

                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = tripMenuExpanded
                        )
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),

                    isError = state.tripError != null,

                    supportingText = {
                        state.tripError?.let {
                            Text(it)
                        }
                    }
                )

                ExposedDropdownMenu(
                    expanded = tripMenuExpanded,
                    onDismissRequest = {
                        tripMenuExpanded = false
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        state.trips.forEach { trip ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = trip.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },

                                onClick = {
                                    viewModel.updateTrip(trip.id)
                                    tripMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Activity Title
            OutlinedTextField(
                value = state.title,
                onValueChange = viewModel::updateTitle,
                label = {
                    Text("Activity Title")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.titleError != null,
                supportingText = {
                    state.titleError?.let {
                        Text(it)
                    }
                }
            )


// Activity Date
            OutlinedTextField(
                value = state.date.formatDate(),
                onValueChange = {},
                readOnly = true,
                label = {
                    Text("Activity Date")
                },
                placeholder = {
                    Text("Choose a date")
                },
                trailingIcon = {
                    IconButton(
                        onClick = {
                            showDatePicker = true
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = "Choose date"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

// Activity Time
            OutlinedTextField(
                value = state.time,
                onValueChange = viewModel::updateTime,
                label = {
                    Text("Activity Time")
                },
                placeholder = {
                    Text("e.g. 10:30 AM")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.timeError != null,
                supportingText = {
                    state.timeError?.let {
                        Text(it)
                    }
                }
            )



            // Estimated Cost
            OutlinedTextField(
                value = state.estimatedCost,
                onValueChange = viewModel::updateCost,
                label = {
                    Text("Estimated Cost (RM)")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                isError = state.costError != null,
                supportingText = {
                    state.costError?.let {
                        Text(it)
                    }
                }
            )

            // Notes
            OutlinedTextField(
                value = state.notes,
                onValueChange = viewModel::updateNotes,
                label = {
                    Text("Notes (Optional)")
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Save Activity
            Button(
                onClick = {
                    viewModel.save(onSaved)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading && state.trips.isNotEmpty()
            ) {
                Text(
                    if (state.isEditing) {
                        "Save Changes"
                    } else {
                        "Add Activity"
                    }
                )
            }

            // No trips available
            if (state.trips.isEmpty() && !state.isLoading) {
                Text(
                    text = "Please create a trip before adding an activity.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }


    // Calendar Popup
    if (showDatePicker) {
        DatePickerModal(
            initial = state.date,
            onPick = { selectedDate ->
                viewModel.updateDate(selectedDate)
            },
            onDismiss = {
                showDatePicker = false
            }
        )
    }
}