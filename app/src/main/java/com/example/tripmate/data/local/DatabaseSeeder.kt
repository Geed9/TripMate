package com.example.tripmate.data.local

import android.database.sqlite.SQLiteDatabase
import androidx.core.content.contentValuesOf
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tripmate.util.daysFromNow

object DatabaseSeeder {
    fun seed(db: SupportSQLiteDatabase) {
        val tokyo = trip(db, "Tokyo Adventure", "Tokyo, Japan", 0xFFE53935, 3000.0, daysFromNow(14))
        val bali = trip(db, "Bali Getaway", "Bali, Indonesia", 0xFF1E88E5, 1500.0, daysFromNow(60))

        activity(db, tokyo, "Visit Senso-ji Temple", daysFromNow(14), "09:00", 20.0, "Bring cash")
        activity(db, tokyo, "Sushi dinner at Tsukiji", daysFromNow(15), "19:00", 120.0, "Book ahead")
        activity(db, bali, "Ubud rice terrace walk", daysFromNow(60), "08:00", 15.0, "Wear sturdy shoes")
        activity(db, bali, "Sunset at Uluwatu", daysFromNow(62), "17:30", 40.0, "")
    }

    private fun trip(db: SupportSQLiteDatabase, name: String, dest: String, color: Long, budget: Double, start: Long): Long {
        val v = contentValuesOf(
            "name" to name, "destination" to dest, "colorHex" to color, "totalBudget" to budget, "startDate" to start,
        )
        return db.insert("trips", SQLiteDatabase.CONFLICT_NONE, v)
    }

    private fun activity(db: SupportSQLiteDatabase, tripId: Long, title: String, date: Long, time: String, cost: Double, notes: String) {
        val v = contentValuesOf(
            "tripId" to tripId, "title" to title, "date" to date, "time" to time, "estimatedCost" to cost, "notes" to notes,
        )
        db.insert("activities", SQLiteDatabase.CONFLICT_NONE, v)
    }
}
