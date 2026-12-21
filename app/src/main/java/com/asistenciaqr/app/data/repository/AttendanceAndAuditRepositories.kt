package com.asistenciaqr.app.data.repository

import com.asistenciaqr.app.data.mapper.FirebaseErrorMapper
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toAsistenciaOrNull
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toAuditLogOrNull
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toInscripcionOrNull
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toSesionOrNull
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toUsuarioOrNull
import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.EventoAuditoria
import com.asistenciaqr.app.domain.model.QrPayload
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.AuditRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AttendanceRepository {

    override suspend fun registerAttendance(payload: QrPayload): DomainResult<Asistencia> {
        return try {
        val uid = auth.currentUser?.uid ?: return DomainResult.Error(AppError.PermissionDenied)

        // Verificacion previa contra servidor (Source.SERVER) para entregar diagnostico exacto
        val userSnap = firestore.collection("users").document(uid).get(Source.SERVER).await()
        val user = userSnap.toUsuarioOrNull()
        if (user == null || !user.activo) {
            return DomainResult.Error(AppError.AccountDisabled)
        }
        if (user.rol != RolUsuario.APRENDIZ) {
            return DomainResult.Error(AppError.PermissionDenied)
        }

        val sessionSnap = firestore.collection("sessions").document(payload.sessionId).get(Source.SERVER).await()
        val session = sessionSnap.toSesionOrNull()
            ?: return DomainResult.Error(AppError.SessionNotActive)

        if (session.estado != EstadoSesion.ACTIVA) {
            return DomainResult.Error(AppError.SessionNotActive)
        }
        if (session.groupId != payload.groupId || session.qrToken != payload.qrToken) {
            return DomainResult.Error(AppError.QrExpiredOrReplaced)
        }

        val enrollmentId = "${payload.groupId}_${uid}"
        val enrollment = firestore.collection("enrollments").document(enrollmentId).get(Source.SERVER).await()
            .toInscripcionOrNull()
        if (enrollment == null || enrollment.estado != EstadoInscripcion.ACTIVA) {
            return DomainResult.Error(AppError.NotEnrolled)
        }

        val attendanceId = "${payload.sessionId}_${uid}"
        val attendanceRef = firestore.collection("attendances").document(attendanceId)
        if (attendanceRef.get(Source.SERVER).await().exists()) {
            return DomainResult.Error(AppError.DuplicateAttendance)
        }

        // Escritura validada por Firestore Security Rules (request.time <= session.qrExpiresAt, !exists, etc.)
        val record = hashMapOf(
            "attendanceId" to attendanceId,
            "sessionId" to payload.sessionId,
            "groupId" to payload.groupId,
            "aprendizUid" to uid,
            "aprendizNombre" to user.nombreCompleto,
            "aprendizDocumento" to user.documento,
            "qrTokenUsado" to payload.qrToken,
            "estado" to "PRESENTE",
            "registradoEn" to FieldValue.serverTimestamp()
        )
        attendanceRef.set(record).await()

        val saved = attendanceRef.get(Source.SERVER).await().toAsistenciaOrNull()
            ?: Asistencia(
                attendanceId = attendanceId,
                sessionId = payload.sessionId,
                groupId = payload.groupId,
                aprendizUid = uid,
                aprendizNombre = user.nombreCompleto,
                aprendizDocumento = user.documento,
                qrTokenUsado = payload.qrToken,
                estado = "PRESENTE",
                registradoEnMs = System.currentTimeMillis()
            )
        DomainResult.Success(saved)
    } catch (t: Throwable) {
        val mapped = FirebaseErrorMapper.map(t)
        // Si las Security Rules rechazaron por tiempo vencido entre pre-check y escritura
        if (mapped is AppError.PermissionDenied) {
            DomainResult.Error(AppError.QrExpiredOrReplaced)
        } else {
            DomainResult.Error(mapped)
        }
        }
    }

    override fun observeAttendanceBySession(sessionId: String): Flow<DomainResult<List<Asistencia>>> = callbackFlow {
        val reg = firestore.collection("attendances")
            .whereEqualTo("sessionId", sessionId)
            .orderBy("registradoEn", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toAsistenciaOrNull() }.orEmpty()
                trySend(DomainResult.Success(list))
            }
        awaitClose { reg.remove() }
    }

    override fun observeAttendanceByLearner(aprendizUid: String): Flow<DomainResult<List<Asistencia>>> = callbackFlow {
        val reg = firestore.collection("attendances")
            .whereEqualTo("aprendizUid", aprendizUid)
            .orderBy("registradoEn", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toAsistenciaOrNull() }.orEmpty()
                trySend(DomainResult.Success(list))
            }
        awaitClose { reg.remove() }
    }

    override suspend fun getAttendanceByGroup(groupId: String): DomainResult<List<Asistencia>> = try {
        val snap = firestore.collection("attendances")
            .whereEqualTo("groupId", groupId)
            .orderBy("registradoEn", Query.Direction.DESCENDING)
            .get()
            .await()
        DomainResult.Success(snap.documents.mapNotNull { it.toAsistenciaOrNull() })
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
}

@Singleton
class AuditRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuditRepository {

    override fun observeRecentLogs(limit: Int): Flow<DomainResult<List<EventoAuditoria>>> = callbackFlow {
        val reg = firestore.collection("audit_logs")
            .orderBy("creadoEn", Query.Direction.DESCENDING)
            .limit(limit.toLong())
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val logs = snapshot?.documents?.mapNotNull { it.toAuditLogOrNull() }.orEmpty()
                trySend(DomainResult.Success(logs))
            }
        awaitClose { reg.remove() }
    }

    override suspend fun logEvent(
        accion: String,
        entidadTipo: String,
        entidadId: String,
        detalle: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        runCatching {
            val ref = firestore.collection("audit_logs").document()
            ref.set(
                mapOf(
                    "logId" to ref.id,
                    "actorUid" to uid,
                    "accion" to accion,
                    "entidadTipo" to entidadTipo,
                    "entidadId" to entidadId,
                    "detalle" to detalle.take(300),
                    "creadoEn" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }
}
