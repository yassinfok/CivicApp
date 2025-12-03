package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.ChatbotRequest
import com.example.civicapp2.data.models.ChatbotResponse
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit interface defining the endpoints for communicating with the chatbot backend.
 *
 * Each function corresponds to an HTTP request.
 */
interface ChatbotApiService {

    /**
     * Sends a message from the user to the chatbot backend and retrieves a reply.
     *
     * @param request A [ChatbotRequest] object containing:
     *   - `userId`: the ID of the user sending the message
     *   - `message`: the text content sent to the chatbot
     *
     * @return [ChatbotResponse] containing:
     *   - `reply`: the chatbot's text response
     *
     * This function is a suspend function and should be called from a coroutine.
     */
    @POST("chat")
    suspend fun sendMessage(@Body request: ChatbotRequest): ChatbotResponse
}
