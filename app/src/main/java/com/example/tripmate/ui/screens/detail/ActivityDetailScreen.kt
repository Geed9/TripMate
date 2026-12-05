package com.example.tripmate.ui.screens.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripmate.ui.components.ConfirmDeleteDialog
import com.example.tripmate.ui.components.TripMateTopBar
import com.example.tripmate.ui.components.TripTagBadge
import com.example.tripmate.util.formatDate
import com.example.tripmate.util.money
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect

@Composable
fun ActivityDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    message: String?,
    onMessageShown: () -> Unit,
    viewModel: ActivityDetailViewModel =
        viewModel(factory = ActivityDetailViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val activity = state.activity
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        if (message != null) {
            snackbar.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(

        topBar = {
            TripMateTopBar("Activity details", onBack) {
                if (activity != null) {
                    IconButton(onClick = { onEdit(activity.id) }) { Icon(Icons.Filled.Edit, "Edit") }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, "Delete") }
                }
            }
        },
        snackbarHost = {
            SnackbarHost(snackbar)
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when {
                state.loading -> Unit
                activity == null -> Text("This activity no longer exists.")
                else -> ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        state.trip?.let { TripTagBadge(it) }
                        Text(activity.title, style = MaterialTheme.typography.headlineSmall)
                        DetailRow("Trip", state.trip?.destination ?: "-")
                        DetailRow("Date", activity.date.formatDate())
                        DetailRow("Time", activity.time)
                        DetailRow("Estimated cost", activity.estimatedCost.money())
                        DetailRow("Notes", activity.notes.ifBlank { "No notes" })
                    }
                }
            }
        }
    }

    if (confirmDelete && activity != null) {
        ConfirmDeleteDialog(
            title = "Delete activity?",
            message = "\"${activity.title}\" will be deleted.",
            onConfirm = { confirmDelete = false; viewModel.delete(onDeleted) },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
