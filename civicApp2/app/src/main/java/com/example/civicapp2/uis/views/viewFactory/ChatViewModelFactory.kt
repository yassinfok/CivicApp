package com.example.civicapp2.uis.views.viewFactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.civicapp2.data.repositories.ChatbotRepository
import com.example.civicapp2.data.repositories.ConversationRepository
import com.example.civicapp2.data.repositories.MessageRepository
import com.example.civicapp2.data.repositories.UserRepository
import com.example.civicapp2.uis.views.viewModels.ChatViewModel

class ChatViewModelFactory(
    private val userRepository: UserRepository,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val chatbotRepository: ChatbotRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(
                userRepository = userRepository,
                conversationRepository = conversationRepository,
                messageRepository = messageRepository,
                chatbotRepository = chatbotRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
    }
}
