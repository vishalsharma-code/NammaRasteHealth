package com.nammaraste.health.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "roads")
data class Road(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val length: Double,
    val healthScore: Int, // 0-100
    val contractorName: String = "Unknown",
    val warrantyDate: Long = 0L, // Timestamp
    val lastMaintenanceDate: Long = 0L, // Timestamp
    val polylinePoints: String = "", // Comma-separated LatLngs: "lat1,lng1;lat2,lng2"
    val centerLat: Double = 0.0,
    val centerLng: Double = 0.0
) : Serializable
