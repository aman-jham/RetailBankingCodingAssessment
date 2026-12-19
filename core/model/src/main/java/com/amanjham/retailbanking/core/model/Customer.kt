package com.amanjham.retailbanking.core.model

/** The signed-in customer. Comes from the Users API; only the fields the app shows are kept. */
data class Customer(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val city: String,
)
