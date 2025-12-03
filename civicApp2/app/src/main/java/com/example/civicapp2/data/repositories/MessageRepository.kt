package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.Message
import com.example.civicapp2.utils.FirebaseConfig
import com.example.civicapp2.utils.TimestampUtils
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Repository class responsible for managing messages in Firestore.
 *
 * Provides functions to send messages, retrieve messages for a conversation,
 * and mark messages as seen.
 */
class MessageRepository {

    /** Firestore instance from FirebaseConfig. */
    private val firestore = FirebaseConfig.firestore

    /**
     * Returns the messages collection for a given conversation.
     *
     * @param conversationId The ID of the conversation.
     * @return Firestore collection reference for messages of the conversation.
     */
    private fun messagesCollection(conversationId: String) =
        firestore.collection("conversations").document(conversationId).collection("messages")

    /**
     * Sends a message in a specific conversation.
     *
     * @param conversationId The ID of the conversation.
     * @param senderId The ID of the sender.
     * @param receiverId The ID of the receiver.
     * @param content The text content of the message.
     * @return [Result] containing the created [Message] on success, or an exception on failure.
     */
    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        receiverId: String,
        content: String
    ): Result<Message> = try {
        val message = Message(
            id = "",
            conversationId = conversationId,
            senderId = senderId,
            receiverId = receiverId,
            content = content,
            createdAt = TimestampUtils.getCurrentTimestamp(),
            seen = false
        )

        val conversation = messagesCollection(conversationId)
        val messageDoc = conversation.add(message).await()
        val created = message.copy(id = messageDoc.id)
        conversation.document(messageDoc.id).set(created).await()

        Result.success(created)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves messages for a specific conversation.
     *
     * Messages are returned in ascending order of creation (oldest first).
     *
     * @param conversationId The ID of the conversation.
     * @param limit Maximum number of messages to retrieve (default is 50).
     * @return [Result] containing a list of [Message] objects, or an exception on failure.
     */
    suspend fun getMessages(conversationId: String, limit: Long = 50): Result<List<Message>> = try {
        val listMessageDoc = messagesCollection(conversationId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(limit)
            .get()
            .await()

        val messages = listMessageDoc.documents.mapNotNull { doc ->
            doc.toObject(Message::class.java)?.copy(id = doc.id)
        }.reversed() // reverse to chronological order

        Result.success(messages)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Marks a specific message as seen in a conversation.
     *
     * @param conversationId The ID of the conversation.
     * @param messageId The ID of the message to mark as seen.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun markMessageSeen(
        conversationId: String,
        messageId: String
    ): Result<Unit> = try {
        messagesCollection(conversationId).document(messageId).update("seen", true).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
