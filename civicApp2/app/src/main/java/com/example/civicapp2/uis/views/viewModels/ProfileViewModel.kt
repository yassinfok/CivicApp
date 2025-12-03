package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.User
import com.example.civicapp2.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state representing the user's profile.
 */
data class ProfileUiState(
    val isLoading: Boolean = false,   // True while loading or updating profile
    val user: User? = null,           // The current user's profile
    val error: String? = null,        // Error message if an operation fails
    val deleteSuccess: Boolean = false // True if the account was successfully deleted
)

/**
 * ViewModel for managing the current user's profile.
 */
class ProfileViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()  // Exposed read-only UI state

    /**
     * Loads the current user's profile from the repository.
     */
    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = userRepository.getCurrentUserProfile()
            _uiState.value = result.fold(
                onSuccess = { user -> _uiState.value.copy(isLoading = false, user = user) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Updates the current user's profile.
     *
     * @param updated The updated user information.
     */
    fun updateProfile(updated: User) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = userRepository.updateUserProfile(updated)
            _uiState.value = result.fold(
                onSuccess = { _uiState.value.copy(isLoading = false, user = updated) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Deletes the current user's account and logs them out.
     */
    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val ok = userRepository.deleteCurrentUserAndLogout()

            _uiState.value = if (ok) {
                ProfileUiState(
                    isLoading = false,
                    user = null,
                    deleteSuccess = true
                )
            } else {
                _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to delete account"
                )
            }
        }
    }

    /**
     * Fetches a user by their ID.
     *
     * @param userId The ID of the user to fetch.
     * @param onResult Callback returning a Result<User>.
     */
    fun getUserById(userId: String, onResult: (Result<User>) -> Unit) {
        viewModelScope.launch {
            val result = try {
                userRepository.getUserById(userId)
            } catch (e: Exception) {
                Result.failure<User>(e)
            }
            onResult(result)
        }
    }
}
