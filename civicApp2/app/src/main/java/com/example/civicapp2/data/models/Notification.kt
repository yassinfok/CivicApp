package com.example.civicapp2.data.models

data class Notification(
    val id: String = "",
    val userId: String = "",
    val type: NotificationType = NotificationType.MISSION_UPDATED,
    val conversationId: String? = null,
    val missionId: String? = null,
    val title: String = "",
    val body: String? = null,
    val createdAt: Long = 0,
    val isRead: Boolean = false
)