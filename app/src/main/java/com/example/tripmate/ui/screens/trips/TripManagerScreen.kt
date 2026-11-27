package com.example.tripmate.ui.screens.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripmate.data.local.entity.Trip
import com.example.tripmate.ui.components.ConfirmDeleteDialog
import com.example.tripmate.ui.components.DatePickerModal
import com.example.tripmate.ui.components.TripMateTopBar
import com.example.tripmate.ui.components.TripTagBadge
import com.example.tripmate.ui.theme.TripColors
import com.example.tripmate.util.formatDate
import com.example.tripmate.util.money

@Composable
fun TripManagerScreen(viewModel: TripViewModel = viewModel(factory = TripViewModel.Factory)) {
    val trips by viewModel.trips.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var tripToDelete by remember { mutableStateOf<Trip?>(null) }

    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = { TripMateTopBar("Trips") },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::startAdd) { Icon(Icons.Filled.Add, "Add trip") }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (trips.isEmpty()) item { Text("No trips yet. Tap + to add one.") }
            items(trips, key = { it.id }) { trip ->
                TripRow(trip, onEdit = { viewModel.startEdit(trip) }, onDelete = { tripToDelete = trip })
            }
        }
    }

    form?.let {
        TripFormDialog(it, viewModel::updateForm, viewModel::save, viewModel::dismissForm)
    }

    tripToDelete?.let { trip ->
        ConfirmDeleteDialog(
            title = "Delete trip?",
            message = "\"${trip.name}\" and all its activities will be deleted.",
            onConfirm = { viewModel.delete(trip); tripToDelete = null },
            onDismiss = { tripToDelete = null },
        )
    }
}

@Composable
private fun TripRow(trip: Trip, onEdit: () -> Unit, onDelete: () -> Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                TripTagBadge(trip)
                Text(trip.destination, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${trip.startDate.formatDate()} · Budget ${trip.totalBudget.money()}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Edit") }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Delete") }
        }
    }
}

@Composable
private fun TripFormDialog(
    form: TripForm,
    onChange: ((TripForm) -> TripForm) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (form.id == 0) "Add trip" else "Edit trip") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormField(form.name, "Trip name", form.nameError) { v -> onChange { it.copy(name = v, nameError = null) } }
                FormField(form.destination, "Destination", form.destinationError) { v ->
                    onChange { it.copy(destination = v, destinationError = null) }
                }
                FormField(form.budget, "Total budget", form.budgetError, KeyboardType.Decimal) { v ->
                    onChange { it.copy(budget = v, budgetError = null) }
                }
                OutlinedButton(onClick = { showDatePicker = true }) {
                    Text("Start date: ${form.startDate.formatDate()}")
                }
                Text("Color", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TripColors.forEach { hex ->
                        Box(
                            Modifier.size(32.dp).background(Color(hex), CircleShape).clickable { onChange { it.copy(colorHex = hex) } },
                            contentAlignment = Alignment.Center,
                        ) {
                            if (hex == form.colorHex) Text("✓", color = Color.White)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onSave) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )

    if (showDatePicker) {
        DatePickerModal(
            initial = form.startDate,
            onPick = { ms -> onChange { it.copy(startDate = ms) } },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun FormField(
    value: String,
    label: String,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    onValueChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
    )
}
