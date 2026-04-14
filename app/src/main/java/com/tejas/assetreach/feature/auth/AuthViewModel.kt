package com.tejas.assetreach.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.messaging.FirebaseMessaging
import com.tejas.assetreach.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val isAuthenticated: Boolean = false,
    val error: String? = null,
    val resetEmailSent: Boolean = false,
    val registrationSuccess: Boolean = false
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Check if user is already logged in
        viewModelScope.launch {
            authRepository.authStateFlow().collect { user ->
                _uiState.update {
                    it.copy(isAuthenticated = user != null)
                }
            }
        }
    }

    fun signIn(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(error = "Please fill in all fields") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.signIn(email.trim(), password)
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(isLoading = false, isAuthenticated = true, error = null)
                    }
                    // Fetch and store FCM token on successful login
                    FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                        viewModelScope.launch {
                            authRepository.updateFcmToken(user.uid, token)
                        }
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = mapFirebaseError(exception)
                        )
                    }
                }
            )
        }
    }

    fun signUp(name: String, email: String, password: String, confirmPassword: String, phone: String = "") {
        when {
            name.isBlank() || email.isBlank() || password.isBlank() -> {
                _uiState.update { it.copy(error = "Please fill in all fields") }
                return
            }
            password != confirmPassword -> {
                _uiState.update { it.copy(error = "Passwords do not match") }
                return
            }
            password.length < 6 -> {
                _uiState.update { it.copy(error = "Password must be at least 6 characters") }
                return
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _uiState.update { it.copy(error = "Please enter a valid email address") }
                return
            }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.signUp(name.trim(), email.trim(), password, phone.trim())
            result.fold(
                onSuccess = { user ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registrationSuccess = true,
                            isAuthenticated = true,
                            error = null
                        )
                    }
                    // Fetch and store FCM token on successful registration
                    FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                        viewModelScope.launch {
                            authRepository.updateFcmToken(user.uid, token)
                        }
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = mapFirebaseError(exception)
                        )
                    }
                }
            )
        }
    }

    fun sendPasswordResetEmail(email: String) {
        if (email.isBlank()) {
            _uiState.update { it.copy(error = "Please enter your email address") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val result = authRepository.sendPasswordResetEmail(email.trim())
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(isLoading = false, resetEmailSent = true, error = null)
                    }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = mapFirebaseError(exception)
                        )
                    }
                }
            )
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.update { AuthUiState() }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun resetState() {
        _uiState.update { it.copy(resetEmailSent = false, registrationSuccess = false, error = null) }
    }

    private fun mapFirebaseError(exception: Throwable): String {
        return when {
            exception.message?.contains("INVALID_LOGIN_CREDENTIALS") == true ||
            exception.message?.contains("INVALID_EMAIL") == true ->
                "Invalid email or password"
            exception.message?.contains("USER_NOT_FOUND") == true ->
                "No account found with this email"
            exception.message?.contains("EMAIL_ALREADY_IN_USE") == true ->
                "An account already exists with this email"
            exception.message?.contains("WEAK_PASSWORD") == true ->
                "Password is too weak. Use at least 6 characters"
            exception.message?.contains("NETWORK") == true ->
                "Network error. Please check your connection"
            exception.message?.contains("TOO_MANY_REQUESTS") == true ->
                "Too many attempts. Please try again later"
            else -> exception.message ?: "An unexpected error occurred"
        }
    }
}
