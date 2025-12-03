package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.Notification
import com.example.civicapp2.data.repositories.NotificationRepository
import com.example.civicapp2.data.repositories.UserRepository
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state representing the notifications screen.
 */
data class NotificationsUiState(
    val isLoading: Boolean = false,            // True while loading notifications
    val notifications: List<Notification> = emptyList(), // List of user notifications
    val error: String? = null                  // Error message if an operation fails
)

/**
 * ViewModel for managing notifications for the current user.
 */
class NotificationsViewModel(
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState = _uiState.asStateFlow()  // Exposed read-only UI state

    // Number of unread notifications
    val unreadCount: Int get() = _uiState.value.notifications.count { !it.isRead }

    // Listener for real-time updates from Firestore
    private var listenerRegistration: ListenerRegistration? = null

    /**
     * Starts listening to real-time updates of the current user's notifications.
     */
    fun startListening() {
        val uid = userRepository.getCurrentAuthUser()?.uid ?: return

        // Remove previous listener if exists
        listenerRegistration?.remove()

        listenerRegistration = notificationRepository.listenToUserNotifications(
            userId = uid,
            onUpdate = { list ->
                _uiState.value = _uiState.value.copy(notifications = list, isLoading = false)
            }
        )
    }

    /**
     * Stops listening to real-time notification updates.
     */
    fun stopListening() {
        listenerRegistration?.remove()
        listenerRegistration = null
    }

    /**
     * Loads all notifications for the current user once.
     */
    fun loadNotifications() {
        val uid = userRepository.getCurrentAuthUser()?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = notificationRepository.getUserNotifications(uid)
            _uiState.value = result.fold(
                onSuccess = { list -> _uiState.value.copy(isLoading = false, notifications = list) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Deletes a specific notification by its ID.
     */
    fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            _uiState.value = currentState.copy(isLoading = true, error = null)

            val result = notificationRepository.deleteNotification(notificationId)
            _uiState.value = result.fold(
                onSuccess = {
                    currentState.copy(
                        isLoading = false,
                        notifications = currentState.notifications.filter { it.id != notificationId }
                    )
                },
                onFailure = { e ->
                    currentState.copy(isLoading = false, error = e.message)
                }
            )
        }
    }

    /**
     * Marks a specific notification as read.
     */
    fun markNotificationAsRead(notificationId: String) {
        viewModelScope.launch {
            val result = notificationRepository.markAsRead(notificationId)
            if (result.isFailure) {
                _uiState.value = _uiState.value.copy(error = result.exceptionOrNull()?.message)
            }
        }
    }
}
