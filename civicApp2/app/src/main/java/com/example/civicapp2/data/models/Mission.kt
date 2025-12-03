package com.example.civicapp2.data.models

data class Mission(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val organizerId: String = "",
    val location: String = "",
    val beginDate: Long = 0,
    val endDate: Long = 0,
    val maxParticipants: Int? = null,
    val status: MissionStatus = MissionStatus.OPEN,
    val currentParticipantsCount: Int = 0,
    val createdAt: Long = 0,
    val updatedAt: Long = 0
)