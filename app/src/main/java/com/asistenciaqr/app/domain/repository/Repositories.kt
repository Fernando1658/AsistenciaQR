package com.asistenciaqr.app.domain.repository

import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.EventoAuditoria
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.QrPayload
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.result.DomainResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signIn(email: String, password: String): DomainResult<Usuario>
    suspend fun sendPasswordReset(email: String): DomainResult<Unit>
    suspend fun getCurrentUserProfile(): DomainResult<Usuario?>
    suspend fun updateOwnProfile(nombreCompleto: String, especialidad: String?): DomainResult<Usuario>
    suspend fun signOut()
}

interface UserRepository {
    fun observeAllUsers(): Flow<DomainResult<List<Usuario>>>
    suspend fun getUsersByIds(uids: List<String>): DomainResult<List<Usuario>>
    suspend fun createUserWithAuth(
        nombreCompleto: String,
        email: String,
        documento: String,
        passwordTemporal: String,
        rol: RolUsuario,
        especialidad: String?
    ): DomainResult<Usuario>
    suspend fun updateUserByAdmin(
        targetUid: String,
        nombreCompleto: String,
        documento: String,
        rol: RolUsuario,
        especialidad: String?,
        activo: Boolean
    ): DomainResult<Unit>
}

interface GroupRepository {
    fun observeGroupsForUser(uid: String, rol: RolUsuario): Flow<DomainResult<List<Grupo>>>
    fun observeEnrollmentsByGroup(groupId: String): Flow<DomainResult<List<Inscripcion>>>
    suspend fun createGroup(
        codigoFicha: String,
        nombre: String,
        descripcion: String,
        instructorUids: List<String>
    ): DomainResult<Grupo>
    suspend fun updateGroup(
        groupId: String,
        codigoFicha: String,
        nombre: String,
        descripcion: String,
        estado: EstadoGrupo,
        instructorUids: List<String>
    ): DomainResult<Unit>
    suspend fun setEnrollmentStatus(
        groupId: String,
        aprendizUid: String,
        estado: EstadoInscripcion
    ): DomainResult<Unit>
}

interface SessionRepository {
    fun observeSessionsForGroups(groupIds: List<String>): Flow<DomainResult<List<SesionFormacion>>>
    fun observeSessionById(sessionId: String): Flow<DomainResult<SesionFormacion?>>
    suspend fun createSession(
        groupId: String,
        instructorUid: String,
        titulo: String,
        descripcion: String,
        inicioProgramadoMs: Long,
        finProgramadoMs: Long,
        duracionMinutos: Int,
        iniciarAhora: Boolean
    ): DomainResult<SesionFormacion>
    suspend fun transitionSessionState(
        sessionId: String,
        nuevoEstado: EstadoSesion,
        duracionMinutos: Int? = null
    ): DomainResult<SesionFormacion>
    suspend fun regenerateQr(sessionId: String, duracionMinutos: Int): DomainResult<SesionFormacion>
}

interface AttendanceRepository {
    suspend fun registerAttendance(payload: QrPayload): DomainResult<Asistencia>
    fun observeAttendanceBySession(sessionId: String): Flow<DomainResult<List<Asistencia>>>
    fun observeAttendanceByLearner(aprendizUid: String): Flow<DomainResult<List<Asistencia>>>
    suspend fun getAttendanceByGroup(groupId: String): DomainResult<List<Asistencia>>
}

interface AuditRepository {
    fun observeRecentLogs(limit: Int = 50): Flow<DomainResult<List<EventoAuditoria>>>
    suspend fun logEvent(
        accion: String,
        entidadTipo: String,
        entidadId: String,
        detalle: String
    )
}
