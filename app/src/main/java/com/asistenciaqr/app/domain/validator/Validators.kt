package com.asistenciaqr.app.domain.validator

import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.QrPayload
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult

object FormValidator {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val DOC_REGEX = Regex("^[A-Za-z0-9-]{5,20}$")
    private val CODE_REGEX = Regex("^[A-Za-z0-9-]{3,30}$")

    fun validarEmail(email: String): String? {
        val clean = email.trim()
        return when {
            clean.isEmpty() -> "El correo electrónico es obligatorio."
            clean.length > 150 -> "El correo supera el máximo permitido (150 caracteres)."
            !EMAIL_REGEX.matches(clean) -> "Ingresa un correo electrónico válido."
            else -> null
        }
    }

    fun validarPassword(password: String): String? = when {
        password.isEmpty() -> "La contraseña es obligatoria."
        password.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
        else -> null
    }

    fun validarNombre(nombre: String): String? {
        val clean = nombre.trim().replace(Regex("\\s+"), " ")
        return when {
            clean.length < 3 -> "El nombre debe tener al menos 3 caracteres."
            clean.length > 120 -> "El nombre no puede superar 120 caracteres."
            clean.all { it.isDigit() } -> "El nombre no puede contener solo números."
            else -> null
        }
    }

    fun validarEspecialidad(especialidad: String?): String? {
        val clean = especialidad?.trim().orEmpty()
        return if (clean.length > 100) "La especialidad no puede superar 100 caracteres." else null
    }

    fun validarDescripcion(descripcion: String?): String? {
        val clean = descripcion?.trim().orEmpty()
        return if (clean.length > 300) "La descripción no puede superar 300 caracteres." else null
    }

    fun validarDocumento(documento: String): String? {
        val clean = documento.trim()
        return when {
            clean.isEmpty() -> "El documento es obligatorio."
            !DOC_REGEX.matches(clean) -> "Documento inválido (5 a 20 caracteres alfanuméricos o guion)."
            else -> null
        }
    }

    fun validarCodigoGrupo(codigo: String): String? {
        val clean = codigo.trim().uppercase()
        return when {
            clean.isEmpty() -> "El código/ficha del grupo es obligatorio."
            !CODE_REGEX.matches(clean) -> "Código inválido (3 a 30 caracteres alfanuméricos o guion)."
            else -> null
        }
    }

    fun validarSesion(
        titulo: String,
        inicioMs: Long,
        finMs: Long,
        duracionMinutos: Int
    ): String? {
        val cleanTitle = titulo.trim()
        return when {
            cleanTitle.length < 3 || cleanTitle.length > 120 ->
                "El tema de la sesión debe tener entre 3 y 120 caracteres."
            finMs <= inicioMs ->
                "La hora de finalización debe ser posterior a la hora de inicio."
            duracionMinutos !in 1..60 ->
                "La vigencia del código QR debe estar entre 1 y 60 minutos."
            else -> null
        }
    }

    fun validarRangoFechas(desdeMs: Long, hastaMs: Long): String? =
        if (hastaMs < desdeMs) "La fecha final no puede ser menor que la fecha inicial." else null
}

object SessionStateMachine {
    fun puedeTransicionar(actual: EstadoSesion, siguiente: EstadoSesion): Boolean = when (actual) {
        EstadoSesion.PROGRAMADA ->
            siguiente in setOf(EstadoSesion.PROGRAMADA, EstadoSesion.ACTIVA, EstadoSesion.CANCELADA)
        EstadoSesion.ACTIVA ->
            siguiente in setOf(EstadoSesion.ACTIVA, EstadoSesion.CERRADA, EstadoSesion.CANCELADA)
        EstadoSesion.CERRADA, EstadoSesion.CANCELADA -> false
    }
}

object QrPayloadParser {
    private val VERSION_REGEX = Regex("\"v\"\\s*:\\s*(\\d+)")
    private val STRING_FIELD_REGEX: (String) -> Regex = { key ->
        Regex("\"$key\"\\s*:\\s*\"([^\"]+)\"")
    }
    private val UUID_OR_TOKEN_REGEX = Regex("^[A-Za-z0-9-]{16,128}$")

    fun parse(rawContent: String): DomainResult<QrPayload> {
        val trimmed = rawContent.trim()
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) {
            return DomainResult.Error(AppError.InvalidQrPayload)
        }

        val version = VERSION_REGEX.find(trimmed)?.groupValues?.getOrNull(1)?.toIntOrNull()
        val sessionId = STRING_FIELD_REGEX("sessionId").find(trimmed)?.groupValues?.getOrNull(1)?.trim()
        val groupId = STRING_FIELD_REGEX("groupId").find(trimmed)?.groupValues?.getOrNull(1)?.trim()
        val qrToken = STRING_FIELD_REGEX("qrToken").find(trimmed)?.groupValues?.getOrNull(1)?.trim()

        if (version != 1 ||
            sessionId.isNullOrBlank() || sessionId.length > 128 ||
            groupId.isNullOrBlank() || groupId.length > 128 ||
            qrToken.isNullOrBlank() || !UUID_OR_TOKEN_REGEX.matches(qrToken)
        ) {
            return DomainResult.Error(AppError.InvalidQrPayload)
        }

        return DomainResult.Success(
            QrPayload(
                version = version,
                sessionId = sessionId,
                groupId = groupId,
                qrToken = qrToken
            )
        )
    }
}
