package com.example.civicapp2.uis.views.viewFactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.civicapp2.data.repositories.MissionParticipantRepository
import com.example.civicapp2.data.repositories.MissionRepository
import com.example.civicapp2.data.repositories.UserRepository
import com.example.civicapp2.uis.views.viewModels.MissionViewModel

class MissionViewModelFactory(
    private val missionRepository: MissionRepository,
    private val missionParticipantRepository: MissionParticipantRepository,
    private val userRepository: UserRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MissionViewModel::class.java)) {
            return MissionViewModel(
                missionRepository = missionRepository,
                missionParticipantRepository = missionParticipantRepository,
                userRepository = userRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
    }
}
