package com.asistenciaqr.app.domain.usecase

import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.validator.FormValidator
import com.asistenciaqr.app.domain.validator.SessionStateMachine

class CreateSessionUseCase(private val sessionRepository: SessionRepository) {
    suspend operator fun invoke(
        grupo: Grupo,
        actorUid: String,
        actorRol: RolUsuario,
        titulo: String,
        descripcion: String,
        inicioProgramadoMs: Long,
        finProgramadoMs: Long,
        duracionMinutos: Int,
        iniciarAhora: Boolean
    ): DomainResult<SesionFormacion> {
        if (grupo.estado != EstadoGrupo.ACTIVO) {
            return DomainResult.Error(AppError.ValidationError("No se pueden crear sesiones en un grupo inactivo."))
        }
        if (actorRol != RolUsuario.ADMINISTRADOR && !grupo.tieneInstructor(actorUid)) {
            return DomainResult.Error(AppError.PermissionDenied)
        }
        FormValidator.validarSesion(titulo, inicioProgramadoMs, finProgramadoMs, duracionMinutos)?.let {
            return DomainResult.Error(AppError.ValidationError(it))
        }
        FormValidator.validarDescripcion(descripcion)?.let {
            return DomainResult.Error(AppError.ValidationError(it))
        }
        return sessionRepository.createSession(
            groupId = grupo.groupId,
            instructorUid = actorUid,
            titulo = titulo.trim(),
            descripcion = descripcion.trim(),
            inicioProgramadoMs = inicioProgramadoMs,
            finProgramadoMs = finProgramadoMs,
            duracionMinutos = duracionMinutos,
            iniciarAhora = iniciarAhora
        )
    }
}

class TransitionSessionStateUseCase(private val sessionRepository: SessionRepository) {
    suspend operator fun invoke(
        sesion: SesionFormacion,
        nuevoEstado: EstadoSesion,
        duracionMinutos: Int? = null
    ): DomainResult<SesionFormacion> {
        if (!SessionStateMachine.puedeTransicionar(sesion.estado, nuevoEstado)) {
            return DomainResult.Error(
                AppError.ValidationError("Transición de estado inválida: ${sesion.estado} → $nuevoEstado.")
            )
        }
        if (duracionMinutos != null && duracionMinutos !in 1..60) {
            return DomainResult.Error(AppError.ValidationError("La vigencia QR debe estar entre 1 y 60 minutos."))
        }
        return sessionRepository.transitionSessionState(sesion.sessionId, nuevoEstado, duracionMinutos)
    }
}

class RegenerateSessionQrUseCase(private val sessionRepository: SessionRepository) {
    suspend operator fun invoke(
        sesion: SesionFormacion,
        duracionMinutos: Int
    ): DomainResult<SesionFormacion> {
        if (sesion.estado != EstadoSesion.ACTIVA) {
            return DomainResult.Error(AppError.SessionNotActive)
        }
        if (duracionMinutos !in 1..60) {
            return DomainResult.Error(AppError.ValidationError("La vigencia QR debe estar entre 1 y 60 minutos."))
        }
        return sessionRepository.regenerateQr(sesion.sessionId, duracionMinutos)
    }
}
