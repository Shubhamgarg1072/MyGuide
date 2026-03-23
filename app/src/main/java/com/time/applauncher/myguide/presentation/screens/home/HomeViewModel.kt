package com.time.applauncher.myguide.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.time.applauncher.myguide.domain.model.Guide
import com.time.applauncher.myguide.domain.repository.GuideRepository
import com.time.applauncher.myguide.domain.usecase.GetGuidesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── State ─────────────────────────────────────────────────────────────────────
data class HomeUiState(
    val guides: List<Guide> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

// ── Intent ────────────────────────────────────────────────────────────────────
sealed class HomeIntent {
    data object Refresh : HomeIntent()
}

// ── ViewModel ─────────────────────────────────────────────────────────────────
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getGuides: GetGuidesUseCase,
    private val repository: GuideRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        observeGuides()
        onIntent(HomeIntent.Refresh)
    }

    fun onIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.Refresh -> refresh()
        }
    }

    private fun observeGuides() {
        getGuides()
            .onEach { guides -> _state.update { it.copy(guides = guides) } }
            .catch { e -> _state.update { it.copy(error = e.message) } }
            .launchIn(viewModelScope)
    }

    private fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            runCatching { repository.refreshGuides() }
                .onFailure { e -> _state.update { it.copy(error = e.message) } }
            _state.update { it.copy(isLoading = false) }
        }
    }
}
