package com.example.tripmate.ui.screens.detail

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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(val loading: Boolean = true, val activity: Activity? = null, val trip: Trip? = null)

class ActivityDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TripMateRepository,
) : ViewModel() {
    private val activityId: Int = checkNotNull(savedStateHandle["activityId"])

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<DetailUiState> = repository.getActivity(activityId)
        .flatMapLatest { activity ->
            if (activity == null) flowOf(DetailUiState(loading = false))
            else repository.getTrip(activity.tripId).map { DetailUiState(loading = false, activity = activity, trip = it) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DetailUiState())

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteActivityById(activityId)
            onDone()
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ActivityDetailViewModel(createSavedStateHandle(), repository()) }
        }
    }
}
