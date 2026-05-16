package com.nammaraste.health.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val homeLocation: String = "",
    val points: Int = 0,
    val trustLevel: String = "Bronze Contributor",
    val profileImageUri: String? = null
) : Serializable
