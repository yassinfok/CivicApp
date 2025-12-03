package com.example.civicapp2.data.models

data class Message(
    val id: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val receiverId: String = "",
    val content: String = "",
    val createdAt: Long = 0,
    val seen: Boolean = false
)