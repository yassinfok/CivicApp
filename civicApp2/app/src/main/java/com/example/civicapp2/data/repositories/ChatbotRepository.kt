package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.ChatbotRequest

/**
 * Repository class responsible for interacting with the chatbot API.
 *
 * Handles sending messages to the chatbot and receiving replies.
 */
class ChatbotRepository {

    /** Instance of the chatbot API client. */
    private val api = ChatbotApiClient.api

    /**
     * Sends a message to the chatbot backend and retrieves the bot's reply.
     *
     * @param userId The ID of the user sending the message.
     * @param userMessage The content of the message sent by the user.
     *
     * @return A [Result] wrapping the bot's reply as a [String].
     *   - On success: contains the bot's reply.
     *   - On failure: contains the exception that occurred.
     *
     * This function is a suspend function and should be called from a coroutine.
     */
    suspend fun getBotReply(userId: String, userMessage: String): Result<String> = try {
        val response = api.sendMessage(ChatbotRequest(userId = userId, message = userMessage))
        Result.success(response.reply)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
