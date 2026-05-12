package com.nammaraste.health.data.repository

import com.nammaraste.health.data.local.db.DamageReportDao
import com.nammaraste.health.data.local.entity.DamageReport
import kotlinx.coroutines.flow.Flow

class DamageReportRepository(private val damageReportDao: DamageReportDao) {
    val allReports: Flow<List<DamageReport>> = damageReportDao.getAllReports()

    suspend fun insert(report: DamageReport) {
        damageReportDao.insertReport(report)
    }
}
