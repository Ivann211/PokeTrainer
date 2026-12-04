package com.example.poketrainer.ui

import com.example.poketrainer.data.remote.dto.TrainerDto
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>
}



data class TrainerDetailUiState(
    val trainer: TrainerDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isMyTrainer: Boolean = false
)