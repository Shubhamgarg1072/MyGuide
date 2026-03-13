package com.time.applauncher.myguide.presentation.screens.home

import com.time.applauncher.myguide.domain.model.Guide

data class HomeUiState(
    val guides: List<Guide> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
