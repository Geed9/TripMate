package com.example.tripmate.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val destination: String,
    val colorHex: Long,
    val totalBudget: Double,
    val startDate: Long,
)
