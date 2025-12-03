package com.example.civicapp2.uis.views.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.civicapp2.data.models.User
import com.example.civicapp2.data.models.UserRole
import com.example.civicapp2.data.repositories.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * UI state for authentication-related screens.
 */
data class AuthUiState(
    val isLoading: Boolean = false,        // True when an operation is in progress
    val currentUser: User? = null,         // Currently authenticated user
    val error: String? = null,             // Error message for display
    val resetPasswordMessage: String? = null // Message after requesting password reset
)

/**
 * ViewModel responsible for handling authentication logic, including login, signup,
 * sign out, password reset, and loading the current user profile.
 */
class AuthViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow() // Exposed read-only state

    /**
     * Loads the currently authenticated user's profile.
     */
    fun loadCurrentUser() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = userRepository.getCurrentUserProfile()
            _uiState.value = result.fold(
                onSuccess = { user -> AuthUiState(isLoading = false, currentUser = user) },
                onFailure = { e -> AuthUiState(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Signs in a user with the given email and password.
     */
    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = userRepository.signIn(email, password)
            _uiState.value = result.fold(
                onSuccess = { user -> _uiState.value.copy(isLoading = false, currentUser = user) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Signs up a new user with the provided information.
     */
    fun signUp(
        email: String,
        password: String,
        name: String,
        role: UserRole,
        city: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = userRepository.signUp(email, password, name, role, city)
            _uiState.value = result.fold(
                onSuccess = { user -> _uiState.value.copy(isLoading = false, currentUser = user) },
                onFailure = { e -> _uiState.value.copy(isLoading = false, error = e.message) }
            )
        }
    }

    /**
     * Signs out the currently authenticated user.
     */
    fun signOut() {
        userRepository.signOut()
        _uiState.value = AuthUiState()
    }

    /**
     * Sends a password reset email to the given address.
     */
    fun resetPassword(email: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                error = null,
                resetPasswordMessage = null
            )

            val result = userRepository.resetPassword(email.trim())

            _uiState.value = result.fold(
                onSuccess = {
                    _uiState.value.copy(
                        isLoading = false,
                        resetPasswordMessage = "Password reset email sent."
                    )
                },
                onFailure = { e ->
                    _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to send reset email"
                    )
                }
            )
        }
    }
}
