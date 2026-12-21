package com.asistenciaqr.app.presentation.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.AuditRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.usecase.CreateGroupUseCase
import com.asistenciaqr.app.domain.usecase.CreateUserUseCase
import com.asistenciaqr.app.domain.usecase.ManageEnrollmentUseCase
import com.asistenciaqr.app.domain.usecase.UpdateGroupUseCase
import com.asistenciaqr.app.domain.usecase.UpdateUserByAdminUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val users: List<Usuario> = emptyList(),
    val groups: List<Grupo> = emptyList(),
    val sessions: List<SesionFormacion> = emptyList(),
    val enrollmentsByGroup: Map<String, List<Inscripcion>> = emptyMap(),
    val attendancesByGroup: Map<String, List<Asistencia>> = emptyMap(),
    val auditLogs: List<EventoAuditoria> = emptyList(),
    val errorMessage: String? = null,
    val actionSuccess: String? = null
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val groupRepository: GroupRepository,
    private val sessionRepository: SessionRepository,
    private val attendanceRepository: AttendanceRepository,
    private val auditRepository: AuditRepository,
    private val createUserUseCase: CreateUserUseCase,
    private val updateUserByAdminUseCase: UpdateUserByAdminUseCase,
    private val createGroupUseCase: CreateGroupUseCase,
    private val updateGroupUseCase: UpdateGroupUseCase,
    private val manageEnrollmentUseCase: ManageEnrollmentUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var usersJob: Job? = null
    private var groupsJob: Job? = null
    private var auditJob: Job? = null
    private var sessionsJob: Job? = null
    private val enrollmentJobs = mutableMapOf<String, Job>()

    fun startObserving(adminUid: String) {
        usersJob?.cancel()
        groupsJob?.cancel()
        auditJob?.cancel()

        usersJob = viewModelScope.launch {
            userRepository.observeAllUsers().collect { res ->
                when (res) {
                    is DomainResult.Success -> _uiState.update { it.copy(isLoading = false, users = res.data) }
                    is DomainResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.error.userMessage) }
                }
            }
        }
        groupsJob = viewModelScope.launch {
            groupRepository.observeGroupsForUser(adminUid, RolUsuario.ADMINISTRADOR).collect { res ->
                when (res) {
                    is DomainResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, groups = res.data) }
                        observeAllSessions(res.data.map { it.groupId })
                    }
                    is DomainResult.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = res.error.userMessage) }
                }
            }
        }
        auditJob = viewModelScope.launch {
            auditRepository.observeRecentLogs(50).collect { res ->
                if (res is DomainResult.Success) {
                    _uiState.update { it.copy(auditLogs = res.data) }
                }
            }
        }
    }

    fun stopObserving() {
        usersJob?.cancel()
        groupsJob?.cancel()
        auditJob?.cancel()
        sessionsJob?.cancel()
        enrollmentJobs.values.forEach { it.cancel() }
        enrollmentJobs.clear()
        _uiState.value = AdminUiState(isLoading = false)
    }

    override fun onCleared() {
        stopObserving()
        super.onCleared()
    }

    private fun observeAllSessions(groupIds: List<String>) {
        sessionsJob?.cancel()
        sessionsJob = viewModelScope.launch {
            sessionRepository.observeSessionsForGroups(groupIds).collect { res ->
                if (res is DomainResult.Success) {
                    _uiState.update { it.copy(sessions = res.data) }
                }
            }
        }
    }

    fun observeGroupEnrollments(groupId: String) {
        if (enrollmentJobs.containsKey(groupId)) return
        enrollmentJobs[groupId] = viewModelScope.launch {
            groupRepository.observeEnrollmentsByGroup(groupId).collect { res ->
                if (res is DomainResult.Success) {
                    _uiState.update { state ->
                        state.copy(enrollmentsByGroup = state.enrollmentsByGroup + (groupId to res.data))
                    }
                }
            }
        }
    }

    fun loadGroupAttendances(groupId: String) {
        viewModelScope.launch {
            when (val res = attendanceRepository.getAttendanceByGroup(groupId)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(attendancesByGroup = it.attendancesByGroup + (groupId to res.data))
                }
                is DomainResult.Error -> _uiState.update { it.copy(errorMessage = res.error.userMessage) }
            }
        }
    }

    fun createUser(
        nombre: String,
        email: String,
        documento: String,
        passwordTemporal: String,
        rol: RolUsuario,
        especialidad: String?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = null) }
            when (val res = createUserUseCase(nombre, email, documento, passwordTemporal, rol, especialidad)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, actionSuccess = "Usuario ${res.data.nombreCompleto} creado (${res.data.rol}).")
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun updateUser(
        currentAdminUid: String,
        targetUid: String,
        nombre: String,
        documento: String,
        rol: RolUsuario,
        especialidad: String?,
        activo: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = null) }
            when (val res = updateUserByAdminUseCase(currentAdminUid, targetUid, nombre, documento, rol, especialidad, activo)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, actionSuccess = "Usuario actualizado correctamente.")
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun createGroup(codigo: String, nombre: String, descripcion: String, instructorUids: List<String>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = null) }
            when (val res = createGroupUseCase(codigo, nombre, descripcion, instructorUids)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, actionSuccess = "Grupo ${res.data.codigoFicha} creado.")
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun updateGroup(
        groupId: String,
        codigo: String,
        nombre: String,
        descripcion: String,
        estado: EstadoGrupo,
        instructorUids: List<String>
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = null) }
            when (val res = updateGroupUseCase(groupId, codigo, nombre, descripcion, estado, instructorUids)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, actionSuccess = "Grupo actualizado.")
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun toggleEnrollment(groupId: String, aprendizUid: String, estado: EstadoInscripcion) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, actionSuccess = null) }
            when (val res = manageEnrollmentUseCase(groupId, aprendizUid, estado)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, actionSuccess = "Inscripción actualizada (${estado.name}).")
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, actionSuccess = null) }
    }

    fun openSessionsCount(): Int = _uiState.value.sessions.count { it.estado == EstadoSesion.ACTIVA }
}
