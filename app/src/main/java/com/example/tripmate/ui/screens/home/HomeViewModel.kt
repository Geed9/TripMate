package com.example.tripmate.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tripmate.data.local.entity.Activity
import com.example.tripmate.data.local.entity.Trip
import com.example.tripmate.data.repository.TripMateRepository
import com.example.tripmate.repository
import com.example.tripmate.util.todayMillis
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class TripSummary(val trip: Trip, val spent: Double, val nextActivity: Activity?)

data class HomeUiState(
    val daysUntilNextTrip: Long? = null,
    val totalActivities: Int = 0,
    val budgetUsed: Double = 0.0,
    val budgetTotal: Double = 0.0,
    val trips: List<TripSummary> = emptyList(),
)

class HomeViewModel(repository: TripMateRepository) : ViewModel() {
    val uiState: StateFlow<HomeUiState> =
        combine(repository.trips, repository.activities) { trips, activities ->
            val today = todayMillis()
            val byTrip = activities.groupBy { it.tripId }
            HomeUiState(
                daysUntilNextTrip = trips.firstOrNull { it.startDate >= today }
                    ?.let { TimeUnit.MILLISECONDS.toDays(it.startDate - today) },
                totalActivities = activities.size,
                budgetUsed = activities.sumOf { it.estimatedCost },
                budgetTotal = trips.sumOf { it.totalBudget },
                trips = trips.map { trip ->
                    val mine = byTrip[trip.id].orEmpty()
                    TripSummary(trip, mine.sumOf { it.estimatedCost }, mine.firstOrNull { it.date >= today })
                },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer { HomeViewModel(repository()) }
        }
    }
}
