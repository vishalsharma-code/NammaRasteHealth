package com.nammaraste.health.ui.report

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.DamageReport
import com.nammaraste.health.data.local.entity.Road
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReportDamageViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application) // Assuming singleton
    private val damageReportDao = db.damageReportDao()
    private val roadDao = db.roadDao()

    fun saveReport(roadId: Int, description: String, lat: Double, lng: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val report = DamageReport(
                roadId = roadId,
                description = description,
                imagePath = "temp/path", // Demo path
                timestamp = System.currentTimeMillis()
            )
            damageReportDao.insertReport(report)

            // Recalculate road health (Demo Logic: reduce score by 5 for each report)
            val road = roadDao.getRoadByIdSync(roadId)
            if (road != null) {
                val newScore = (road.healthScore - 10).coerceAtLeast(0)
                roadDao.updateRoad(road.copy(healthScore = newScore))
            }
        }
    }
}
