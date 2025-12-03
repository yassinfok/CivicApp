package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.Mission
import com.example.civicapp2.data.repositories.MissionParticipantRepository
import com.example.civicapp2.data.repositories.MissionRepository
import com.example.civicapp2.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state representing the user's mission participations.
 */
data class ParticipationUiState(
    val isLoading: Boolean = false,          // True while loading the user's missions
    val missions: List<Mission> = emptyList(), // List of missions the user participates in
    val error: String? = null                // Error message if an operation fails
)

/**
 * ViewModel for managing the missions a user is participating in.
 */
class ParticipationViewModel(
    private val userRepository: UserRepository,
    private val missionRepository: MissionRepository,
    private val missionParticipantRepository: MissionParticipantRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ParticipationUiState())
    val uiState = _uiState.asStateFlow()  // Exposed read-only UI state

    /**
     * Loads all missions the current user is participating in.
     */
    fun loadMyMissions() {
        val uid = userRepository.getCurrentAuthUser()?.uid ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val participationsResult = missionParticipantRepository.getParticipationsForUser(uid)

            participationsResult
                .onFailure { e ->
                    // Update state with error if fetching participations fails
                    _uiState.value = ParticipationUiState(isLoading = false, error = e.message)
                }
                .onSuccess { participations ->
                    // Extract mission IDs and fetch corresponding mission details
                    val missionIds = participations.map { it.missionId }.distinct()
                    val missions = mutableListOf<Mission>()
                    for (id in missionIds) {
                        missionRepository.getMissionById(id).onSuccess { mission -> missions.add(mission) }
                    }
                    // Update state with fetched missions
                    _uiState.value = ParticipationUiState(isLoading = false, missions = missions)
                }
        }
    }
}
