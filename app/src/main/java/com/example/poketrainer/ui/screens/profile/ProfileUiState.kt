package com.example.poketrainer.ui.screens.profile

import com.example.poketrainer.data.remote.dto.TrainerDto

data class ProfileUiState(
    val trainer: TrainerDto? = null,
    val name: String = "",
    val email: String = "",
    val region: String = "",
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
    val sessionClosed: Boolean = false
)