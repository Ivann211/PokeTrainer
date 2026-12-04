package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.StorePokemonRequest
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.ui.PokemonFormUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonCreateViewModel(private val repository: PokemonRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(PokemonFormUiState(nivel = 1))
    val uiState: StateFlow<PokemonFormUiState> = _uiState.asStateFlow()

    fun onNombreChange(value: String) = update { copy(nombre = value.take(255), fieldErrors = fieldErrors - "nombre") }
    fun onTipoChange(value: String) = update { copy(tipo = value, fieldErrors = fieldErrors - "tipo") }
    fun onNivelChange(value: Int) = update { copy(nivel = value.coerceIn(1, 100), fieldErrors = fieldErrors - "nivel") }

    fun create() {
        val state = _uiState.value
        if (state.isSaving) return
        val errors = buildMap {
            if (state.nombre.isBlank()) put("nombre", "El nombre es obligatorio")
            if (state.tipo.isBlank()) put("tipo", "El tipo es obligatorio")
            if (state.nivel !in 1..100) put("nivel", "El nivel debe estar entre 1 y 100")
        }
        if (errors.isNotEmpty()) {
            _uiState.value = state.copy(fieldErrors = errors)
            return
        }
        viewModelScope.launch {
            _uiState.value = state.copy(isSaving = true, errorMessage = null, fieldErrors = emptyMap())
            when (val result = repository.create(StorePokemonRequest(state.nombre.trim(), state.tipo.trim(), state.nivel))) {
                is ApiResult.Success -> _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    savedPokemonId = result.data.id,
                    savedPokemonName = result.data.nombre,
                    typeUpdated = !result.data.tipo.equals(state.tipo.trim(), ignoreCase = true)
                )
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = result.message,
                    fieldErrors = result.fieldErrors.mapValues { it.value.firstOrNull().orEmpty() }
                )
            }
        }
    }

    private fun update(block: PokemonFormUiState.() -> PokemonFormUiState) {
        _uiState.value = _uiState.value.block()
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    if (modelClass.isAssignableFrom(PokemonCreateViewModel::class.java)) PokemonCreateViewModel(repository) as T
                    else throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
            }
    }
}
