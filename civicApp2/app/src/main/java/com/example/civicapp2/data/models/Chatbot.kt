package com.example.civicapp2.data.models

data class ChatbotRequest(
    val userId: String,
    val message: String
)

data class ChatbotResponse(
    val reply: String
)