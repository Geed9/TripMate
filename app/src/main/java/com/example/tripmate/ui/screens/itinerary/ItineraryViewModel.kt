package com.example.tripmate.ui.screens.itinerary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tripmate.data.local.entity.Activity
import com.example.tripmate.data.local.entity.Trip
import com.example.tripmate.data.repository.TripMateRepository
import com.example.tripmate.repository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

data class ItineraryFilter(val tripId: Int? = null, val fromDate: Long? = null, val toDate: Long? = null)

data class ActivityItem(val activity: Activity, val trip: Trip?)

data class ItineraryUiState(
    val trips: List<Trip> = emptyList(),
    val items: List<ActivityItem> = emptyList(),
    val filter: ItineraryFilter = ItineraryFilter(),
)

class ItineraryViewModel(repository: TripMateRepository) : ViewModel() {
    private val filter = MutableStateFlow(ItineraryFilter())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ItineraryUiState> = filter
        .flatMapLatest { f ->
            combine(repository.trips, repository.getFilteredActivities(f.tripId, f.fromDate, f.toDate)) { trips, list ->
                val tripById = trips.associateBy { it.id }
                ItineraryUiState(trips, list.map { ActivityItem(it, tripById[it.tripId]) }, f)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ItineraryUiState())

    fun selectTrip(tripId: Int?) = filter.update { it.copy(tripId = tripId) }

    fun setFromDate(ms: Long) = filter.update { it.copy(fromDate = ms, toDate = it.toDate?.coerceAtLeast(ms)) }

    fun setToDate(ms: Long) = filter.update { it.copy(toDate = ms, fromDate = it.fromDate?.coerceAtMost(ms)) }

    fun clearDates() = filter.update { it.copy(fromDate = null, toDate = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer { ItineraryViewModel(repository()) }
        }
    }
}
