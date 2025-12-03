package com.example.civicapp2.data.models

data class Conversation(
    val id: String = "",
    val type: ConversationType = ConversationType.CHATBOT,
    val ownerId: String = "",
    val otherUserId: String? = null
)