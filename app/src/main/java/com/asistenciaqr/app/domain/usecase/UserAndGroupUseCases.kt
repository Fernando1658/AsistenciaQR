package com.asistenciaqr.app.domain.usecase

import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.validator.FormValidator

class CreateUserUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(
        nombreCompleto: String,
        email: String,
        documento: String,
        passwordTemporal: String,
        rol: RolUsuario,
        especialidad: String?
    ): DomainResult<Usuario> {
        FormValidator.validarNombre(nombreCompleto)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarEmail(email)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarDocumento(documento)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarPassword(passwordTemporal)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarEspecialidad(especialidad)?.let { return DomainResult.Error(AppError.ValidationError(it)) }

        return userRepository.createUserWithAuth(
            nombreCompleto = nombreCompleto.trim(),
            email = email.trim().lowercase(),
            documento = documento.trim(),
            passwordTemporal = passwordTemporal,
            rol = rol,
            especialidad = especialidad?.trim()?.takeIf { it.isNotEmpty() }
        )
    }
}

class UpdateUserByAdminUseCase(private val userRepository: UserRepository) {
    suspend operator fun invoke(
        currentAdminUid: String,
        targetUid: String,
        nombreCompleto: String,
        documento: String,
        rol: RolUsuario,
        especialidad: String?,
        activo: Boolean
    ): DomainResult<Unit> {
        if (currentAdminUid == targetUid && (!activo || rol != RolUsuario.ADMINISTRADOR)) {
            return DomainResult.Error(
                AppError.ValidationError("No puedes desactivar tu propia cuenta ni degradar tu rol de Administrador.")
            )
        }
        FormValidator.validarNombre(nombreCompleto)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarDocumento(documento)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarEspecialidad(especialidad)?.let { return DomainResult.Error(AppError.ValidationError(it)) }

        return userRepository.updateUserByAdmin(
            targetUid = targetUid,
            nombreCompleto = nombreCompleto.trim(),
            documento = documento.trim(),
            rol = rol,
            especialidad = especialidad?.trim()?.takeIf { it.isNotEmpty() },
            activo = activo
        )
    }
}

class CreateGroupUseCase(private val groupRepository: GroupRepository) {
    suspend operator fun invoke(
        codigoFicha: String,
        nombre: String,
        descripcion: String,
        instructorUids: List<String>
    ): DomainResult<Grupo> {
        FormValidator.validarCodigoGrupo(codigoFicha)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarNombre(nombre)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarDescripcion(descripcion)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        return groupRepository.createGroup(
            codigoFicha = codigoFicha.trim().uppercase(),
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            instructorUids = instructorUids.distinct()
        )
    }
}

class UpdateGroupUseCase(private val groupRepository: GroupRepository) {
    suspend operator fun invoke(
        groupId: String,
        codigoFicha: String,
        nombre: String,
        descripcion: String,
        estado: EstadoGrupo,
        instructorUids: List<String>
    ): DomainResult<Unit> {
        FormValidator.validarCodigoGrupo(codigoFicha)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarNombre(nombre)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        FormValidator.validarDescripcion(descripcion)?.let { return DomainResult.Error(AppError.ValidationError(it)) }
        return groupRepository.updateGroup(
            groupId = groupId,
            codigoFicha = codigoFicha.trim().uppercase(),
            nombre = nombre.trim(),
            descripcion = descripcion.trim(),
            estado = estado,
            instructorUids = instructorUids.distinct()
        )
    }
}

class ManageEnrollmentUseCase(private val groupRepository: GroupRepository) {
    suspend operator fun invoke(
        groupId: String,
        aprendizUid: String,
        estado: EstadoInscripcion
    ): DomainResult<Unit> {
        if (groupId.isBlank() || aprendizUid.isBlank()) {
            return DomainResult.Error(AppError.ValidationError("Selecciona un grupo y un aprendiz válidos."))
        }
        return groupRepository.setEnrollmentStatus(groupId, aprendizUid, estado)
    }
}
