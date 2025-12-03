package com.example.civicapp2.uis.views.viewFactory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.civicapp2.data.repositories.MissionParticipantRepository
import com.example.civicapp2.data.repositories.MissionRepository
import com.example.civicapp2.data.repositories.UserRepository
import com.example.civicapp2.uis.views.viewModels.ParticipationViewModel

class ParticipationViewModelFactory(
    private val userRepository: UserRepository,
    private val missionRepository: MissionRepository,
    private val missionParticipantRepository: MissionParticipantRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ParticipationViewModel::class.java)) {
            return ParticipationViewModel(
                userRepository = userRepository,
                missionRepository = missionRepository,
                missionParticipantRepository = missionParticipantRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: $modelClass")
    }
}
