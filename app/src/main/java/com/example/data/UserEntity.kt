package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val roleTitle: String,
    val avatarName: String, // Represented as 2 letters, e.g. "TA" or initials
    val avatarColor: Int,   // Color index or hex color
    val createdAt: Long = System.currentTimeMillis(),
    val firebaseUid: String? = null,
    val email: String? = null,
    val themeAccent: Int = 0
)
