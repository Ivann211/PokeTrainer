package com.example.poketrainer.ui.screens.auth

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poketrainer.data.ApiResult
import com.example.poketrainer.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null, //Error general, tipo un 418 o así
    val fieldErrors: Map<String, String> = emptyMap(), //Errores especificos de cada campo
    val isLoginSuccessful: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.value = _uiState.value.copy(
            email = value,
            errorMessage = null,
            fieldErrors = _uiState.value.fieldErrors - "email"
        )
    }

    fun onPasswordChange(value: String) {
        _uiState.value = _uiState.value.copy(
            password = value,
            errorMessage = null,
            fieldErrors = _uiState.value.fieldErrors - "password"
        )
    }

    fun login() {
        val state = _uiState.value

        if (state.isLoading) return

        val errors = validateFields(state.email, state.password)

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

            when (val result = authRepository.login(
                state.email.trim(),
                state.password
            )) {
                is ApiResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoginSuccessful = true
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

    fun onLoginNavigationHandled() {
        _uiState.value = _uiState.value.copy(
            isLoginSuccessful = false
        )
    }

    private fun validateFields(
        email: String,
        password: String
    ): Map<String, String> {
        val errors = mutableMapOf<String, String>()

        if (email.isBlank()) {
            errors["email"] = "El correo es obligatorio"
        } else if (!android.util.Patterns.EMAIL_ADDRESS
                .matcher(email.trim()).matches()
        ) {
            errors["email"] = "Ingresa un correo válido"
        }

        if (password.isBlank()) {
            errors["password"] = "La contraseña es obligatoria"
        }

        return errors
    }

    companion object {
        fun factory(
            authRepository: AuthRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
                        return LoginViewModel(authRepository) as T
                    }
                    throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
                }
            }
    }

}