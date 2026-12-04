package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.ui.TrainersUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TrainersViewModel(
    private val trainerRepository: TrainerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainersUiState())
    val uiState: StateFlow<TrainersUiState> = _uiState.asStateFlow()

    init {
        loadTrainers()
    }

    fun loadTrainers() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            when (val result = trainerRepository.getTrainers(page = 1)) {
                is ApiResult.Success -> {
                    val response = result.data

                    _uiState.value = _uiState.value.copy(
                        trainers = response.data,
                        currentPage = response.meta.current_page,
                        lastPage = response.meta.last_page,
                        isLoading = false,
                        errorMessage = null
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isRefreshing = true,
                errorMessage = null
            )

            when (val result = trainerRepository.getTrainers(page = 1)) {
                is ApiResult.Success -> {
                    val response = result.data
                    _uiState.value = _uiState.value.copy(
                        trainers = response.data,
                        currentPage = response.meta.current_page,
                        lastPage = response.meta.last_page,
                        isRefreshing = false,
                        errorMessage = null
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isRefreshing = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (state.isLoadingMore || state.currentPage >= state.lastPage) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingMore = true)
            when (val result = trainerRepository.getTrainers(page = state.currentPage + 1)) {
                is ApiResult.Success -> {
                    val page = result.data
                    _uiState.value = _uiState.value.copy(
                        trainers = (_uiState.value.trainers + page.data).distinctBy { it.id },
                        currentPage = page.meta.current_page,
                        lastPage = page.meta.last_page,
                        isLoadingMore = false
                    )
                }
                is ApiResult.Error -> _uiState.value = _uiState.value.copy(isLoadingMore = false, errorMessage = result.message)
            }
        }
    }

    fun onQueryChange(value: String) {
        _uiState.value = _uiState.value.copy(query = value)
    }

    fun visibleTrainers(): List<TrainerDto> {
        val query = _uiState.value.query.trim()

        if (query.isBlank()) return _uiState.value.trainers

        return _uiState.value.trainers.filter { trainer ->
            trainer.name.contains(query, ignoreCase = true) ||
                    trainer.region.contains(query, ignoreCase = true)
        }
    }
    companion object {
        fun factory(
            repository: TrainerRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(TrainersViewModel::class.java)) {
                        return TrainersViewModel(repository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }
}
