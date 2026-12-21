package com.asistenciaqr.app.domain.result

sealed interface DomainResult<out T> {
    data class Success<T>(val data: T) : DomainResult<T>
    data class Error(val error: AppError) : DomainResult<Nothing>
}

sealed class AppError(val userMessage: String) {
    data object NetworkUnavailable : AppError("Sin conexión a internet. Verifica tu red e intenta nuevamente.")
    data object InvalidCredentials : AppError("Correo o contraseña incorrectos.")
    data object AccountDisabled : AppError("Tu cuenta está deshabilitada o no tiene perfil asignado.")
    data object PermissionDenied : AppError("No tienes permisos para realizar esta operación.")
    data object InvalidQrPayload : AppError("Código QR no reconocido por AsistenciaQR.")
    data object QrExpiredOrReplaced : AppError("El código QR ha expirado o fue reemplazado por el instructor.")
    data object SessionNotActive : AppError("La sesión no se encuentra habilitada para recibir asistencias.")
    data object NotEnrolled : AppError("No perteneces al grupo correspondiente a esta sesión.")
    data object DuplicateAttendance : AppError("Ya registraste tu asistencia en esta sesión.")
    data class ConflictUniqueField(val detail: String) : AppError(detail)
    data class ValidationError(val detail: String) : AppError(detail)
    data class Unexpected(val detail: String) : AppError(detail)
}
