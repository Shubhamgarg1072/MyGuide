package com.time.applauncher.myguide.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.time.applauncher.myguide.data.model.UninstallStatus
import com.time.applauncher.myguide.data.model.UserRecord
import com.time.applauncher.myguide.data.repository.UninstallPermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── State ─────────────────────────────────────────────────────────────────────
data class SettingsUiState(
    val user: UserRecord? = null,
    val uninstallStatus: String = UninstallStatus.NONE,
    val isLoading: Boolean = false,
    val error: String? = null,
)

// ── Intent ────────────────────────────────────────────────────────────────────
sealed class SettingsIntent {
    data object RequestUninstallPermission : SettingsIntent()
    data object CancelUninstallRequest : SettingsIntent()
    data object SignOut : SettingsIntent()
}

// ── Effect ────────────────────────────────────────────────────────────────────
sealed class SettingsEffect {
    data object SignedOut : SettingsEffect()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: UninstallPermissionRepository,
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SettingsEffect>()
    val effect: SharedFlow<SettingsEffect> = _effect.asSharedFlow()

    init {
        loadUser()
    }

    fun onIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.RequestUninstallPermission -> requestUninstallPermission()
            is SettingsIntent.CancelUninstallRequest     -> cancelUninstallRequest()
            is SettingsIntent.SignOut                    -> signOut()
        }
    }

    private fun loadUser() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val user = repository.getUser(uid)
            _state.value = _state.value.copy(
                user = user,
                uninstallStatus = user?.uninstallStatus ?: UninstallStatus.NONE,
                isLoading = false,
            )
            // Keep UI in sync with real-time Firestore updates
            repository.observeUninstallStatus(uid).collect { status ->
                _state.value = _state.value.copy(uninstallStatus = status)
            }
        }
    }

    private fun requestUninstallPermission() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                repository.requestUninstallPermission(uid)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun cancelUninstallRequest() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                repository.cancelUninstallRequest(uid)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    private fun signOut() {
        auth.signOut()
        viewModelScope.launch {
            _effect.emit(SettingsEffect.SignedOut)
        }
    }
}
