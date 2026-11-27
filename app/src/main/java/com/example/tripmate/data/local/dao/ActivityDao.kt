package com.example.tripmate.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.tripmate.data.local.entity.Activity
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activities ORDER BY date, time")
    fun getAllActivities(): Flow<List<Activity>>

    @Insert
    suspend fun insert(activity: Activity): Long

    @Update
    suspend fun update(activity: Activity)

    @Query("SELECT * FROM activities WHERE id = :id")
    fun getActivityById(id: Int): Flow<Activity?>

    @Query(
        "SELECT * FROM activities " +
            "WHERE (:tripId IS NULL OR tripId = :tripId) " +
            "AND (:fromDate IS NULL OR date >= :fromDate) " +
            "AND (:toDate IS NULL OR date <= :toDate) " +
            "ORDER BY date, time"
    )
    fun getFilteredActivities(tripId: Int?, fromDate: Long?, toDate: Long?): Flow<List<Activity>>

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun deleteById(id: Int)
}
