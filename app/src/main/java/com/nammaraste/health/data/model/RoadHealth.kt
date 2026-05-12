package com.nammaraste.health.data.model

data class RoadHealth(
    val score: Int,
    val status: String
) {
    fun getHealthStatus(): String {
        return when (score) {
            in 80..100 -> "Good"
            in 50..79 -> "Fair"
            else -> "Poor"
        }
    }
}
