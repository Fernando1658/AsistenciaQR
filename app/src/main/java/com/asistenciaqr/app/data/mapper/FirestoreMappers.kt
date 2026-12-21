package com.asistenciaqr.app.data.mapper

import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.EventoAuditoria
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.model.Usuario
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

object FirestoreMappers {
    private fun Timestamp?.toMillisOrZero(): Long = this?.toDate()?.time ?: 0L

    fun DocumentSnapshot.toUsuarioOrNull(): Usuario? {
        if (!exists()) return null
        val rolStr = getString("rol") ?: return null
        val rol = runCatching { RolUsuario.valueOf(rolStr) }.getOrNull() ?: return null
        return Usuario(
            uid = getString("uid") ?: id,
            nombreCompleto = getString("nombreCompleto") ?: "",
            email = getString("email") ?: "",
            documento = getString("documento") ?: "",
            rol = rol,
            especialidad = getString("especialidad"),
            activo = getBoolean("activo") ?: false,
            creadoEnMs = getTimestamp("creadoEn").toMillisOrZero(),
            actualizadoEnMs = getTimestamp("actualizadoEn").toMillisOrZero()
        )
    }

    fun DocumentSnapshot.toGrupoOrNull(): Grupo? {
        if (!exists()) return null
        val estadoStr = getString("estado") ?: EstadoGrupo.ACTIVO.name
        val estado = runCatching { EstadoGrupo.valueOf(estadoStr) }.getOrDefault(EstadoGrupo.ACTIVO)
        @Suppress("UNCHECKED_CAST")
        val instructors = (get("instructorUids") as? List<String>) ?: emptyList()
        return Grupo(
            groupId = getString("groupId") ?: id,
            codigoFicha = getString("codigoFicha") ?: "",
            nombre = getString("nombre") ?: "",
            descripcion = getString("descripcion") ?: "",
            estado = estado,
            instructorUids = instructors,
            creadoEnMs = getTimestamp("creadoEn").toMillisOrZero(),
            actualizadoEnMs = getTimestamp("actualizadoEn").toMillisOrZero()
        )
    }

    fun DocumentSnapshot.toInscripcionOrNull(): Inscripcion? {
        if (!exists()) return null
        val estadoStr = getString("estado") ?: EstadoInscripcion.ACTIVA.name
        val estado = runCatching { EstadoInscripcion.valueOf(estadoStr) }.getOrDefault(EstadoInscripcion.ACTIVA)
        return Inscripcion(
            enrollmentId = getString("enrollmentId") ?: id,
            groupId = getString("groupId") ?: return null,
            aprendizUid = getString("aprendizUid") ?: return null,
            estado = estado,
            fechaInscripcionMs = getTimestamp("fechaInscripcion").toMillisOrZero(),
            actualizadoEnMs = getTimestamp("actualizadoEn").toMillisOrZero()
        )
    }

    fun DocumentSnapshot.toSesionOrNull(): SesionFormacion? {
        if (!exists()) return null
        val estadoStr = getString("estado") ?: EstadoSesion.PROGRAMADA.name
        val estado = runCatching { EstadoSesion.valueOf(estadoStr) }.getOrDefault(EstadoSesion.PROGRAMADA)
        return SesionFormacion(
            sessionId = getString("sessionId") ?: id,
            groupId = getString("groupId") ?: return null,
            instructorUid = getString("instructorUid") ?: "",
            titulo = getString("titulo") ?: "",
            descripcion = getString("descripcion") ?: "",
            inicioProgramadoMs = getTimestamp("inicioProgramado").toMillisOrZero(),
            finProgramadoMs = getTimestamp("finProgramado").toMillisOrZero(),
            estado = estado,
            qrToken = getString("qrToken"),
            duracionMinutos = (getLong("duracionMinutos") ?: 5L).toInt(),
            qrExpiresAtEpochMs = getTimestamp("qrExpiresAt")?.toDate()?.time,
            creadaEnMs = getTimestamp("creadaEn").toMillisOrZero(),
            actualizadoEnMs = getTimestamp("actualizadoEn").toMillisOrZero(),
            cerradaEnMs = getTimestamp("cerradaEn")?.toDate()?.time
        )
    }

    fun DocumentSnapshot.toAsistenciaOrNull(): Asistencia? {
        if (!exists()) return null
        return Asistencia(
            attendanceId = getString("attendanceId") ?: id,
            sessionId = getString("sessionId") ?: return null,
            groupId = getString("groupId") ?: return null,
            aprendizUid = getString("aprendizUid") ?: return null,
            aprendizNombre = getString("aprendizNombre") ?: "",
            aprendizDocumento = getString("aprendizDocumento") ?: "",
            qrTokenUsado = getString("qrTokenUsado") ?: "",
            estado = getString("estado") ?: "PRESENTE",
            registradoEnMs = getTimestamp("registradoEn").toMillisOrZero()
        )
    }

    fun DocumentSnapshot.toAuditLogOrNull(): EventoAuditoria? {
        if (!exists()) return null
        return EventoAuditoria(
            logId = getString("logId") ?: id,
            actorUid = getString("actorUid") ?: "",
            accion = getString("accion") ?: "",
            entidadTipo = getString("entidadTipo") ?: "",
            entidadId = getString("entidadId") ?: "",
            detalle = getString("detalle") ?: "",
            creadoEnMs = getTimestamp("creadoEn").toMillisOrZero()
        )
    }
}
