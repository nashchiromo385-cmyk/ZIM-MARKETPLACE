package com.zimmarketplace.app

data class AdListing(
    val id: String = "",
    val title: String = "",
    val price: Double = 0.0,
    val currency: String = "USD",
    val category: String = "",
    val location: String = "",
    val phone: String = "",
    val description: String = "",
    val createdAt: Long = 0L
)
