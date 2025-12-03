package com.example.civicapp2.data.models

data class MissionParticipant(
    val id: String = "",
    val missionId: String = "",
    val userId: String = "",
    val joinedAt: Long = 0,
    val kicked: Boolean = false,
    val kickedReason: String? = null
)