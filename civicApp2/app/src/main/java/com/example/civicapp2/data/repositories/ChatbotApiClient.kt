package com.example.civicapp2.data.repositories

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Singleton object that provides a configured Retrofit client for communicating
 * with the chatbot API.
 *
 * This object ensures that the Retrofit instance is only created once and can
 * be accessed throughout the app.
 */
object ChatbotApiClient {

    /** Base URL for the chatbot backend. Adjust if your server URL changes. */
    private const val BASE_URL = "http://10.0.2.2:3000/"

    /**
     * Lazy-initialized API service instance.
     *
     * The `api` property creates a Retrofit service implementing [ChatbotApiService].
     * It uses Gson for JSON serialization/deserialization.
     *
     * Usage:
     * ```kotlin
     * val response = ChatbotApiClient.api.sendMessage(request)
     * ```
     */
    val api: ChatbotApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatbotApiService::class.java)
    }
}
