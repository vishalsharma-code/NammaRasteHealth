package com.nammaraste.health.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "roads")
data class Road(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val length: Double,
    val healthScore: Int
)
