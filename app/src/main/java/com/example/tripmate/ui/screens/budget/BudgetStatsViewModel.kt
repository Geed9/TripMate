package com.example.tripmate.ui.screens.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tripmate.data.local.entity.Activity
import com.example.tripmate.data.local.entity.Trip
import com.example.tripmate.data.repository.TripMateRepository
import com.example.tripmate.repository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn


data class BudgetStatsUiState(
    val trips: List<Trip> = emptyList(),
    val activities: List<Activity> = emptyList()
)

class BudgetStatsViewModel(
    repository: TripMateRepository
) : ViewModel() {

    val uiState = combine(
        repository.trips,
        repository.activities
    ) { trips, activities ->
        BudgetStatsUiState(
            trips = trips,
            activities = activities
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        BudgetStatsUiState()
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                BudgetStatsViewModel(repository())
            }
        }
    }
}
