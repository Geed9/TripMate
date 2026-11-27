package com.example.tripmate.ui.screens.activities

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tripmate.data.local.entity.Activity
import com.example.tripmate.data.local.entity.Trip
import com.example.tripmate.data.repository.TripMateRepository
import com.example.tripmate.repository
import com.example.tripmate.util.todayMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AddEditActivityUiState(
    val trips: List<Trip> = emptyList(),
    val selectedTripId: Int? = null,
    val title: String = "",
    val date: Long = todayMillis(),
    val time: String = "",
    val estimatedCost: String = "",
    val notes: String = "",
    val titleError: String? = null,
    val tripError: String? = null,
    val timeError: String? = null,
    val costError: String? = null,
    val isLoading: Boolean = true,
    val isEditing: Boolean = false
)

class AddEditActivityViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TripMateRepository
) : ViewModel() {

    private val activityId: Int =
        savedStateHandle["activityId"] ?: -1

    private val _uiState = MutableStateFlow(
        AddEditActivityUiState(
            isEditing = activityId != -1
        )
    )

    val uiState = _uiState.asStateFlow()

    private var activityLoaded = activityId == -1

    init {
        viewModelScope.launch {
            repository.trips.collect { trips ->
                _uiState.update { current ->
                    current.copy(
                        trips = trips,
                        selectedTripId = current.selectedTripId
                            ?.takeIf { id -> trips.any { it.id == id } }
                            ?: trips.firstOrNull()?.id,
                        isLoading = if (activityLoaded) false else current.isLoading
                    )
                }
            }
        }

        if (activityId != -1) {
            viewModelScope.launch {
                repository.getActivity(activityId).collect { activity ->
                    if (activity != null && !activityLoaded) {
                        _uiState.update {
                            it.copy(
                                selectedTripId = activity.tripId,
                                title = activity.title,
                                date = activity.date,
                                time = activity.time,
                                estimatedCost = activity.estimatedCost.toString(),
                                notes = activity.notes,
                                isLoading = false
                            )
                        }
                        activityLoaded = true
                    }
                }
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun updateTitle(value: String) {
        _uiState.update {
            it.copy(title = value, titleError = null)
        }
    }

    fun updateTrip(tripId: Int) {
        _uiState.update {
            it.copy(selectedTripId = tripId, tripError = null)
        }
    }

    fun updateDate(value: Long) {
        _uiState.update { it.copy(date = value) }
    }

    fun updateTime(value: String) {
        _uiState.update {
            it.copy(time = value, timeError = null)
        }
    }

    fun updateCost(value: String) {
        _uiState.update {
            it.copy(estimatedCost = value, costError = null)
        }
    }

    fun updateNotes(value: String) {
        _uiState.update { it.copy(notes = value) }
    }

    fun save(onSaved: () -> Unit) {
        val state = _uiState.value

        val cost = state.estimatedCost.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0.0 }

        val titleError =
            if (state.title.isBlank()) "Activity title is required" else null

        val tripError =
            if (state.selectedTripId == null) "Please select a trip" else null

        val timeError =
            if (state.time.isBlank()) "Time is required" else null

        val costError = when {
            state.estimatedCost.isBlank() -> "Estimated cost is required"
            cost == null -> "Enter a valid non-negative amount"
            else -> null
        }

        _uiState.update {
            it.copy(
                titleError = titleError,
                tripError = tripError,
                timeError = timeError,
                costError = costError
            )
        }

        if (
            titleError != null ||
            tripError != null ||
            timeError != null ||
            costError != null
        ) return

        viewModelScope.launch {
            val activity = Activity(
                id = if (activityId == -1) 0 else activityId,
                tripId = state.selectedTripId!!,
                title = state.title.trim(),
                date = state.date,
                time = state.time.trim(),
                estimatedCost = cost!!,
                notes = state.notes.trim()
            )

            if (activityId == -1) {
                repository.addActivity(activity)
            } else {
                repository.updateActivity(activity)
            }

            onSaved()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                AddEditActivityViewModel(
                    createSavedStateHandle(),
                    repository()
                )
            }
        }
    }
}