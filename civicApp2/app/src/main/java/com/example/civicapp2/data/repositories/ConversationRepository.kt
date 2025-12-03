package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.Conversation
import com.example.civicapp2.data.models.ConversationType
import com.example.civicapp2.utils.FirebaseConfig
import kotlinx.coroutines.tasks.await

/**
 * Repository class responsible for managing conversations in Firebase Firestore.
 *
 * Handles creating, retrieving, and querying both chatbot and user-to-user conversations.
 */
class ConversationRepository {

    /** Firestore instance from FirebaseConfig. */
    private val firestore = FirebaseConfig.firestore

    /** Reference to the "conversations" collection in Firestore. */
    private val conversationsCollection = firestore.collection("conversations")

    /**
     * Retrieves an existing chatbot conversation for a user or creates one if it does not exist.
     *
     * @param userId The ID of the user.
     * @return [Result] containing the existing or newly created [Conversation].
     *   - On success: returns the chatbot conversation.
     *   - On failure: returns the exception encountered.
     */
    suspend fun getOrCreateChatbotConversation(userId: String): Result<Conversation> {
        return try {
            val conversationDocList = conversationsCollection
                .whereEqualTo("type", ConversationType.CHATBOT.name)
                .whereEqualTo("ownerId", userId)
                .get()
                .await()

            if (conversationDocList.documents.isNotEmpty()) {
                val conversationDoc = conversationDocList.documents.first()
                val convo = conversationDoc.toObject(Conversation::class.java)
                    ?: throw Exception("Invalid conversation data")
                return Result.success(convo.copy(id = conversationDoc.id))
            }

            val newConversation = Conversation(id = "", type = ConversationType.CHATBOT, ownerId = userId)
            val conversationDoc = conversationsCollection.add(newConversation).await()
            val created = newConversation.copy(id = conversationDoc.id)
            conversationsCollection.document(conversationDoc.id).set(created).await()

            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Retrieves all user-to-user conversations for a given user.
     *
     * Includes conversations where the user is either the owner or the other participant.
     *
     * @param userId The ID of the user.
     * @return [Result] containing a list of [Conversation].
     *   - On success: returns all user-to-user conversations for the user.
     *   - On failure: returns the exception encountered.
     */
    suspend fun getUserConversations(userId: String): Result<List<Conversation>> = try {
        val ownerDocs = conversationsCollection
            .whereEqualTo("type", ConversationType.USER_TO_USER.name)
            .whereEqualTo("ownerId", userId)
            .get()
            .await()

        val otherDocs = conversationsCollection
            .whereEqualTo("type", ConversationType.USER_TO_USER.name)
            .whereEqualTo("otherUserId", userId)
            .get()
            .await()

        val conversations = (ownerDocs.documents + otherDocs.documents)
            .distinctBy { it.id }
            .mapNotNull { conversationDoc ->
                conversationDoc.toObject(Conversation::class.java)?.copy(id = conversationDoc.id)
            }

        Result.success(conversations)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves an existing user-to-user conversation between two users or creates one if it does not exist.
     *
     * @param userAId The ID of the first user.
     * @param userBId The ID of the second user.
     * @return [Result] containing the existing or newly created [Conversation].
     *   - On success: returns the user-to-user conversation.
     *   - On failure: returns the exception encountered.
     */
    suspend fun getOrCreateUserConversation(
        userAId: String,
        userBId: String
    ): Result<Conversation> {
        return try {
            val first = minOf(userAId, userBId)
            val second = maxOf(userAId, userBId)

            val listConversation = conversationsCollection
                .whereEqualTo("type", ConversationType.USER_TO_USER.name)
                .whereEqualTo("ownerId", first)
                .whereEqualTo("otherUserId", second)
                .get()
                .await()

            if (listConversation.documents.isNotEmpty()) {
                val conversationDoc = listConversation.documents.first()
                val convo = conversationDoc.toObject(Conversation::class.java)
                    ?: throw Exception("Invalid conversation data")
                return Result.success(convo.copy(id = conversationDoc.id))
            }

            val newConversation = Conversation(
                id = "",
                type = ConversationType.USER_TO_USER,
                ownerId = first,
                otherUserId = second
            )

            val conversationDoc = conversationsCollection.add(newConversation).await()
            val created = newConversation.copy(id = conversationDoc.id)
            conversationsCollection.document(conversationDoc.id).set(created).await()

            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Retrieves a conversation by its ID.
     *
     * @param conversationId The ID of the conversation to fetch.
     * @return [Result] containing the [Conversation].
     *   - On success: returns the conversation.
     *   - On failure: returns an exception if not found or on error.
     */
    suspend fun getConversationById(conversationId: String): Result<Conversation> {
        return try {
            val conversationDoc = conversationsCollection.document(conversationId).get().await()
            if (conversationDoc.exists()) {
                val conversation = conversationDoc.toObject(Conversation::class.java)
                    ?: throw Exception("Invalid conversation data")
                Result.success(conversation.copy(id = conversationDoc.id))
            } else {
                Result.failure(Exception("Conversation not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
