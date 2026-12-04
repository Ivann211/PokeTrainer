package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.UpdatePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.ui.PokemonFormUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonUpdateViewModel(
    private val pokemonId: Int,
    private val pokemonRepository: PokemonRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonFormUiState(isLoading = true))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    init {
        loadPokemon()
    }

    fun loadPokemon() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            when (val result = pokemonRepository.getPokemon(pokemonId)) {
                is ApiResult.Success -> showPokemon(result.data)

                is ApiResult.Error -> {
                    val message = if (result.code == 403) {
                        "No puedes editar un Pokémon de otro entrenador."
                    } else {
                        result.message
                    }

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                }
            }
        }
    }

    private fun showPokemon(pokemon: PokemonDto) {
        _uiState.value = PokemonFormUiState(
            nombre = pokemon.nombre,
            tipo = pokemon.tipo,
            nivel = pokemon.nivel,
            original = pokemon,
            isLoading = false
        )
    }

    fun onNombreChange(value: String) {
        updateForm {
            copy(
                nombre = value,
                fieldErrors = fieldErrors - "nombre"
            )
        }
    }

    fun onTipoChange(value: String) {
        updateForm {
            copy(
                tipo = value,
                fieldErrors = fieldErrors - "tipo"
            )
        }
    }

    fun onNivelChange(value: Int) {
        updateForm {
            copy(
                nivel = value.coerceIn(1, 100),
                fieldErrors = fieldErrors - "nivel"
            )
        }
    }

    private fun updateForm(
        transform: PokemonFormUiState.() -> PokemonFormUiState
    ) {
        val updated = _uiState.value.transform()
        val original = updated.original

        _uiState.value = updated.copy(
            hasChanges = original != null && (
                    updated.nombre != original.nombre ||
                            updated.tipo != original.tipo ||
                            updated.nivel != original.nivel
                    )
        )
    }

    fun saveChanges() {
        val state = _uiState.value
        val original = state.original ?: return
        if (!state.hasChanges || state.isSaving) return

        val request = UpdatePokemonRequest(
            nombre = state.nombre.takeIf { it != original.nombre },
            tipo = state.tipo.takeIf { it != original.tipo },
            nivel = state.nivel.takeIf { it != original.nivel }
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                fieldErrors = emptyMap()
            )

            when (val result = pokemonRepository.update(pokemonId, request)) {
                is ApiResult.Success -> {
                    _uiState.value = PokemonFormUiState(
                        nombre = result.data.nombre,
                        tipo = result.data.tipo,
                        nivel = result.data.nivel,
                        original = result.data,
                        isSaving = false,
                        savedPokemonId = result.data.id,
                        savedPokemonName = result.data.nombre
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = if (result.code == 403) {
                            "No puedes editar un Pokémon de otro entrenador."
                        } else {
                            result.message
                        },
                        fieldErrors = result.fieldErrors.mapValues { (_, messages) ->
                            messages.firstOrNull().orEmpty()
                        }
                    )
                }
            }
        }
    }
    companion object {
        fun factory(
            pokemonId: Int,
            repository: PokemonRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(PokemonUpdateViewModel::class.java)) {
                        return PokemonUpdateViewModel(pokemonId, repository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }
}
