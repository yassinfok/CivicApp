package com.example.civicapp2.data.repositories

import com.example.civicapp2.data.models.Notification
import com.example.civicapp2.data.models.NotificationType
import com.example.civicapp2.utils.FirebaseConfig
import com.example.civicapp2.utils.TimestampUtils
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

/**
 * Repository class responsible for managing user notifications in Firestore.
 *
 * Provides functions to create, read, delete, and mark notifications as read,
 * as well as real-time listening for updates.
 */
class NotificationRepository {

    /** Firestore instance from FirebaseConfig. */
    private val firestore = FirebaseConfig.firestore

    /** Collection reference for notifications. */
    private val notificationsCollection = firestore.collection("notifications")

    /**
     * Creates a new notification for a specific user.
     *
     * @param userId ID of the user to receive the notification.
     * @param type Type of the notification ([NotificationType]).
     * @param title Title of the notification.
     * @param body Optional body content of the notification.
     * @param conversationId Optional conversation ID related to the notification.
     * @param missionId Optional mission ID related to the notification.
     * @param isRead Whether the notification is already read (default is false).
     * @return [Result] containing the created [Notification] on success or an exception on failure.
     */
    suspend fun createNotification(
        userId: String,
        type: NotificationType,
        title: String,
        body: String? = null,
        conversationId: String? = null,
        missionId: String? = null,
        isRead: Boolean = false
    ): Result<Notification> = try {
        val base = Notification(
            id = "",
            userId = userId,
            type = type,
            conversationId = conversationId,
            missionId = missionId,
            title = title,
            body = body,
            createdAt = TimestampUtils.getCurrentTimestamp(),
            isRead = isRead
        )

        val notificationDoc = notificationsCollection.add(base).await()
        val created = base.copy(id = notificationDoc.id)
        notificationsCollection.document(notificationDoc.id).set(created).await()

        Result.success(created)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Retrieves all notifications for a specific user, ordered by creation time descending.
     *
     * @param userId ID of the user.
     * @return [Result] containing a list of [Notification] on success or an exception on failure.
     */
    suspend fun getUserNotifications(userId: String): Result<List<Notification>> = try {
        val listNotificationDoc = notificationsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()

        val list = listNotificationDoc.documents.mapNotNull { doc ->
            doc.toObject(Notification::class.java)?.copy(id = doc.id)
        }

        Result.success(list)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Deletes a notification by its ID.
     *
     * @param notificationId The ID of the notification to delete.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun deleteNotification(notificationId: String): Result<Unit> = try {
        notificationsCollection.document(notificationId).delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Marks a notification as read.
     *
     * @param notificationId The ID of the notification to mark as read.
     * @return [Result] indicating success (Unit) or failure with exception.
     */
    suspend fun markAsRead(notificationId: String): Result<Unit> = try {
        notificationsCollection.document(notificationId).update("isRead", true).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    /**
     * Sets up a real-time listener for notifications of a specific user.
     *
     * @param userId ID of the user to listen for.
     * @param onUpdate Callback invoked with the updated list of [Notification] whenever data changes.
     * @return [ListenerRegistration] which can be used to remove the listener when no longer needed.
     */
    fun listenToUserNotifications(userId: String, onUpdate: (List<Notification>) -> Unit): ListenerRegistration {
        return notificationsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { notificationListDoc, error ->
                if (error != null) return@addSnapshotListener
                if (notificationListDoc != null) {
                    val list = notificationListDoc.documents.mapNotNull { notificationDoc ->
                        notificationDoc.toObject(Notification::class.java)?.copy(id = notificationDoc.id)
                    }
                    onUpdate(list)
                }
            }
    }
}
