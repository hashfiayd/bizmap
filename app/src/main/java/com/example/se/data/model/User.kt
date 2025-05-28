package com.example.se.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity untuk menyimpan data pengguna dalam database Room
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true), Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var username: String,
    val email: String,
    val password: String,
    val role: String = "user"
)