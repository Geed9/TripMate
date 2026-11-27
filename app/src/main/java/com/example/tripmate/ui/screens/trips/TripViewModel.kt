package com.example.tripmate.ui.screens.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.tripmate.data.local.entity.Trip
import com.example.tripmate.data.repository.TripMateRepository
import com.example.tripmate.repository
import com.example.tripmate.ui.theme.TripColors
import com.example.tripmate.util.todayMillis
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TripForm(
    val id: Int = 0,
    val name: String = "",
    val destination: String = "",
    val startDate: Long = todayMillis(),
    val colorHex: Long = TripColors.first(),
    val budget: String = "",
    val nameError: String? = null,
    val destinationError: String? = null,
    val budgetError: String? = null,
)

class TripViewModel(private val repository: TripMateRepository) : ViewModel() {
    val trips = repository.trips.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _form = MutableStateFlow<TripForm?>(null)
    val form = _form.asStateFlow()

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun startAdd() { _form.value = TripForm() }

    fun startEdit(t: Trip) {
        _form.value = TripForm(t.id, t.name, t.destination, t.startDate, t.colorHex, t.totalBudget.toString())
    }

    fun updateForm(change: (TripForm) -> TripForm) = _form.update { it?.let(change) }

    fun dismissForm() { _form.value = null }

    fun save() {
        val f = _form.value ?: return
        val budget = f.budget.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
        val checked = f.copy(
            nameError = "Name is required".takeIf { f.name.isBlank() },
            destinationError = "Destination is required".takeIf { f.destination.isBlank() },
            budgetError = when {
                f.budget.isBlank() -> "Budget is required"
                budget == null -> "Enter a positive number"
                else -> null
            },
        )
        if (budget == null || checked.nameError != null || checked.destinationError != null) {
            _form.value = checked
            return
        }
        viewModelScope.launch {
            val trip = Trip(f.id, f.name.trim(), f.destination.trim(), f.colorHex, budget, f.startDate)
            if (f.id == 0) {
                repository.addTrip(trip)
                _messages.send("Trip added")
            } else {
                repository.updateTrip(trip)
                _messages.send("Trip updated")
            }
            _form.value = null
        }
    }

    fun delete(trip: Trip) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
            _messages.send("Trip deleted")
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { TripViewModel(repository()) }
        }
    }
}
