package com.nammaraste.health

import android.app.Application
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.Road
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NammaRasteApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        
        val db = AppDatabase.getInstance(this)
        applicationScope.launch {
            val roadDao = db.roadDao()
            // Ensure DB operations happen on background thread
            if (roadDao.getRoadByIdSync(1) == null) {
                roadDao.insertRoad(Road(1, "MG Road", 5.2, 55))
                roadDao.insertRoad(Road(2, "Brigade Road", 1.2, 45))
                roadDao.insertRoad(Road(3, "Bannerghatta Road", 12.5, 30))
                roadDao.insertRoad(Road(4, "Indiranagar 100ft Road", 3.0, 92))
            }
        }
    }
}
