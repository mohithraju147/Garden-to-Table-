package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single-user profile local persistence
    val name: String,
    val phone: String,
    val address: String,
    val isLoggedIn: Boolean = false
)
