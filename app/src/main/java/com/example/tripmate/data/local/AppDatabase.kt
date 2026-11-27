package com.example.tripmate.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.tripmate.data.local.dao.ActivityDao
import com.example.tripmate.data.local.dao.TripDao
import com.example.tripmate.data.local.entity.Activity
import com.example.tripmate.data.local.entity.Trip

@Database(entities = [Trip::class, Activity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun tripDao(): TripDao
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "tripmate.db")
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) = DatabaseSeeder.seed(db)
                })
                .build()
                .also { instance = it }
        }
    }
}
