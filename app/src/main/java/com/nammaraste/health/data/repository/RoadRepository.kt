package com.nammaraste.health.data.repository

import com.nammaraste.health.data.local.db.RoadDao
import com.nammaraste.health.data.local.entity.Road
import kotlinx.coroutines.flow.Flow

class RoadRepository(private val roadDao: RoadDao) {
    val allRoads: Flow<List<Road>> = roadDao.getAllRoads()

    suspend fun insert(road: Road) {
        roadDao.insertRoad(road)
    }
}
