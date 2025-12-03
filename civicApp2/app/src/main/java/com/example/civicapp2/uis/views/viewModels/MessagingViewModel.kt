package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.Message
import com.example.civicapp2.data.models.NotificationType
import com.example.civicapp2.data.models.User
import com.example.civicapp2.data.repositories.ConversationRepository
import com.example.civicapp2.data.repositories.MessageRepository
import com.example.civicapp2.data.repositories.NotificationRepository
import com.example.civicapp2.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for user messaging screens.
 */
data class MessagingUiState(
    val isLoading: Boolean = false,               // True when messages or operations are loading
    val messages: List<Message> = emptyList(),    // Current messages in selected conversation
    val error: String? = null,                    // Error message for display
    val contacts: List<User> = emptyList(),       // List of users for messaging
    val contactsIsLoading: Boolean = false,       // Loading state for contacts
    val contactsError: String? = null             // Error loading contacts
)

/**
 * ViewModel that handles user-to-user messaging.
 * Responsible for conversations, sending messages, notifications, and loading contacts.
 */
class MessagingViewModel(
    private val userRepository: UserRepository,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MessagingUiState())
    val uiState = _uiState.asStateFlow() // Exposed read-only state

    private var conversationId: String? = null    // Current conversation ID
    private var currentUserId: String? = null     // Current authenticated user ID
    private var otherUserId: String? = null       // The other user in current conversation

    /**
     * Loads all contacts the current user has conversations with.
     */
    fun loadContacts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(contactsIsLoading = true, contactsError = null)

            val authUser = userRepository.getCurrentAuthUser()
            val uid = authUser?.uid
            if (uid == null) {
                _uiState.value = _uiState.value.copy(contactsIsLoading = false, contactsError = "Not authenticated")
                return@launch
            }

            val convResult = conversationRepository.getUserConversations(uid)

            convResult
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(contactsIsLoading = false, contactsError = e.message)
                }
                .onSuccess { conversations ->
                    val users = mutableListOf<User>()
                    for (convo in conversations) {
                        val otherId = if (convo.ownerId == uid) convo.otherUserId else convo.ownerId
                        if (otherId != null) {
                            userRepository.getUserById(otherId)
                                .onSuccess { user -> users.add(user) }
                                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, contactsError = e.message) }
                        }
                    }
                    _uiState.value = _uiState.value.copy(contactsIsLoading = false, contacts = users)
                }
        }
    }

    /**
     * Initializes a chat with a specific user.
     */
    fun initUserChat(otherUserId: String) {
        this.otherUserId = otherUserId

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val authUser = userRepository.getCurrentAuthUser()
            currentUserId = authUser?.uid
            if (currentUserId == null) {
                _uiState.value = MessagingUiState(error = "Not authenticated")
                return@launch
            }

            val convoResult = conversationRepository.getOrCreateUserConversation(
                currentUserId!!,
                otherUserId
            )

            convoResult
                .onFailure { e ->
                    _uiState.value = MessagingUiState(error = e.message)
                }
                .onSuccess { convo ->
                    conversationId = convo.id
                    loadMessages()
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
        }
    }

    /**
     * Sends a message to the current conversation and creates a notification for the receiver.
     */
    fun sendMessage(text: String) {
        val convId = conversationId ?: return
        val senderId = currentUserId ?: return
        val receiverId = otherUserId ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = messageRepository.sendMessage(
                conversationId = convId,
                senderId = senderId,
                receiverId = receiverId,
                content = text
            )

            result
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
                .onSuccess {
                    loadMessages()
                    _uiState.value = _uiState.value.copy(isLoading = false)

                    val sender = userRepository.getUserById(senderId)
                    val senderName = sender.getOrNull()?.name ?: "Someone"

                    notificationRepository.createNotification(
                        userId = receiverId,
                        type = NotificationType.MESSAGE_RECEIVED,
                        title = "New message from $senderName",
                        body = text.take(50),
                        conversationId = convId
                    )
                }
        }
    }

    /**
     * Reloads messages for the current conversation.
     */
    fun refresh() {
        loadMessages()
    }

    /**
     * Internal function to fetch messages for the current conversation.
     */
    private fun loadMessages() {
        val convId = conversationId ?: return
        viewModelScope.launch {
            val result = messageRepository.getMessages(convId)
            result
                .onSuccess { list ->
                    _uiState.value = _uiState.value.copy(messages = list)
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(error = e.message)
                }
        }
    }

    /**
     * Utility function to fetch a User by ID.
     */
    fun loadUserById(userId: String, onResult: (User?) -> Unit) {
        viewModelScope.launch {
            val result = userRepository.getUserById(userId)
            onResult(result.getOrNull())
        }
    }

    /**
     * Deletes a notification by its ID.
     */
    private fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(notificationId)
        }
    }

    /**
     * Resolves a conversation from a notification and navigates to it.
     */
    fun resolveConversationAndNavigate(
        conversationId: String,
        currentUserId: String,
        notificationId: String? = null,
        onNavigate: (otherUserId: String, otherUserName: String) -> Unit,
        onNotificationDeleted: (() -> Unit)? = null
    ) {
        viewModelScope.launch {
            val result = conversationRepository.getConversationById(conversationId)
            result
                .onSuccess { conversation ->
                    val otherUserId = if (conversation.ownerId == currentUserId)
                        conversation.otherUserId else conversation.ownerId

                    if (otherUserId != null) {
                        userRepository.getUserById(otherUserId)
                            .onSuccess { user ->
                                onNavigate(otherUserId, user.name)
                                notificationId?.let { id ->
                                    deleteNotification(id)
                                    onNotificationDeleted?.invoke()
                                }
                            }
                            .onFailure {
                                onNavigate(otherUserId, "Unknown")
                                notificationId?.let { id ->
                                    deleteNotification(id)
                                    onNotificationDeleted?.invoke()
                                }
                            }
                    }
                }
        }
    }
}
