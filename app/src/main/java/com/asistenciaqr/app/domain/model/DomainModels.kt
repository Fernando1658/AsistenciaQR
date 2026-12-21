package com.asistenciaqr.app.domain.model

enum class RolUsuario {
    ADMINISTRADOR,
    INSTRUCTOR,
    APRENDIZ
}

enum class EstadoGrupo {
    ACTIVO,
    INACTIVO
}

enum class EstadoInscripcion {
    ACTIVA,
    INACTIVA
}

enum class EstadoSesion {
    PROGRAMADA,
    ACTIVA,
    CERRADA,
    CANCELADA
}

data class Usuario(
    val uid: String,
    val nombreCompleto: String,
    val email: String,
    val documento: String,
    val rol: RolUsuario,
    val especialidad: String? = null,
    val activo: Boolean = true,
    val creadoEnMs: Long = 0L,
    val actualizadoEnMs: Long = 0L
) {
    fun puedeOperar(): Boolean = activo
}

data class Grupo(
    val groupId: String,
    val codigoFicha: String,
    val nombre: String,
    val descripcion: String = "",
    val estado: EstadoGrupo = EstadoGrupo.ACTIVO,
    val instructorUids: List<String> = emptyList(),
    val creadoEnMs: Long = 0L,
    val actualizadoEnMs: Long = 0L
) {
    fun tieneInstructor(uid: String): Boolean = uid in instructorUids
}

data class Inscripcion(
    val enrollmentId: String,
    val groupId: String,
    val aprendizUid: String,
    val estado: EstadoInscripcion = EstadoInscripcion.ACTIVA,
    val fechaInscripcionMs: Long = 0L,
    val actualizadoEnMs: Long = 0L
) {
    fun estaActiva(): Boolean = estado == EstadoInscripcion.ACTIVA
}

data class SesionFormacion(
    val sessionId: String,
    val groupId: String,
    val instructorUid: String,
    val titulo: String,
    val descripcion: String = "",
    val inicioProgramadoMs: Long,
    val finProgramadoMs: Long,
    val estado: EstadoSesion = EstadoSesion.PROGRAMADA,
    val qrToken: String? = null,
    val duracionMinutos: Int = 5,
    val qrExpiresAtEpochMs: Long? = null,
    val creadaEnMs: Long = 0L,
    val actualizadoEnMs: Long = 0L,
    val cerradaEnMs: Long? = null
) {
    fun estaVigente(serverNowMs: Long): Boolean {
        val exp = qrExpiresAtEpochMs ?: return false
        return estado == EstadoSesion.ACTIVA && !qrToken.isNullOrBlank() && serverNowMs <= exp
    }
}

data class Asistencia(
    val attendanceId: String,
    val sessionId: String,
    val groupId: String,
    val aprendizUid: String,
    val aprendizNombre: String,
    val aprendizDocumento: String,
    val qrTokenUsado: String,
    val estado: String = "PRESENTE",
    val registradoEnMs: Long = 0L
)

data class EventoAuditoria(
    val logId: String,
    val actorUid: String,
    val accion: String,
    val entidadTipo: String,
    val entidadId: String,
    val detalle: String = "",
    val creadoEnMs: Long = 0L
)

data class QrPayload(
    val version: Int = 1,
    val sessionId: String,
    val groupId: String,
    val qrToken: String
) {
    fun toJson(): String {
        val sId = sessionId.replace("\"", "")
        val gId = groupId.replace("\"", "")
        val tok = qrToken.replace("\"", "")
        return """{"v":$version,"sessionId":"$sId","groupId":"$gId","qrToken":"$tok"}"""
    }
}

data class EstadisticasAsistencia(
    val totalEsperado: Int,
    val totalPresentes: Int,
    val totalAusentes: Int,
    val porcentaje: Double?,
    val idsAusentes: List<String>
)

data class ReporteGrupoResumen(
    val groupId: String,
    val sesionesEvaluadas: Int,
    val totalRegistrosEsperados: Int,
    val totalPresentes: Int,
    val totalAusentes: Int,
    val porcentajeGlobal: Double?
)

data class EstadisticasAprendiz(
    val totalSesionesCerradas: Int,
    val totalAsistidas: Int,
    val totalAusencias: Int,
    val porcentajePersonal: Double?
)
