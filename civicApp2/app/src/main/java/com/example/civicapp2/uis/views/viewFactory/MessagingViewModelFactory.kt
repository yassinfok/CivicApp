package com.example.civicapp2.uis.views.viewFactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.civicapp2.data.repositories.ConversationRepository
import com.example.civicapp2.data.repositories.MessageRepository
import com.example.civicapp2.data.repositories.NotificationRepository
import com.example.civicapp2.data.repositories.UserRepository
import com.example.civicapp2.uis.views.viewModels.MessagingViewModel

class MessagingViewModelFactory(
    private val userRepository: UserRepository,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val notificationRepository: NotificationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MessagingViewModel::class.java)) {
            return MessagingViewModel(
                userRepository = userRepository,
                conversationRepository = conversationRepository,
                messageRepository = messageRepository,
                notificationRepository = notificationRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
    }
}
