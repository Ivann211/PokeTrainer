package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.ui.TrainerDetailUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TrainerDetailViewModel(
    private val trainerId: Int,
    private val trainerRepository: TrainerRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrainerDetailUiState())
    val uiState: StateFlow<TrainerDetailUiState> = _uiState.asStateFlow()

    init {
        loadTrainer()
    }

    fun loadTrainer() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            when (val result = trainerRepository.getTrainer(trainerId)) {
                is ApiResult.Success -> {
                    val trainer: TrainerDto = result.data.data
                    val loggedInTrainerId = tokenManager.trainerId.first()

                    _uiState.value = TrainerDetailUiState(
                        trainer = trainer,
                        isLoading = false,
                        isMyTrainer = loggedInTrainerId == trainer.id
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
    companion object {
        fun factory(
            trainerId: Int,
            repository: TrainerRepository,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(TrainerDetailViewModel::class.java)) {
                        return TrainerDetailViewModel(
                            trainerId,
                            repository,
                            tokenManager
                        ) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }
}