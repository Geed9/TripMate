package com.example.tripmate

import android.app.Application
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.tripmate.data.local.AppDatabase
import com.example.tripmate.data.repository.TripMateRepository

class TripMateApp : Application() {
    val repository by lazy {
        val db = AppDatabase.get(this)
        TripMateRepository(db.tripDao(), db.activityDao())
    }
}

fun CreationExtras.repository() = (this[APPLICATION_KEY] as TripMateApp).repository
