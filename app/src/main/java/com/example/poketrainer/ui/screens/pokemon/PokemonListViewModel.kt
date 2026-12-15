package com.example.poketrainer.ui.screens.pokemon

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.poketrainer.PokeTrainerApp
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.repository.PokemonChange
import com.example.poketrainer.data.repository.PokemonRepository
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PokemonListViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<PokemonDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<PokemonDto>>> = _uiState.asStateFlow()

    // Eventos de una sola vez (Snackbar)
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()
    private var currentPage = 1
    private var lastPage = 1
    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()
    val hasMore: Boolean get() = currentPage < lastPage

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(PokemonSortOption.ORIGINAL)
    val sortOption: StateFlow<PokemonSortOption> = _sortOption.asStateFlow()

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }

    fun onSortOptionChange(option: PokemonSortOption) {
        _sortOption.value = option
    }

    init {
        load()
        // Navigation 3 conserva este ViewModel mientras MyPokemon siga en el back stack.
        // En lugar de "devolver resultados" entre pantallas, se escuchan los cambios del repositorio.
        viewModelScope.launch {
            repository.changes.collect { change ->
                when (change) {
                    PokemonChange.Saved -> load()
                    is PokemonChange.Released -> removeLocal(change.id)
                }
            }
        }
    }

    fun load() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = when (val result = repository.getMyPokemon()) {
                is ApiResult.Success -> {
                    currentPage = result.data.meta.current_page
                    lastPage = result.data.meta.last_page
                    UiState.Success(result.data.data)
                }
                is ApiResult.Error -> UiState.Error(result.message, result.code)
            }
        }
    }

    fun retry(){
        load()
    }

    fun loadNextPage() {
        if (_isLoadingMore.value || !hasMore) return
        viewModelScope.launch {
            _isLoadingMore.value = true
            when (val result = repository.getMyPokemon(currentPage + 1)) {
                is ApiResult.Success -> {
                    currentPage = result.data.meta.current_page
                    lastPage = result.data.meta.last_page
                    val loaded = (_uiState.value as? UiState.Success<List<PokemonDto>>)?.data.orEmpty()
                    _uiState.value = UiState.Success((loaded + result.data.data).distinctBy { it.id })
                }
                is ApiResult.Error -> _messages.emit(result.message)
            }
            _isLoadingMore.value = false
        }
    }

    fun release(pokemon: PokemonDto) {
        viewModelScope.launch {
            when (val result = repository.delete(pokemon.id)) {
                // La tarjeta desaparece al recibir PokemonChange.Released (sin recargar la lista)
                is ApiResult.Success -> _messages.emit(pokemon.nombre + " fue liberado")
                is ApiResult.Error -> _messages.emit(result.message)
            }
        }
    }

    private fun removeLocal(id: Int) = _uiState.update { state ->
        if (state is UiState.Success) UiState.Success(state.data.filterNot { it.id == id }) else state
    }

    companion object {
        fun factory(repository: PokemonRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    if (modelClass.isAssignableFrom(PokemonListViewModel::class.java)) PokemonListViewModel(repository) as T
                    else throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
            }
    }
}
