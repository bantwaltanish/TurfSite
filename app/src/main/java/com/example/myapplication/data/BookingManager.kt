package com.example.myapplication.data

data class SimpleBooking(
    val turfName: String,
    val date: String,
    val timeSlot: String
)

object BookingManager {
    val bookings = mutableListOf<SimpleBooking>()
    
    var userName: String = "Tanish"
    var userPhone: String = "9876543210"
}
