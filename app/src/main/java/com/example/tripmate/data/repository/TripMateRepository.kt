package com.example.tripmate.data.repository

import com.example.tripmate.data.local.dao.ActivityDao
import com.example.tripmate.data.local.dao.TripDao
import com.example.tripmate.data.local.entity.Activity
import com.example.tripmate.data.local.entity.Trip

class TripMateRepository(
    private val tripDao: TripDao,
    private val activityDao: ActivityDao,
) {
    val trips = tripDao.getAllTrips()
    val activities = activityDao.getAllActivities()

    fun getTrip(id: Int) = tripDao.getTripById(id)
    suspend fun addTrip(trip: Trip) = tripDao.insert(trip)
    suspend fun updateTrip(trip: Trip) = tripDao.update(trip)
    suspend fun deleteTrip(trip: Trip) = tripDao.delete(trip)

    suspend fun addActivity(activity: Activity) = activityDao.insert(activity)
    suspend fun updateActivity(activity: Activity) = activityDao.update(activity)

    fun getActivity(id: Int) = activityDao.getActivityById(id)
    fun getFilteredActivities(tripId: Int?, fromDate: Long?, toDate: Long?) =
        activityDao.getFilteredActivities(tripId, fromDate, toDate)
    suspend fun deleteActivityById(id: Int) = activityDao.deleteById(id)
}
