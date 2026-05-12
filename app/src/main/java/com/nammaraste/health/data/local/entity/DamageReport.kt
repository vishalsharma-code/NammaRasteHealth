package com.nammaraste.health.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "damage_reports")
data class DamageReport(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roadId: Int,
    val description: String,
    val imagePath: String,
    val timestamp: Long
)
