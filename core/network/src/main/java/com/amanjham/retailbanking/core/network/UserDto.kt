package com.amanjham.retailbanking.core.network

import com.amanjham.retailbanking.core.model.Customer
import kotlinx.serialization.Serializable

/** Response model for JSONPlaceholder `/users`. Only the fields the app needs are declared. */
@Serializable
data class UserDto(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String = "",
    val address: AddressDto? = null,
)

@Serializable
data class AddressDto(
    val city: String = "",
)

fun UserDto.toDomain(): Customer = Customer(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    city = address?.city.orEmpty(),
)
