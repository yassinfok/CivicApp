package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.Mission
import com.example.civicapp2.data.models.MissionParticipant
import com.example.civicapp2.data.models.User
import com.example.civicapp2.data.repositories.MissionParticipantRepository
import com.example.civicapp2.data.repositories.MissionRepository
import com.example.civicapp2.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for mission-related screens.
 */
data class MissionsUiState(
    val isLoading: Boolean = false,                     // True when loading missions or participants
    val missions: List<Mission> = emptyList(),          // List of missions
    val selectedMission: Mission? = null,               // Currently selected mission
    val error: String? = null,                          // General error message

    val isUserParticipating: Boolean? = null,           // Whether current user is participating in selected mission

    val participants: List<MissionParticipant> = emptyList(), // Participants of selected mission
    val participantsIsLoading: Boolean = false,        // Loading state for participants
    val participantsError: String? = null              // Error loading participants
)

/**
 * ViewModel managing missions, participation, and participants.
 */
class MissionViewModel(
    private val missionRepository: MissionRepository,
    private val missionParticipantRepository: MissionParticipantRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MissionsUiState())
    val uiState = _uiState.asStateFlow() // Exposed read-only state

    /**
     * Sets initial participation state for selected mission.
     */
    fun setInitialParticipation(isParticipating: Boolean) {
        _uiState.value = _uiState.value.copy(isUserParticipating = isParticipating)
    }

    /**
     * Loads all open missions available for participation.
     */
    fun loadOpenMissions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = missionRepository.getOpenMissions()
            _uiState.value = result.fold(
                onSuccess = { list -> _uiState.value.copy(isLoading = false, missions = list) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Selects a mission for viewing or interacting.
     */
    fun selectMission(mission: Mission) {
        _uiState.value = _uiState.value.copy(selectedMission = mission)
    }

    /**
     * Loads details for a specific mission by ID.
     */
    fun loadMissionDetails(missionId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = missionRepository.getMissionById(missionId)
            _uiState.value = result.fold(
                onSuccess = { mission -> _uiState.value.copy(isLoading = false, selectedMission = mission) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Joins the current user to the selected mission.
     */
    fun joinSelectedMission() {
        val mission = _uiState.value.selectedMission ?: return
        val uid = userRepository.getCurrentAuthUser()?.uid ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = missionParticipantRepository.joinMission(mission.id, uid)
            _uiState.value = result.fold(
                onSuccess = { _uiState.value.copy(isLoading = false, isUserParticipating = true) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Removes the current user from the selected mission.
     */
    fun leaveSelectedMission() {
        val mission = _uiState.value.selectedMission ?: return
        val uid = userRepository.getCurrentAuthUser()?.uid ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = missionParticipantRepository.leaveMission(mission.id, uid)
            _uiState.value = result.fold(
                onSuccess = { _uiState.value.copy(isLoading = false, isUserParticipating = false) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Loads all missions organized by the current user.
     */
    fun loadOrganizerMissions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val uid = userRepository.getCurrentAuthUser()?.uid
            if (uid == null) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Not authenticated")
                return@launch
            }
            val result = missionRepository.getMissionsByOrganizer(uid)
            _uiState.value = result.fold(
                onSuccess = { list -> _uiState.value.copy(isLoading = false, missions = list) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Deletes the currently selected mission.
     */
    fun deleteSelectedMission(onSuccess: () -> Unit = {}) {
        val mission = _uiState.value.selectedMission ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = missionRepository.deleteMission(mission.id)
            result
                .onSuccess {
                    val remaining = _uiState.value.missions.filterNot { it.id == mission.id }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        missions = remaining,
                        selectedMission = null
                    )
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.message)
                }
        }
    }

    /**
     * Updates a mission as its organizer.
     */
    fun updateMissionFromOrganizer(
        missionId: String,
        mission: Mission,
        onSuccess: (Mission) -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = missionRepository.updateMission(missionId, mission)
            result
                .onSuccess { updated ->
                    val updatedList = _uiState.value.missions.map { if (it.id == missionId) updated else it }
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        missions = updatedList,
                        selectedMission = updated
                    )
                    onSuccess(updated)
                }
                .onFailure { e -> _uiState.value = _uiState.value.copy(isLoading = false, error = e.message) }
        }
    }

    /**
     * Creates a new mission as the organizer.
     */
    fun createMissionAsOrganizer(missionFromForm: Mission, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val uid = userRepository.getCurrentAuthUser()?.uid ?: run {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Not authenticated")
                return@launch
            }
            val result = missionRepository.createMission(
                title = missionFromForm.title,
                description = missionFromForm.description,
                organizerId = uid,
                location = missionFromForm.location,
                beginDate = missionFromForm.beginDate,
                endDate = missionFromForm.endDate,
                maxParticipants = missionFromForm.maxParticipants,
            )
            _uiState.value = result.fold(
                onSuccess = { created -> _uiState.value.copy(isLoading = false, missions = _uiState.value.missions + created) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
            if (result.isSuccess) onSuccess()
        }
    }

    /**
     * Loads participants for a specific mission.
     */
    fun loadParticipantsForMission(missionId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(participantsIsLoading = true, participantsError = null)
            val result = missionParticipantRepository.getParticipantsForMission(missionId)
            _uiState.value = result.fold(
                onSuccess = { list -> _uiState.value.copy(participantsIsLoading = false, participants = list) },
                onFailure = { e -> _uiState.value.copy(participantsIsLoading = false, participantsError = e.message) }
            )
        }
    }

    /**
     * Kicks a participant from a mission.
     */
    fun kickParticipantFromMission(missionId: String, participantId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(participantsIsLoading = true, participantsError = null)
            val result = missionParticipantRepository.leaveMission(missionId, participantId)
            result
                .onSuccess {
                    val updatedParticipants = _uiState.value.participants.filter { it.userId != participantId }
                    _uiState.value = _uiState.value.copy(participants = updatedParticipants, participantsIsLoading = false)
                }
                .onFailure { e -> _uiState.value = _uiState.value.copy(participantsIsLoading = false, participantsError = e.message) }
        }
    }

    /**
     * Fetches the owner of a mission.
     */
    fun getUserByMissionId(missionId: String, onResult: (User?) -> Unit) {
        viewModelScope.launch {
            val result = missionRepository.getMissionOwner(missionId)
            onResult(result.getOrNull())
        }
    }

    /**
     * Checks if the current connected user owns a mission.
     */
    fun isMissionOwnedCurrentConnectedUser(missionId: String, userId: String?, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val missionResult = missionRepository.getMissionById(missionId)
            missionResult
                .onSuccess { mission -> onResult(mission.organizerId == userId) }
                .onFailure { _ -> onResult(false) }
        }
    }

    /**
     * Compares two user IDs.
     */
    fun comapreUsers(connectedUserId: String, userId: String?): Boolean {
        return connectedUserId == userId
    }
}
