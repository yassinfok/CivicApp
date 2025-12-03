package com.example.civicapp2.uis.views.viewFactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.civicapp2.data.repositories.NotificationRepository
import com.example.civicapp2.data.repositories.UserRepository
import com.example.civicapp2.uis.views.viewModels.NotificationsViewModel

class NotificationsViewModelFactory(
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotificationsViewModel::class.java)) {
            return NotificationsViewModel(
                userRepository = userRepository,
                notificationRepository = notificationRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
    }
}
