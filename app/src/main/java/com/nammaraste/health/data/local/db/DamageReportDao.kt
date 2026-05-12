package com.nammaraste.health.data.local.db

import androidx.room.*
import com.nammaraste.health.data.local.entity.DamageReport
import kotlinx.coroutines.flow.Flow

@Dao
interface DamageReportDao {
    @Query("SELECT * FROM damage_reports")
    fun getAllReports(): Flow<List<DamageReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: DamageReport)
}
