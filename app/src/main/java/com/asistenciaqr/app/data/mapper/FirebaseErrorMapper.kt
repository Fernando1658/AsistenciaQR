package com.asistenciaqr.app.data.mapper

import com.asistenciaqr.app.domain.result.AppError
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.IOException

object FirebaseErrorMapper {
    fun map(throwable: Throwable): AppError = when (throwable) {
        is FirebaseNetworkException, is IOException -> AppError.NetworkUnavailable
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> AppError.InvalidCredentials
        is FirebaseAuthUserCollisionException ->
            AppError.ConflictUniqueField("Ya existe una cuenta registrada con ese correo electrónico.")
        is FirebaseAuthException -> AppError.Unexpected(throwable.localizedMessage ?: "Error de autenticación.")
        is FirebaseFirestoreException -> when (throwable.code) {
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> AppError.NetworkUnavailable
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> AppError.PermissionDenied
            FirebaseFirestoreException.Code.ALREADY_EXISTS -> AppError.DuplicateAttendance
            else -> AppError.Unexpected(throwable.localizedMessage ?: "Error al consultar la base de datos.")
        }
        else -> AppError.Unexpected(throwable.localizedMessage ?: "Ocurrió un error inesperado.")
    }
}
