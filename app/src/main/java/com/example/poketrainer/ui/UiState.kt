package com.example.poketrainer.ui

import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String, val code: Int? = null) : UiState<Nothing>
}

data class PokemonDetailUiState(
    val pokemon: PokemonDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isOwner: Boolean = false,
    val isDeleting: Boolean = false
)

data class PokemonFormUiState(
    val nombre: String = "",
    val tipo: String = "",
    val nivel: Int = 5,
    val original: PokemonDto? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val hasChanges: Boolean = false,
    val savedPokemonId: Int? = null,
    val savedPokemonName: String = "",
    val typeUpdated: Boolean = false
)

data class TrainersUiState(
    val trainers: List<TrainerDto> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val currentPage: Int = 1,
    val lastPage: Int = 1,
    val query: String = "",
    val isLoadingMore: Boolean = false
)

data class TrainerDetailUiState(
    val trainer: TrainerDto? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isMyTrainer: Boolean = false
)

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
