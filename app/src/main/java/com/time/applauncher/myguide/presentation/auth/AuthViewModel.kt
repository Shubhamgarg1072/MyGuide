package com.time.applauncher.myguide.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.time.applauncher.myguide.data.repository.UninstallPermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// ── State ─────────────────────────────────────────────────────────────────────
data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val verificationEmailSent: Boolean = false,
)

// ── Intent ────────────────────────────────────────────────────────────────────
sealed class AuthIntent {
    data class Login(val email: String, val password: String) : AuthIntent()
    data class SignUp(val email: String, val password: String) : AuthIntent()
    data class ResendVerification(val email: String, val password: String) : AuthIntent()
    data object BackToLogin : AuthIntent()
    data object ClearError : AuthIntent()
}

// ── Effect ────────────────────────────────────────────────────────────────────
sealed class AuthEffect {
    data object NavigateToMain : AuthEffect()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UninstallPermissionRepository,
) : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AuthEffect>()
    val effect: SharedFlow<AuthEffect> = _effect.asSharedFlow()

    // null = Firebase hasn't resolved the session yet
    // true  = signed in with a verified email
    // false = not signed in
    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        _isLoggedIn.value = user != null && user.isEmailVerified
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Login              -> login(intent.email, intent.password)
            is AuthIntent.SignUp             -> signUp(intent.email, intent.password)
            is AuthIntent.ResendVerification -> resendVerificationEmail(intent.email, intent.password)
            is AuthIntent.BackToLogin        -> _state.value = _state.value.copy(
                verificationEmailSent = false,
                error = null,
            )
            is AuthIntent.ClearError         -> _state.value = _state.value.copy(error = null)
        }
    }

    private fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _state.value = _state.value.copy(error = "Email and password cannot be empty.")
            return
        }
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), pass).await()
                if (result.user?.isEmailVerified == true) {
                    result.user?.let { u ->
                        userRepository.createOrUpdateUser(u.uid, u.email ?: email.trim())
                    }
                    // isLoggedIn flow drives navigation; effect is a backup fast-path
                    _effect.emit(AuthEffect.NavigateToMain)
                } else {
                    auth.signOut()
                    _state.value = _state.value.copy(
                        error = "Email not verified. Please check your inbox or resend the verification email.",
                    )
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Login failed.")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun signUp(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _state.value = _state.value.copy(error = "Email and password cannot be empty.")
            return
        }
        if (pass.length < 6) {
            _state.value = _state.value.copy(error = "Password must be at least 6 characters.")
            return
        }
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email.trim(), pass).await()
                result.user?.sendEmailVerification()?.await()
                auth.signOut()
                _state.value = _state.value.copy(verificationEmailSent = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Sign up failed.")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun resendVerificationEmail(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _state.value = _state.value.copy(error = "Email and password cannot be empty.")
            return
        }
        _state.value = _state.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email.trim(), pass).await()
                result.user?.sendEmailVerification()?.await()
                auth.signOut()
                _state.value = _state.value.copy(verificationEmailSent = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "Failed to resend verification email.")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }
}
