package com.asistenciaqr.app.presentation.learner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadisticasAprendiz
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.usecase.CalculateAttendanceStatsUseCase
import com.asistenciaqr.app.domain.usecase.RegisterAttendanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface ScanResultUi {
    data class Success(
        val asistencia: Asistencia,
        val sessionTitle: String?,
        val groupName: String?
    ) : ScanResultUi

    data class Rejected(val reason: String) : ScanResultUi
}

data class LearnerUiState(
    val isLoading: Boolean = true,
    val isSubmittingQr: Boolean = false,
    val groups: List<Grupo> = emptyList(),
    val sessions: List<SesionFormacion> = emptyList(),
    val attendances: List<Asistencia> = emptyList(),
    val selectedGroupFilterId: String? = null,
    val scanResult: ScanResultUi? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class LearnerViewModel @Inject constructor(
    private val groupRepository: GroupRepository,
    private val sessionRepository: SessionRepository,
    private val attendanceRepository: AttendanceRepository,
    private val registerAttendanceUseCase: RegisterAttendanceUseCase,
    private val calculateStatsUseCase: CalculateAttendanceStatsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LearnerUiState())
    val uiState: StateFlow<LearnerUiState> = _uiState.asStateFlow()

    private var groupsJob: Job? = null
    private var sessionsJob: Job? = null
    private var attendanceJob: Job? = null

    fun startObserving(aprendizUid: String) {
        groupsJob?.cancel()
        attendanceJob?.cancel()

        groupsJob = viewModelScope.launch {
            groupRepository.observeGroupsForUser(aprendizUid, RolUsuario.APRENDIZ).collect { res ->
                when (res) {
                    is DomainResult.Success -> {
                        _uiState.update { it.copy(isLoading = false, groups = res.data, errorMessage = null) }
                        observeGroupSessions(res.data.map { it.groupId })
                    }
                    is DomainResult.Error -> _uiState.update {
                        it.copy(isLoading = false, errorMessage = res.error.userMessage)
                    }
                }
            }
        }

        attendanceJob = viewModelScope.launch {
            attendanceRepository.observeAttendanceByLearner(aprendizUid).collect { res ->
                when (res) {
                    is DomainResult.Success -> _uiState.update { it.copy(attendances = res.data) }
                    is DomainResult.Error -> _uiState.update { it.copy(errorMessage = res.error.userMessage) }
                }
            }
        }
    }

    private fun observeGroupSessions(groupIds: List<String>) {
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

    fun submitQrPayload(rawQrContent: String) {
        if (_uiState.value.isSubmittingQr) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingQr = true, scanResult = null, errorMessage = null) }
            when (val res = registerAttendanceUseCase(rawQrContent)) {
                is DomainResult.Success -> {
                    val att = res.data
                    val sessionTitle = _uiState.value.sessions.firstOrNull { it.sessionId == att.sessionId }?.titulo
                    val groupName = _uiState.value.groups.firstOrNull { it.groupId == att.groupId }?.nombre
                    _uiState.update {
                        it.copy(
                            isSubmittingQr = false,
                            scanResult = ScanResultUi.Success(
                                asistencia = att,
                                sessionTitle = sessionTitle,
                                groupName = groupName
                            )
                        )
                    }
                }
                is DomainResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingQr = false,
                            scanResult = ScanResultUi.Rejected(res.error.userMessage)
                        )
                    }
                }
            }
        }
    }

    fun clearScanResult() {
        _uiState.update { it.copy(scanResult = null, isSubmittingQr = false) }
    }

    fun selectGroupFilter(groupId: String?) {
        _uiState.update { it.copy(selectedGroupFilterId = groupId) }
    }

    fun computePersonalStats(aprendizUid: String, groupId: String? = _uiState.value.selectedGroupFilterId): EstadisticasAprendiz {
        val closed = _uiState.value.sessions.filter { it.estado == EstadoSesion.CERRADA }
        return calculateStatsUseCase.calculateForLearner(
            aprendizUid = aprendizUid,
            sesionesCerradas = closed,
            asistenciasPropias = _uiState.value.attendances,
            groupFilterId = groupId
        )
    }

    fun stopObserving() {
        groupsJob?.cancel()
        sessionsJob?.cancel()
        attendanceJob?.cancel()
        _uiState.value = LearnerUiState(isLoading = false)
    }

    override fun onCleared() {
        stopObserving()
        super.onCleared()
    }
}
