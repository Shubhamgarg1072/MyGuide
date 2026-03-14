package com.time.applauncher.myguide.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.time.applauncher.myguide.data.model.UninstallStatus
import com.time.applauncher.myguide.data.model.UserRecord
import com.time.applauncher.myguide.data.repository.UninstallPermissionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val user: UserRecord? = null,
    val uninstallStatus: String = UninstallStatus.NONE,
    val isLoading: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: UninstallPermissionRepository,
) : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    init {
        loadUser()
    }

    private fun loadUser() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val user = repository.getUser(uid)
            _uiState.value = _uiState.value.copy(
                user = user,
                uninstallStatus = user?.uninstallStatus ?: UninstallStatus.NONE,
                isLoading = false,
            )
            // Keep UI in sync with real-time Firestore updates
            repository.observeUninstallStatus(uid).collect { status ->
                _uiState.value = _uiState.value.copy(uninstallStatus = status)
            }
        }
    }

    fun requestUninstallPermission() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repository.requestUninstallPermission(uid)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun cancelUninstallRequest() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                repository.cancelUninstallRequest(uid)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(error = e.message)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }
}
