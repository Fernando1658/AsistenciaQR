package com.asistenciaqr.app.data.repository

import com.asistenciaqr.app.data.mapper.FirebaseErrorMapper
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toGrupoOrNull
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toInscripcionOrNull
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toSesionOrNull
import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.repository.AuditRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GroupRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auditRepository: AuditRepository
) : GroupRepository {

    override fun observeGroupsForUser(uid: String, rol: RolUsuario): Flow<DomainResult<List<Grupo>>> = callbackFlow {
        if (rol == RolUsuario.ADMINISTRADOR || rol == RolUsuario.INSTRUCTOR) {
            val query: Query = if (rol == RolUsuario.ADMINISTRADOR) {
                firestore.collection("groups").orderBy("nombre")
            } else {
                firestore.collection("groups").whereArrayContains("instructorUids", uid)
            }
            val reg = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val groups = snapshot?.documents?.mapNotNull { it.toGrupoOrNull() }
                    ?.sortedBy { it.nombre }
                    .orEmpty()
                trySend(DomainResult.Success(groups))
            }
            awaitClose { reg.remove() }
        } else {
            // Para APRENDIZ: primero observar inscripciones activas y luego cargar grupos en lotes <= 30 (RNF-22)
            val reg = firestore.collection("enrollments")
                .whereEqualTo("aprendizUid", uid)
                .whereEqualTo("estado", EstadoInscripcion.ACTIVA.name)
                .addSnapshotListener { enrSnap, error ->
                    if (error != null) {
                        trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                        return@addSnapshotListener
                    }
                    val groupIds = enrSnap?.documents?.mapNotNull { it.getString("groupId") }
                        ?.distinct()
                        .orEmpty()
                    if (groupIds.isEmpty()) {
                        trySend(DomainResult.Success(emptyList()))
                        return@addSnapshotListener
                    }
                    launch {
                        try {
                            val groups = mutableListOf<Grupo>()
                            groupIds.chunked(30).forEach { chunk ->
                                val gSnap = firestore.collection("groups")
                                    .whereIn(FieldPath.documentId(), chunk)
                                    .get()
                                    .await()
                                groups += gSnap.documents.mapNotNull { it.toGrupoOrNull() }
                            }
                            trySend(DomainResult.Success(groups.sortedBy { it.nombre }))
                        } catch (t: Throwable) {
                            trySend(DomainResult.Error(FirebaseErrorMapper.map(t)))
                        }
                    }
                }
            awaitClose { reg.remove() }
        }
    }

    override fun observeEnrollmentsByGroup(groupId: String): Flow<DomainResult<List<Inscripcion>>> = callbackFlow {
        val reg = firestore.collection("enrollments")
            .whereEqualTo("groupId", groupId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { it.toInscripcionOrNull() }.orEmpty()
                trySend(DomainResult.Success(list))
            }
        awaitClose { reg.remove() }
    }

    override suspend fun createGroup(
        codigoFicha: String,
        nombre: String,
        descripcion: String,
        instructorUids: List<String>
    ): DomainResult<Grupo> {
        return try {
        val codeRef = firestore.collection("group_codes").document(codigoFicha)
        if (codeRef.get(Source.SERVER).await().exists()) {
            return DomainResult.Error(
                AppError.ConflictUniqueField("Ya existe un grupo registrado con el código $codigoFicha.")
            )
        }
        val groupRef = firestore.collection("groups").document()
        val groupId = groupRef.id
        val batch = firestore.batch()
        batch.set(
            groupRef,
            mapOf(
                "groupId" to groupId,
                "codigoFicha" to codigoFicha,
                "nombre" to nombre,
                "descripcion" to descripcion,
                "estado" to EstadoGrupo.ACTIVO.name,
                "instructorUids" to instructorUids,
                "creadoEn" to FieldValue.serverTimestamp(),
                "actualizadoEn" to FieldValue.serverTimestamp()
            )
        )
        batch.set(
            codeRef,
            mapOf(
                "codigoFicha" to codigoFicha,
                "groupId" to groupId,
                "creadoEn" to FieldValue.serverTimestamp()
            )
        )
        batch.commit().await()

        auditRepository.logEvent(
            accion = "GROUP_CREATED",
            entidadTipo = "GROUP",
            entidadId = groupId,
            detalle = "Grupo creado $codigoFicha ($nombre)"
        )

        DomainResult.Success(
            Grupo(
                groupId = groupId,
                codigoFicha = codigoFicha,
                nombre = nombre,
                descripcion = descripcion,
                estado = EstadoGrupo.ACTIVO,
                instructorUids = instructorUids
            )
        )
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun updateGroup(
        groupId: String,
        codigoFicha: String,
        nombre: String,
        descripcion: String,
        estado: EstadoGrupo,
        instructorUids: List<String>
    ): DomainResult<Unit> {
        return try {
        val groupRef = firestore.collection("groups").document(groupId)
        val prev = groupRef.get(Source.SERVER).await().toGrupoOrNull()
            ?: return DomainResult.Error(AppError.Unexpected("Grupo no encontrado."))

        if (prev.codigoFicha != codigoFicha) {
            if (firestore.collection("group_codes").document(codigoFicha).get(Source.SERVER).await().exists()) {
                return DomainResult.Error(
                    AppError.ConflictUniqueField("El código $codigoFicha ya está asignado a otro grupo.")
                )
            }
        }

        val batch = firestore.batch()
        batch.update(
            groupRef,
            mapOf(
                "codigoFicha" to codigoFicha,
                "nombre" to nombre,
                "descripcion" to descripcion,
                "estado" to estado.name,
                "instructorUids" to instructorUids,
                "actualizadoEn" to FieldValue.serverTimestamp()
            )
        )
        if (prev.codigoFicha != codigoFicha) {
            if (prev.codigoFicha.isNotBlank()) {
                batch.delete(firestore.collection("group_codes").document(prev.codigoFicha))
            }
            batch.set(
                firestore.collection("group_codes").document(codigoFicha),
                mapOf(
                    "codigoFicha" to codigoFicha,
                    "groupId" to groupId,
                    "creadoEn" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()

        if (prev.estado != estado) {
            auditRepository.logEvent(
                accion = "GROUP_STATUS_CHANGED",
                entidadTipo = "GROUP",
                entidadId = groupId,
                detalle = "Estado de grupo ${prev.codigoFicha}: ${estado.name}"
            )
        }
        DomainResult.Success(Unit)
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun setEnrollmentStatus(
        groupId: String,
        aprendizUid: String,
        estado: EstadoInscripcion
    ): DomainResult<Unit> {
        return try {
        val enrollmentId = "${groupId}_${aprendizUid}"
        val ref = firestore.collection("enrollments").document(enrollmentId)
        val snap = ref.get(Source.SERVER).await()
        if (snap.exists()) {
            ref.update(
                mapOf(
                    "estado" to estado.name,
                    "actualizadoEn" to FieldValue.serverTimestamp()
                )
            ).await()
        } else {
            ref.set(
                mapOf(
                    "enrollmentId" to enrollmentId,
                    "groupId" to groupId,
                    "aprendizUid" to aprendizUid,
                    "estado" to estado.name,
                    "fechaInscripcion" to FieldValue.serverTimestamp(),
                    "actualizadoEn" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        auditRepository.logEvent(
            accion = "ENROLLMENT_CHANGED",
            entidadTipo = "ENROLLMENT",
            entidadId = enrollmentId,
            detalle = "Inscripción $enrollmentId -> ${estado.name}"
        )
        DomainResult.Success(Unit)
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }
}

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auditRepository: AuditRepository
) : SessionRepository {

    override fun observeSessionsForGroups(groupIds: List<String>): Flow<DomainResult<List<SesionFormacion>>> =
        callbackFlow {
            val cleanIds = groupIds.distinct().filter { it.isNotBlank() }
            if (cleanIds.isEmpty()) {
                trySend(DomainResult.Success(emptyList()))
                awaitClose { }
                return@callbackFlow
            }

            val registrations = mutableListOf<ListenerRegistration>()
            val chunks = cleanIds.chunked(30)
            val chunkResults = MutableList<List<SesionFormacion>>(chunks.size) { emptyList() }

            chunks.forEachIndexed { index, chunk ->
                val reg = firestore.collection("sessions")
                    .whereIn("groupId", chunk)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                            return@addSnapshotListener
                        }
                        chunkResults[index] = snapshot?.documents?.mapNotNull { it.toSesionOrNull() }.orEmpty()
                        val merged = chunkResults.flatten().sortedByDescending { it.inicioProgramadoMs }
                        trySend(DomainResult.Success(merged))
                    }
                registrations += reg
            }
            awaitClose { registrations.forEach { it.remove() } }
        }

    override fun observeSessionById(sessionId: String): Flow<DomainResult<SesionFormacion?>> = callbackFlow {
        val reg = firestore.collection("sessions").document(sessionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                trySend(DomainResult.Success(snapshot?.toSesionOrNull()))
            }
        awaitClose { reg.remove() }
    }

    override suspend fun createSession(
        groupId: String,
        instructorUid: String,
        titulo: String,
        descripcion: String,
        inicioProgramadoMs: Long,
        finProgramadoMs: Long,
        duracionMinutos: Int,
        iniciarAhora: Boolean
    ): DomainResult<SesionFormacion> {
        return try {
        val docRef = firestore.collection("sessions").document()
        val sessionId = docRef.id
        val estado = if (iniciarAhora) EstadoSesion.ACTIVA else EstadoSesion.PROGRAMADA
        val qrToken = if (iniciarAhora) UUID.randomUUID().toString() else null
        val expiresMs = if (iniciarAhora) System.currentTimeMillis() + duracionMinutos * 60_000L else null

        val data = hashMapOf<String, Any?>(
            "sessionId" to sessionId,
            "groupId" to groupId,
            "instructorUid" to instructorUid,
            "titulo" to titulo,
            "descripcion" to descripcion,
            "inicioProgramado" to Timestamp(Date(inicioProgramadoMs)),
            "finProgramado" to Timestamp(Date(finProgramadoMs)),
            "estado" to estado.name,
            "qrToken" to qrToken,
            "duracionMinutos" to duracionMinutos,
            "qrExpiresAt" to expiresMs?.let { Timestamp(Date(it)) },
            "creadaEn" to FieldValue.serverTimestamp(),
            "actualizadoEn" to FieldValue.serverTimestamp(),
            "cerradaEn" to null
        )
        docRef.set(data).await()
        auditRepository.logEvent(
            accion = if (iniciarAhora) "SESSION_ACTIVATED" else "SESSION_CREATED",
            entidadTipo = "SESSION",
            entidadId = sessionId,
            detalle = "Sesión '${titulo}' creada en estado ${estado.name}"
        )
        val created = docRef.get(Source.SERVER).await().toSesionOrNull()
            ?: SesionFormacion(
                sessionId = sessionId,
                groupId = groupId,
                instructorUid = instructorUid,
                titulo = titulo,
                descripcion = descripcion,
                inicioProgramadoMs = inicioProgramadoMs,
                finProgramadoMs = finProgramadoMs,
                estado = estado,
                qrToken = qrToken,
                duracionMinutos = duracionMinutos,
                qrExpiresAtEpochMs = expiresMs
            )
        DomainResult.Success(created)
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun transitionSessionState(
        sessionId: String,
        nuevoEstado: EstadoSesion,
        duracionMinutos: Int?
    ): DomainResult<SesionFormacion> {
        return try {
        val docRef = firestore.collection("sessions").document(sessionId)
        val current = docRef.get(Source.SERVER).await().toSesionOrNull()
            ?: return DomainResult.Error(AppError.Unexpected("Sesión no encontrada."))

        val effectiveDuration = duracionMinutos ?: current.duracionMinutos
        val updates = hashMapOf<String, Any?>(
            "estado" to nuevoEstado.name,
            "duracionMinutos" to effectiveDuration,
            "actualizadoEn" to FieldValue.serverTimestamp()
        )
        when (nuevoEstado) {
            EstadoSesion.ACTIVA -> {
                val expiresAt = Timestamp(Date(System.currentTimeMillis() + effectiveDuration * 60_000L))
                updates["qrToken"] = UUID.randomUUID().toString()
                updates["qrExpiresAt"] = expiresAt
            }
            EstadoSesion.CERRADA, EstadoSesion.CANCELADA -> {
                updates["qrToken"] = null
                updates["qrExpiresAt"] = null
                updates["cerradaEn"] = FieldValue.serverTimestamp()
            }
            EstadoSesion.PROGRAMADA -> Unit
        }
        docRef.update(updates).await()

        val auditAction = when {
            nuevoEstado == EstadoSesion.CERRADA -> "SESSION_CLOSED"
            nuevoEstado == EstadoSesion.CANCELADA -> "SESSION_CANCELLED"
            current.estado == EstadoSesion.ACTIVA && nuevoEstado == EstadoSesion.ACTIVA -> "SESSION_QR_REGENERATED"
            else -> "SESSION_ACTIVATED"
        }
        auditRepository.logEvent(
            accion = auditAction,
            entidadTipo = "SESSION",
            entidadId = sessionId,
            detalle = "Sesión '${current.titulo}': ${current.estado.name} -> ${nuevoEstado.name}"
        )

        val updated = docRef.get(Source.SERVER).await().toSesionOrNull()
            ?: return DomainResult.Error(AppError.Unexpected("Error al recargar sesión."))
        DomainResult.Success(updated)
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun regenerateQr(sessionId: String, duracionMinutos: Int): DomainResult<SesionFormacion> =
        transitionSessionState(sessionId, EstadoSesion.ACTIVA, duracionMinutos)
}
