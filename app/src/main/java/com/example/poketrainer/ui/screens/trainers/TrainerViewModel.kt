package com.example.poketrainer.ui.screens.trainers

import androidx.lifecycle.ViewModel
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.ui.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TrainerViewModel (private val repository: TrainerRepository): ViewModel() {
    private val _uiState = MutableStateFlow<UiState<List<TrainerDto>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<TrainerDto>>> = _uiState.asStateFlow()

}