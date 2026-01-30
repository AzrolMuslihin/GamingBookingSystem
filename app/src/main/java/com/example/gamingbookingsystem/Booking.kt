package com.example.gamingbookingsystem

data class Booking(
    val id: String? = null,
    val email: String? = null,
    val device: String? = null,
    val duration: String? = null,
    val date: String? = null,
    val price: String? = null,
    val status: String? = "Unpaid" // Field baru untuk Payment
)