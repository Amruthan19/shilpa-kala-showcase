package com.example.shilpa_kalashowcase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shilpa_kalashowcase.model.UserProfile
import com.example.shilpa_kalashowcase.repository.FirebaseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Authenticated(val user: UserProfile?) : AuthState()
    data class Error(val message: String) : AuthState()
    object NeedsOnboarding : AuthState()
}

class AuthViewModel : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    // ── Google Sign-In ────────────────────────────────────────────────────────
    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = FirebaseRepository.signInWithGoogle(idToken)
            result.onSuccess { profile ->
                if (profile == null) {
                    _authState.value = AuthState.NeedsOnboarding
                } else {
                    _authState.value = AuthState.Authenticated(profile)
                }
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "Login failed")
            }
        }
    }

    // ── Email Registration ────────────────────────────────────────────────────
    fun registerWithEmail(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = FirebaseRepository.registerWithEmail(email, password)
            result.onSuccess { uid ->
                // After registration, go to onboarding with uid + name pre-filled
                _authState.value = AuthState.NeedsOnboarding
            }.onFailure {
                _authState.value = AuthState.Error(
                    when {
                        it.message?.contains("email address is already") == true ->
                            "This email is already registered. Please sign in."
                        it.message?.contains("password") == true ->
                            "Password must be at least 6 characters."
                        else -> it.message ?: "Registration failed"
                    }
                )
            }
        }
    }

    // ── Email Sign-In ─────────────────────────────────────────────────────────
    fun signInWithEmail(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = FirebaseRepository.signInWithEmail(email, password)
            result.onSuccess { profile ->
                if (profile == null) {
                    _authState.value = AuthState.NeedsOnboarding
                } else {
                    _authState.value = AuthState.Authenticated(profile)
                }
            }.onFailure {
                _authState.value = AuthState.Error(
                    when {
                        it.message?.contains("no user record") == true ->
                            "No account found with this email."
                        it.message?.contains("password is invalid") == true ->
                            "Incorrect password. Please try again."
                        it.message?.contains("badly formatted") == true ->
                            "Please enter a valid email address."
                        else -> it.message ?: "Sign-in failed"
                    }
                )
            }
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        updateProfile(profile)
    }

    fun updateProfile(profile: UserProfile) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val result = FirebaseRepository.saveUserProfile(profile)
            result.onSuccess {
                _authState.value = AuthState.Authenticated(profile)
            }.onFailure {
                _authState.value = AuthState.Error(it.message ?: "Failed to save profile")
            }
        }
    }

    fun checkCurrentUser() {
        val uid = FirebaseRepository.getCurrentUserId()
        if (uid != null) {
            viewModelScope.launch {
                val profile = FirebaseRepository.getUserProfile(uid)
                if (profile == null) {
                    _authState.value = AuthState.NeedsOnboarding
                } else {
                    _authState.value = AuthState.Authenticated(profile)
                }
            }
        }
    }
    fun resetPassword(email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = FirebaseRepository.sendPasswordResetEmail(email)
            result.onSuccess {
                onResult(true, "Password reset email sent to $email")
            }.onFailure {
                onResult(false, it.message ?: "Failed to send reset email")
            }
        }
    }
    fun signOut() {
        FirebaseRepository.signOut()
        _authState.value = AuthState.Idle
    }

    fun clearError() {
        _authState.value = AuthState.Idle
    }
}