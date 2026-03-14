package com.time.applauncher.myguide.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.time.applauncher.myguide.data.repository.UninstallPermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class AuthState {
    data object Idle : AuthState()
    data object Loading : AuthState()
    data object Success : AuthState()
    data object VerificationEmailSent : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UninstallPermissionRepository,
) : ViewModel() {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    val isUserLoggedIn: Boolean
        get() = auth.currentUser != null && auth.currentUser?.isEmailVerified == true

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), pass).await()
                if (result.user?.isEmailVerified == true) {
                    result.user?.let { u ->
                        userRepository.createOrUpdateUser(u.uid, u.email ?: email.trim())
                    }
                    _authState.value = AuthState.Success
                } else {
                    auth.signOut()
                    _authState.value = AuthState.Error(
                        "Email not verified. Please check your inbox or resend the verification email."
                    )
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed.")
            }
        }
    }

    fun signUp(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty.")
            return
        }

        if (pass.length < 6) {
            _authState.value = AuthState.Error("Password must be at least 6 characters.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email.trim(), pass).await()
                result.user?.sendEmailVerification()?.await()
                auth.signOut()
                _authState.value = AuthState.VerificationEmailSent
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign up failed.")
            }
        }
    }

    fun resendVerificationEmail(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty.")
            return
        }

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), pass).await()
                result.user?.sendEmailVerification()?.await()
                auth.signOut()
                _authState.value = AuthState.VerificationEmailSent
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to resend verification email.")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}
