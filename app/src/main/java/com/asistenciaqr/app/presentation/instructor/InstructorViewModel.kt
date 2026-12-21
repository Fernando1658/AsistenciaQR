package com.asistenciaqr.app.presentation.instructor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadisticasAsistencia
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.ReporteGrupoResumen
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.usecase.CalculateAttendanceStatsUseCase
import com.asistenciaqr.app.domain.usecase.CreateSessionUseCase
import com.asistenciaqr.app.domain.usecase.RegenerateSessionQrUseCase
import com.asistenciaqr.app.domain.usecase.TransitionSessionStateUseCase
import com.asistenciaqr.app.domain.validator.FormValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InstructorUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val groups: List<Grupo> = emptyList(),
    val sessions: List<SesionFormacion> = emptyList(),
    val activeSession: SesionFormacion? = null,
    val activeSessionAttendances: List<Asistencia> = emptyList(),
    val enrollmentsByGroup: Map<String, List<Inscripcion>> = emptyMap(),
    val usersById: Map<String, Usuario> = emptyMap(),
    val groupAttendances: List<Asistencia> = emptyList(),
    val errorMessage: String? = null,
    val feedbackMessage: String? = null
)

@HiltViewModel
class InstructorViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
    private val sessionRepository: SessionRepository,
    private val attendanceRepository: AttendanceRepository,
    private val userRepository: UserRepository,
    private val createSessionUseCase: CreateSessionUseCase,
    private val transitionSessionStateUseCase: TransitionSessionStateUseCase,
    private val regenerateSessionQrUseCase: RegenerateSessionQrUseCase,
    private val calculateStatsUseCase: CalculateAttendanceStatsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InstructorUiState())
    val uiState: StateFlow<InstructorUiState> = _uiState.asStateFlow()

    private var groupsJob: Job? = null
    private var sessionsJob: Job? = null
    private var sessionDetailJob: Job? = null
    private var attendanceDetailJob: Job? = null
    private var enrollmentsJob: Job? = null

    fun startObserving(instructorUid: String) {
        groupsJob?.cancel()
        groupsJob = viewModelScope.launch {
            groupRepository.observeGroupsForUser(instructorUid, RolUsuario.INSTRUCTOR).collect { res ->
                when (res) {
                    is DomainResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, groups = res.data) }
                        observeSessions(res.data.map { it.groupId })
                    }
                    is DomainResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.error.userMessage)
                    }
                }
            }
        }
    }

    private fun observeSessions(groupIds: List<String>) {
        sessionsJob?.cancel()
        sessionsJob = viewModelScope.launch {
            sessionRepository.observeSessionsForGroups(groupIds).collect { res ->
                when (res) {
                    is DomainResult.Success -> _uiState.update { it.copy(sessions = res.data) }
                    is DomainResult.Error -> _uiState.update { it.copy(errorMessage = res.error.userMessage) }
                }
            }
        }
    }

    fun observeSessionLive(sessionId: String, groupId: String) {
        sessionDetailJob?.cancel()
        attendanceDetailJob?.cancel()
        sessionDetailJob = viewModelScope.launch {
            sessionRepository.observeSessionById(sessionId).collect { res ->
                if (res is DomainResult.Success) {
                    _uiState.update { it.copy(activeSession = res.data) }
                }
            }
        }
        attendanceDetailJob = viewModelScope.launch {
            attendanceRepository.observeAttendanceBySession(sessionId).collect { res ->
                if (res is DomainResult.Success) {
                    _uiState.update { it.copy(activeSessionAttendances = res.data) }
                }
            }
        }
        loadGroupContext(groupId)
    }

    fun loadGroupContext(groupId: String) {
        enrollmentsJob?.cancel()
        enrollmentsJob = viewModelScope.launch {
            groupRepository.observeEnrollmentsByGroup(groupId).collect { res ->
                if (res is DomainResult.Success) {
                    _uiState.update { state ->
                        state.copy(enrollmentsByGroup = state.enrollmentsByGroup + (groupId to res.data))
                    }
                    val uids = res.data.map { it.aprendizUid }.distinct()
                    if (uids.isNotEmpty()) {
                        val uRes = userRepository.getUsersByIds(uids)
                        if (uRes is DomainResult.Success) {
                            _uiState.update { state ->
                                state.copy(usersById = state.usersById + uRes.data.associateBy { it.uid })
                            }
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            when (val res = attendanceRepository.getAttendanceByGroup(groupId)) {
                is DomainResult.Success -> _uiState.update { it.copy(groupAttendances = res.data) }
                is DomainResult.Error -> _uiState.update { it.copy(errorMessage = res.error.userMessage) }
            }
        }
    }

    fun createSession(
        grupo: Grupo,
        actorUid: String,
        titulo: String,
        descripcion: String,
        inicioMs: Long,
        finMs: Long,
        duracionMinutos: Int,
        iniciarAhora: Boolean,
        onCreatedActive: (String, String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, feedbackMessage = null) }
            when (
                val res = createSessionUseCase(
                    grupo = grupo,
                    actorUid = actorUid,
                    actorRol = RolUsuario.INSTRUCTOR,
                    titulo = titulo,
                    descripcion = descripcion,
                    inicioProgramadoMs = inicioMs,
                    finProgramadoMs = finMs,
                    duracionMinutos = duracionMinutos,
                    iniciarAhora = iniciarAhora
                )
            ) {
                is DomainResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            feedbackMessage = "Sesión '${res.data.titulo}' guardada (${res.data.estado})."
                        )
                    }
                    if (iniciarAhora) {
                        onCreatedActive(res.data.sessionId, res.data.groupId)
                    }
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun transitionSession(sesion: SesionFormacion, nuevoEstado: EstadoSesion, onBecameActive: ((String, String) -> Unit)? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = transitionSessionStateUseCase(sesion, nuevoEstado)) {
                is DomainResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            activeSession = res.data,
                            feedbackMessage = "Sesión actualizada a ${res.data.estado}."
                        )
                    }
                    if (nuevoEstado == EstadoSesion.ACTIVA) {
                        onBecameActive?.invoke(res.data.sessionId, res.data.groupId)
                    }
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun regenerateQr(sesion: SesionFormacion, duracionMinutos: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = regenerateSessionQrUseCase(sesion, duracionMinutos)) {
                is DomainResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, activeSession = res.data, feedbackMessage = "Código QR regenerado.")
                }
                is DomainResult.Error -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = res.error.userMessage)
                }
            }
        }
    }

    fun calculateSessionStats(groupId: String, attendances: List<Asistencia>): EstadisticasAsistencia {
        val enrollments = _uiState.value.enrollmentsByGroup[groupId].orEmpty()
        return calculateStatsUseCase.calculateForSession(enrollments, attendances)
    }

    fun calculateGroupReport(groupId: String, desdeMs: Long?, hastaMs: Long?): ReporteGrupoResumen? {
        if (desdeMs != null && hastaMs != null) {
            val err = FormValidator.validarRangoFechas(desdeMs, hastaMs)
            if (err != null) {
                _uiState.update { it.copy(errorMessage = err) }
                return null
            }
        }
        val enrollments = _uiState.value.enrollmentsByGroup[groupId].orEmpty()
        return calculateStatsUseCase.calculateForGroup(
            groupId = groupId,
            inscripciones = enrollments,
            sesiones = _uiState.value.sessions,
            asistencias = _uiState.value.groupAttendances,
            desdeMs = desdeMs,
            hastaMs = hastaMs
        )
    }

    fun clearFeedback() {
        _uiState.update { it.copy(errorMessage = null, feedbackMessage = null) }
    }

    fun stopObserving() {
        groupsJob?.cancel()
        sessionsJob?.cancel()
        sessionDetailJob?.cancel()
        attendanceDetailJob?.cancel()
        enrollmentsJob?.cancel()
        _uiState.value = InstructorUiState(isLoading = false)
    }

    override fun onCleared() {
        stopObserving()
        super.onCleared()
    }
}
