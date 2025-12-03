package com.example.civicapp2.data.models

data class User(
    val id: String = "",
    val role: UserRole = UserRole.VOLUNTEER,
    val name: String = "",
    val email: String = "",
    val phone: String? = null,
    val photoUrl: String? = null,
    val city: String = "",
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)