package com.nammaraste.health

import android.app.Application
import com.nammaraste.health.data.local.db.AppDatabase
import com.nammaraste.health.data.local.entity.Road
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Calendar

class NammaRasteApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        
        // Optimize startup: Pre-populate only if necessary on a background thread
        applicationScope.launch {
            val db = AppDatabase.getInstance(this@NammaRasteApp)
            val roadDao = db.roadDao()
            
            // Check if data already exists to avoid redundant write operations at startup
            val existingRoad = roadDao.getRoadByIdSync(1)
            if (existingRoad == null) {
                val calendar = Calendar.getInstance()
                calendar.add(Calendar.YEAR, 1)
                val nextYear = calendar.timeInMillis

                val roads = listOf(
                    Road(
                        id = 1,
                        name = "MG Road",
                        length = 2.5,
                        healthScore = 85,
                        contractorName = "L&T Construction",
                        warrantyDate = nextYear,
                        polylinePoints = "12.9754,77.6010;12.9740,77.6100;12.9730,77.6200",
                        centerLat = 12.9740,
                        centerLng = 77.6100
                    ),
                    Road(
                        id = 2,
                        name = "Brigade Road",
                        length = 1.2,
                        healthScore = 45,
                        contractorName = "BBMP Works",
                        warrantyDate = nextYear,
                        polylinePoints = "12.9740,77.6070;12.9700,77.6075;12.9660,77.6080",
                        centerLat = 12.9700,
                        centerLng = 77.6075
                    ),
                    Road(
                        id = 3,
                        name = "Old Airport Road",
                        length = 5.0,
                        healthScore = 65,
                        contractorName = "Somu Infrastructures",
                        warrantyDate = System.currentTimeMillis() - 100000L,
                        polylinePoints = "12.9600,77.6400;12.9580,77.6500;12.9550,77.6600",
                        centerLat = 12.9580,
                        centerLng = 77.6500
                    ),
                    Road(
                        id = 4,
                        name = "Indiranagar 100ft Road",
                        length = 3.0,
                        healthScore = 92,
                        contractorName = "NCC Limited",
                        warrantyDate = nextYear + 5000000000L,
                        polylinePoints = "12.9784,77.6437;12.9710,77.6410;12.9640,77.6380",
                        centerLat = 12.9710,
                        centerLng = 77.6410
                    )
                )
                roads.forEach { roadDao.insertRoad(it) }
            }
        }
    }
}
