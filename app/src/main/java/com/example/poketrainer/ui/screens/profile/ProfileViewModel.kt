package com.example.poketrainer.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.local.TokenManager
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.data.remote.dto.UpdateTrainerRequest
import com.example.poketrainer.data.repository.TrainerRepository
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.ui.ProfileUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val trainerRepository: TrainerRepository,
    private val tokenManager: TokenManager,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private var trainerId: Int? = null

    private var originalName = ""
    private var originalEmail = ""
    private var originalRegion = ""

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            val id = tokenManager.trainerId.first()

            if (id == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "No se encontró la sesión."
                )
                return@launch
            }

            trainerId = id

            when (val result = trainerRepository.getTrainer(id)) {
                is ApiResult.Success -> showTrainer(result.data.data)
                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }

    private fun showTrainer(trainer: TrainerDto) {
        originalName = trainer.name
        originalEmail = trainer.email
        originalRegion = trainer.region

        _uiState.value = _uiState.value.copy(
            trainer = trainer,
            name = trainer.name,
            email = trainer.email,
            region = trainer.region,
            isLoading = false,
            errorMessage = null,
            fieldErrors = emptyMap()
        )
    }

    fun onNameChange(value: String) {
        _uiState.value = _uiState.value.copy(
            name = value,
            fieldErrors = _uiState.value.fieldErrors - "name"
        )
    }

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(
            email = value,
            fieldErrors = _uiState.value.fieldErrors - "email"
        )
    }

    fun onRegionChange(value: String) {
        _uiState.value = _uiState.value.copy(region = value)
    }

    fun saveChanges() {
        val state = _uiState.value
        val id = trainerId ?: return

        val request = UpdateTrainerRequest(
            name = state.name.takeIf { it != originalName },
            email = state.email.takeIf { it != originalEmail },
            region = state.region.takeIf { it != originalRegion }
        )

        if (request.name == null &&
            request.email == null &&
            request.region == null
        ) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null,
                fieldErrors = emptyMap()
            )

            when (val result = trainerRepository.updateTrainer(id, request)) {
                is ApiResult.Success -> showTrainer(result.data.data)
                is ApiResult.Error -> {
                    val emailError = result.fieldErrors["email"]?.firstOrNull()

                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = result.message,
                        fieldErrors = if (emailError != null) {
                            mapOf("email" to emailError)
                        } else {
                            emptyMap()
                        }
                    )
                }
            }

            _uiState.value = _uiState.value.copy(isSaving = false)
        }
    }

    fun logout() {
        viewModelScope.launch {
            runCatching { authRepository.logout() }
            runCatching { tokenManager.clear() }

            _uiState.value = _uiState.value.copy(sessionClosed = true)
        }
    }

    fun deleteAccount() {
        val id = trainerId ?: return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSaving = true,
                errorMessage = null
            )

            when (val result = trainerRepository.deleteTrainer(id)) {
                is ApiResult.Success -> {
                    tokenManager.clear()
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        sessionClosed = true
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = result.message
                    )
                }
            }
        }
    }
    companion object {
        fun factory(
            repository: TrainerRepository,
            tokenManager: TokenManager,
            authRepository: AuthRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                        return ProfileViewModel(repository, tokenManager, authRepository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }
}
