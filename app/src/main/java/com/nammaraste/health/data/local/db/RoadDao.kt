package com.nammaraste.health.data.local.db

import androidx.room.*
import com.nammaraste.health.data.local.entity.Road
import kotlinx.coroutines.flow.Flow

@Dao
interface RoadDao {
    @Query("SELECT * FROM roads")
    fun getAllRoads(): Flow<List<Road>>

    @Query("SELECT * FROM roads WHERE id = :id")
    suspend fun getRoadByIdSync(id: Int): Road?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoad(road: Road)

    @Update
    suspend fun updateRoad(road: Road)

    @Query("DELETE FROM roads")
    suspend fun deleteAll()
}
