package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val phoneNumber: String,
    val name: String,
    val password: String,
    val isAdmin: Boolean = false
)

@Entity(tableName = "turfs")
data class TurfEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val info: String,
    val imageResId: Int, // In a real app, this would be a URI or URL
    val state: String,
    val district: String
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val turfId: Int,
    val timeSlot: String,
    val date: String
)
