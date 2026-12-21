package com.asistenciaqr.app.data.repository

import android.content.Context
import com.asistenciaqr.app.data.mapper.FirebaseErrorMapper
import com.asistenciaqr.app.data.mapper.FirestoreMappers.toUsuarioOrNull
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.repository.AuditRepository
import com.asistenciaqr.app.domain.repository.AuthRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override suspend fun signIn(email: String, password: String): DomainResult<Usuario> {
        return try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val uid = result.user?.uid ?: return DomainResult.Error(AppError.AccountDisabled)
        val doc = firestore.collection("users").document(uid).get(Source.SERVER).await()
        val usuario = doc.toUsuarioOrNull()
        if (usuario == null || !usuario.activo) {
            auth.signOut()
            DomainResult.Error(AppError.AccountDisabled)
        } else {
            DomainResult.Success(usuario)
        }
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun sendPasswordReset(email: String): DomainResult<Unit> = try {
        auth.sendPasswordResetEmail(email).await()
        DomainResult.Success(Unit)
    } catch (t: Throwable) {
        val mapped = FirebaseErrorMapper.map(t)
        // Respuesta neutra para evitar enumeracion de cuentas (RF-02)
        if (mapped is AppError.InvalidCredentials) {
            DomainResult.Success(Unit)
        } else {
            DomainResult.Error(mapped)
        }
    }

    override suspend fun getCurrentUserProfile(): DomainResult<Usuario?> {
        return try {
        val currentUser = auth.currentUser ?: return DomainResult.Success(null)
        val doc = firestore.collection("users").document(currentUser.uid).get().await()
        val usuario = doc.toUsuarioOrNull()
        if (usuario == null || !usuario.activo) {
            auth.signOut()
            DomainResult.Error(AppError.AccountDisabled)
        } else {
            DomainResult.Success(usuario)
        }
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun updateOwnProfile(
        nombreCompleto: String,
        especialidad: String?
    ): DomainResult<Usuario> {
        return try {
        val uid = auth.currentUser?.uid ?: return DomainResult.Error(AppError.PermissionDenied)
        val updates = hashMapOf<String, Any?>(
            "nombreCompleto" to nombreCompleto,
            "especialidad" to especialidad,
            "actualizadoEn" to FieldValue.serverTimestamp()
        )
        firestore.collection("users").document(uid).update(updates).await()
        val refreshed = firestore.collection("users").document(uid).get(Source.SERVER).await()
            .toUsuarioOrNull() ?: return DomainResult.Error(AppError.AccountDisabled)
        DomainResult.Success(refreshed)
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }

    override suspend fun signOut() {
        auth.signOut()
    }
}

@Singleton
class UserRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val defaultApp: FirebaseApp,
    private val firestore: FirebaseFirestore,
    private val auditRepository: AuditRepository
) : UserRepository {

    override fun observeAllUsers(): Flow<DomainResult<List<Usuario>>> = callbackFlow {
        val registration = firestore.collection("users")
            .orderBy("nombreCompleto")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(DomainResult.Error(FirebaseErrorMapper.map(error)))
                    return@addSnapshotListener
                }
                val users = snapshot?.documents?.mapNotNull { it.toUsuarioOrNull() }.orEmpty()
                trySend(DomainResult.Success(users))
            }
        awaitClose { registration.remove() }
    }

    override suspend fun getUsersByIds(uids: List<String>): DomainResult<List<Usuario>> = try {
        val cleanIds = uids.distinct().filter { it.isNotBlank() }
        if (cleanIds.isEmpty()) {
            DomainResult.Success(emptyList())
        } else {
            val result = mutableListOf<Usuario>()
            cleanIds.chunked(30).forEach { chunk ->
                val snap = firestore.collection("users")
                    .whereIn("uid", chunk)
                    .get()
                    .await()
                result += snap.documents.mapNotNull { it.toUsuarioOrNull() }
            }
            DomainResult.Success(result)
        }
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }

    override suspend fun createUserWithAuth(
        nombreCompleto: String,
        email: String,
        documento: String,
        passwordTemporal: String,
        rol: RolUsuario,
        especialidad: String?
    ): DomainResult<Usuario> {
        var secondaryAuth: FirebaseAuth? = null
        return try {
            val docIndexRef = firestore.collection("unique_documents").document(documento)
            val existingDoc = docIndexRef.get(Source.SERVER).await()
            if (existingDoc.exists()) {
                return DomainResult.Error(
                    AppError.ConflictUniqueField("Ya existe un usuario registrado con el documento $documento.")
                )
            }

            val secondaryName = "secondary-provisioning-${UUID.randomUUID()}"
            val secondaryApp = FirebaseApp.initializeApp(context, defaultApp.options, secondaryName)
            secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

            val created = secondaryAuth.createUserWithEmailAndPassword(email, passwordTemporal).await()
            val newUid = created.user?.uid
                ?: return DomainResult.Error(AppError.Unexpected("No se pudo obtener el UID del nuevo usuario."))

            val batch = firestore.batch()
            val userPayload = hashMapOf(
                "uid" to newUid,
                "nombreCompleto" to nombreCompleto,
                "email" to email,
                "documento" to documento,
                "rol" to rol.name,
                "especialidad" to especialidad,
                "activo" to true,
                "creadoEn" to FieldValue.serverTimestamp(),
                "actualizadoEn" to FieldValue.serverTimestamp()
            )
            val indexPayload = hashMapOf(
                "documento" to documento,
                "uid" to newUid,
                "creadoEn" to FieldValue.serverTimestamp()
            )
            batch.set(firestore.collection("users").document(newUid), userPayload)
            batch.set(docIndexRef, indexPayload)
            batch.commit().await()

            secondaryAuth.signOut()
            secondaryApp.delete()

            auditRepository.logEvent(
                accion = "USER_CREATED",
                entidadTipo = "USER",
                entidadId = newUid,
                detalle = "Alta de usuario con rol ${rol.name}"
            )

            DomainResult.Success(
                Usuario(
                    uid = newUid,
                    nombreCompleto = nombreCompleto,
                    email = email,
                    documento = documento,
                    rol = rol,
                    especialidad = especialidad,
                    activo = true
                )
            )
        } catch (t: Throwable) {
            runCatching { secondaryAuth?.signOut() }
            DomainResult.Error(FirebaseErrorMapper.map(t))
        }
    }

    override suspend fun updateUserByAdmin(
        targetUid: String,
        nombreCompleto: String,
        documento: String,
        rol: RolUsuario,
        especialidad: String?,
        activo: Boolean
    ): DomainResult<Unit> {
        return try {
        val userRef = firestore.collection("users").document(targetUid)
        val previous = userRef.get(Source.SERVER).await().toUsuarioOrNull()
            ?: return DomainResult.Error(AppError.Unexpected("Usuario no encontrado."))

        if (previous.documento != documento) {
            val newDocIndex = firestore.collection("unique_documents").document(documento).get(Source.SERVER).await()
            if (newDocIndex.exists()) {
                return DomainResult.Error(
                    AppError.ConflictUniqueField("El documento $documento ya pertenece a otro usuario.")
                )
            }
        }

        val batch = firestore.batch()
        batch.update(
            userRef,
            mapOf(
                "nombreCompleto" to nombreCompleto,
                "documento" to documento,
                "rol" to rol.name,
                "especialidad" to especialidad,
                "activo" to activo,
                "actualizadoEn" to FieldValue.serverTimestamp()
            )
        )
        if (previous.documento != documento) {
            if (previous.documento.isNotBlank()) {
                batch.delete(firestore.collection("unique_documents").document(previous.documento))
            }
            batch.set(
                firestore.collection("unique_documents").document(documento),
                mapOf(
                    "documento" to documento,
                    "uid" to targetUid,
                    "creadoEn" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()

        if (previous.rol != rol) {
            auditRepository.logEvent(
                accion = "ROLE_CHANGED",
                entidadTipo = "USER",
                entidadId = targetUid,
                detalle = "Cambio de rol ${previous.rol.name} -> ${rol.name}"
            )
        }
        if (previous.activo != activo) {
            auditRepository.logEvent(
                accion = "USER_STATUS_CHANGED",
                entidadTipo = "USER",
                entidadId = targetUid,
                detalle = "Estado cuenta: ${if (activo) "ACTIVA" else "INACTIVA"}"
            )
        }
        DomainResult.Success(Unit)
    } catch (t: Throwable) {
        DomainResult.Error(FirebaseErrorMapper.map(t))
    }
    }
}
