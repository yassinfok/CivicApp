package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.Message
import com.example.civicapp2.data.repositories.ChatbotRepository
import com.example.civicapp2.data.repositories.ConversationRepository
import com.example.civicapp2.data.repositories.MessageRepository
import com.example.civicapp2.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for chatbot screens.
 */
data class ChatUiState(
    val isLoading: Boolean = false,   // True when messages or operations are loading
    val messages: List<Message> = emptyList(), // Current conversation messages
    val error: String? = null         // Error message for display
)

/**
 * ViewModel that manages communication with the chatbot.
 * Handles sending user messages, receiving bot replies, and managing message history.
 */
class ChatViewModel(
    private val userRepository: UserRepository,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val chatbotRepository: ChatbotRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState = _uiState.asStateFlow() // Exposed read-only state

    private var conversationId: String? = null  // Current conversation ID
    private var userId: String? = null          // Current authenticated user ID

    /**
     * Initializes the chatbot conversation for the current user.
     */
    fun initChat() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val authUser = userRepository.getCurrentAuthUser()
            userId = authUser?.uid
            if (userId == null) {
                _uiState.value = ChatUiState(isLoading = false, error = "Not authenticated")
                return@launch
            }

            val convoResult = conversationRepository.getOrCreateChatbotConversation(userId!!)
            convoResult
                .onFailure { e ->
                    _uiState.value = ChatUiState(
                        isLoading = false,
                        error = e.message
                    )
                }
                .onSuccess { convo ->
                    conversationId = convo.id
                    loadMessages(setLoading = false)
                }
        }
    }

    /**
     * Sends a message from the user to the chatbot and handles the bot's reply.
     */
    fun sendUserMessage(text: String) {
        val convId = conversationId ?: return
        val uid = userId ?: return
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            // Send user's message
            val userMsgResult = messageRepository.sendMessage(
                conversationId = convId,
                senderId = uid,
                receiverId = "bot",
                content = text
            )
            userMsgResult.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                return@launch
            }
            loadMessages(setLoading = false)

            // Get bot reply
            val botReplyResult = chatbotRepository.getBotReply(uid, text)
            botReplyResult.onFailure { e ->
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                return@launch
            }
            val replyText = botReplyResult.getOrNull() ?: return@launch

            // Send bot reply message
            messageRepository.sendMessage(
                conversationId = convId,
                senderId = "bot",
                receiverId = uid,
                content = replyText
            )
            loadMessages(setLoading = false)

            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    /**
     * Loads all messages for the current conversation.
     */
    private fun loadMessages(setLoading: Boolean = true) {
        val convId = conversationId ?: return
        viewModelScope.launch {
            if (setLoading) {
                _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            }

            val result = messageRepository.getMessages(convId)
            _uiState.value = result.fold(
                onSuccess = { list ->
                    _uiState.value.copy(
                        isLoading = false,
                        messages = list
                    )
                },
                onFailure = { e ->
                    _uiState.value.copy(
                        isLoading = false,
                        error = e.message
                    )
                }
            )
        }
    }
}
