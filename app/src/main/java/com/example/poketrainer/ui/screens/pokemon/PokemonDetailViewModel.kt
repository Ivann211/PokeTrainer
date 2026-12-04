package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.data.repository.PokemonChange
import com.example.poketrainer.ui.PokemonDetailUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val pokemonRepository: PokemonRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonDetailUiState())
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val messages = _messages.asSharedFlow()
    private val _released = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val released = _released.asSharedFlow()

    init {
        loadPokemon()
        viewModelScope.launch {
            pokemonRepository.changes.collect { change ->
                if (change == PokemonChange.Saved) {
                    _messages.emit("Cambios guardados")
                    loadPokemon()
                }
            }
        }
    }

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            when (val result = pokemonRepository.getPokemon(pokemonId)) {
                is ApiResult.Success -> {
                    val pokemon = result.data
                    val loggedInTrainerId = tokenManager.trainerId.first()

                    _uiState.value = PokemonDetailUiState(
                        pokemon = pokemon,
                        isLoading = false,
                        isOwner = loggedInTrainerId == pokemon.user_id
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = if (result.code == 404) {
                            "Este Pokémon ya no existe."
                        } else {
                            result.message
                        }
                    )
                }
            }
        }
    }

    fun releasePokemon() {
        if (!_uiState.value.isOwner || _uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDeleting = true,
                errorMessage = null
            )

            when (val result = pokemonRepository.delete(pokemonId)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false
                    )
                    _released.emit(Unit)
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isDeleting = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }
    companion object {
        fun factory(
            pokemonId: Int,
            repository: PokemonRepository,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(PokemonDetailViewModel::class.java)) {
                        return PokemonDetailViewModel(
                            pokemonId,
                            repository,
                            tokenManager
                        ) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }
}
