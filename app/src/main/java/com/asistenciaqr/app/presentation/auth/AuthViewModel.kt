package com.asistenciaqr.app.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.usecase.SendPasswordResetUseCase
import com.asistenciaqr.app.domain.usecase.SignInUseCase
import com.asistenciaqr.app.domain.usecase.SignOutUseCase
import com.asistenciaqr.app.domain.usecase.UpdateOwnProfileUseCase
import com.asistenciaqr.app.domain.usecase.ValidateCurrentUserUseCase
import com.asistenciaqr.app.domain.validator.FormValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isCheckingSession: Boolean = true,
    val isLoading: Boolean = false,
    val currentUser: Usuario? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val resetSentMessage: String? = null,
    val profileSavedMessage: String? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val sendPasswordResetUseCase: SendPasswordResetUseCase,
    private val validateCurrentUserUseCase: ValidateCurrentUserUseCase,
    private val updateOwnProfileUseCase: UpdateOwnProfileUseCase,
    private val signOutUseCase: SignOutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkExistingSession()
    }

    fun checkExistingSession() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingSession = true, generalError = null) }
            when (val res = validateCurrentUserUseCase()) {
                is DomainResult.Success -> {
                    _uiState.update { it.copy(isCheckingSession = false, currentUser = res.data) }
                }
                is DomainResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCheckingSession = false,
                            currentUser = null,
                            generalError = res.error.userMessage
                        )
                    }
                }
            }
        }
    }

    fun signIn(email: String, password: String) {
        val eErr = FormValidator.validarEmail(email)
        val pErr = FormValidator.validarPassword(password)
        if (eErr != null || pErr != null) {
            _uiState.update { it.copy(emailError = eErr, passwordError = pErr, generalError = null) }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, emailError = null, passwordError = null, generalError = null)
            }
            when (val res = signInUseCase(email, password)) {
                is DomainResult.Success -> {
                    _uiState.update { it.copy(isLoading = false, currentUser = res.data, generalError = null) }
                }
                is DomainResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, currentUser = null, generalError = res.error.userMessage)
                    }
                }
            }
        }
    }

    fun sendPasswordReset(email: String) {
        val eErr = FormValidator.validarEmail(email)
        if (eErr != null) {
            _uiState.update { it.copy(emailError = eErr, resetSentMessage = null, generalError = null) }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, emailError = null, generalError = null, resetSentMessage = null)
            }
            when (val res = sendPasswordResetUseCase(email)) {
                is DomainResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            resetSentMessage = "Si el correo está registrado, recibirás un enlace de recuperación en pocos minutos."
                        )
                    }
                }
                is DomainResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = res.error.userMessage) }
                }
            }
        }
    }

    fun updateProfile(nombreCompleto: String, especialidad: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null, profileSavedMessage = null) }
            when (val res = updateOwnProfileUseCase(nombreCompleto, especialidad)) {
                is DomainResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            currentUser = res.data,
                            profileSavedMessage = "Perfil actualizado correctamente."
                        )
                    }
                }
                is DomainResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = res.error.userMessage) }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update {
            it.copy(emailError = null, passwordError = null, generalError = null, resetSentMessage = null, profileSavedMessage = null)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            signOutUseCase()
            _uiState.update { AuthUiState(isCheckingSession = false, currentUser = null) }
        }
    }
}
