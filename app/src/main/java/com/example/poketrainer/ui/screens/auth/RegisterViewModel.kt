
package com.example.poketrainer.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.AuthRepository
import com.example.poketrainer.data.remote.dto.RegisterRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val passwordConfirmation: String = "",
    val region: String = "Kanto",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),
    val isRegisterSuccessful: Boolean = false
)

class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) {
        updateField("name") { copy(name = value) }
    }

    fun onEmailChange(value: String) {
        updateField("email") { copy(email = value) }
    }

    fun onPasswordChange(value: String) {
        updateField("password") { copy(password = value) }
    }

    fun onPasswordConfirmationChange(value: String) {
        updateField("password_confirmation") {
            copy(passwordConfirmation = value)
        }
    }

    fun onRegionChange(value: String) {
        updateField("region") { copy(region = value) }
    }

    fun register() {
        val state = _uiState.value

        if (state.isLoading) return

        val errors = validateFields(state)

        if (errors.isNotEmpty()) {
            _uiState.value = state.copy(
                fieldErrors = errors,
                errorMessage = null
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                fieldErrors = emptyMap()
            )

            val request = RegisterRequest(
                name = state.name.trim(),
                email = state.email.trim(),
                password = state.password,
                password_confirmation = state.passwordConfirmation,
                region = state.region
            )

            when (val result = authRepository.register(request)) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isRegisterSuccessful = true
                    )
                }

                is ApiResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message,
                        fieldErrors = result.fieldErrors.mapValues {
                            it.value.firstOrNull().orEmpty()
                        }
                    )
                }
            }
        }
    }

    fun onRegisterNavigationHandled() {
        _uiState.value = _uiState.value.copy(
            isRegisterSuccessful = false
        )
    }

    private fun validateFields(state: RegisterUiState): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        if (state.name.isBlank()) {
            errors["name"] = "El nombre es obligatorio"
        }

        if (state.email.isBlank()) {
            errors["email"] = "El correo es obligatorio"
        } else if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(state.email.trim()).matches()
        ) {
            errors["email"] = "Ingresa un correo válido"
        }

        if (state.password.isBlank()) {
            errors["password"] = "La contraseña es obligatoria"
        }

        if (state.passwordConfirmation.isBlank()) {
            errors["password_confirmation"] =
                "Confirma tu contraseña"
        } else if (state.password != state.passwordConfirmation) {
            errors["password_confirmation"] =
                "Las contraseñas no coinciden"
        }

        return errors
    }

    private fun updateField(
        field: String,
        update: RegisterUiState.() -> RegisterUiState
    ) {
        _uiState.value = _uiState.value.update().copy(
            errorMessage = null,
            fieldErrors = _uiState.value.fieldErrors - field
        )
    }

    companion object {
        fun factory(repository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) RegisterViewModel(repository) as T
                    else throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
            }
    }
}
