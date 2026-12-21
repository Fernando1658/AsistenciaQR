package com.asistenciaqr.app.domain.usecase

import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.repository.AuthRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.validator.FormValidator

class SignInUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String, password: String): DomainResult<Usuario> {
        FormValidator.validarEmail(email)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarPassword(password)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        return authRepository.signIn(email.trim().lowercase(), password)
    }
}

class SendPasswordResetUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(email: String): DomainResult<Unit> {
        FormValidator.validarEmail(email)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        return authRepository.sendPasswordReset(email.trim().lowercase())
    }
}

class ValidateCurrentUserUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): DomainResult<Usuario?> = authRepository.getCurrentUserProfile()
}

class UpdateOwnProfileUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(nombreCompleto: String, especialidad: String?): DomainResult<Usuario> {
        FormValidator.validarNombre(nombreCompleto)?.let {
            return DomainResult.Error(AppError.ValidationError(it))
        }
        FormValidator.validarEspecialidad(especialidad)?.let {
            return DomainResult.Error(AppError.ValidationError(it))
        }
        return authRepository.updateOwnProfile(nombreCompleto.trim(), especialidad?.trim()?.takeIf { it.isNotEmpty() })
    }
}

class SignOutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke() = authRepository.signOut()
}
