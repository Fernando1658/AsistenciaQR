package com.asistenciaqr.app.presentation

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
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.AuditRepository
import com.asistenciaqr.app.domain.repository.AuthRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.usecase.CalculateAttendanceStatsUseCase
import com.asistenciaqr.app.domain.usecase.CreateGroupUseCase
import com.asistenciaqr.app.domain.usecase.CreateSessionUseCase
import com.asistenciaqr.app.domain.usecase.CreateUserUseCase
import com.asistenciaqr.app.domain.usecase.ManageEnrollmentUseCase
import com.asistenciaqr.app.domain.usecase.RegenerateSessionQrUseCase
import com.asistenciaqr.app.domain.usecase.RegisterAttendanceUseCase
import com.asistenciaqr.app.domain.usecase.SendPasswordResetUseCase
import com.asistenciaqr.app.domain.usecase.SignInUseCase
import com.asistenciaqr.app.domain.usecase.SignOutUseCase
import com.asistenciaqr.app.domain.usecase.TransitionSessionStateUseCase
import com.asistenciaqr.app.domain.usecase.UpdateGroupUseCase
import com.asistenciaqr.app.domain.usecase.UpdateOwnProfileUseCase
import com.asistenciaqr.app.domain.usecase.UpdateUserByAdminUseCase
import com.asistenciaqr.app.domain.usecase.ValidateCurrentUserUseCase
import com.asistenciaqr.app.presentation.admin.AdminViewModel
import com.asistenciaqr.app.presentation.auth.AuthViewModel
import com.asistenciaqr.app.presentation.instructor.InstructorViewModel
import com.asistenciaqr.app.presentation.learner.LearnerViewModel
import com.asistenciaqr.app.presentation.learner.ScanResultUi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestWatcher
import org.junit.runner.Description

@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    private val dispatcher: TestDispatcher = StandardTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(dispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `AuthViewModel valida campos localmente, autentica usuario y limpia estado al cerrar sesion`() = runTest {
        val learner = Usuario("apr1", "Laura Gomez", "laura@edu.co", "300001", RolUsuario.APRENDIZ)
        val fakeAuthRepo = object : AuthRepository {
            override suspend fun signIn(email: String, password: String): DomainResult<Usuario> =
                if (password == "Valida123") DomainResult.Success(learner)
                else DomainResult.Error(AppError.InvalidCredentials)
            override suspend fun sendPasswordReset(email: String) = DomainResult.Success(Unit)
            override suspend fun getCurrentUserProfile(): DomainResult<Usuario?> = DomainResult.Success(null)
            override suspend fun updateOwnProfile(nombreCompleto: String, especialidad: String?) =
                DomainResult.Success(learner.copy(nombreCompleto = nombreCompleto))
            override suspend fun signOut() {}
        }

        val vm = AuthViewModel(
            SignInUseCase(fakeAuthRepo),
            SendPasswordResetUseCase(fakeAuthRepo),
            ValidateCurrentUserUseCase(fakeAuthRepo),
            UpdateOwnProfileUseCase(fakeAuthRepo),
            SignOutUseCase(fakeAuthRepo)
        )
        advanceUntilIdle()
        assertNull(vm.uiState.value.currentUser)

        vm.signIn("correo-malo", "123")
        assertNotNull(vm.uiState.value.emailError)
        assertNotNull(vm.uiState.value.passwordError)

        vm.signIn("laura@edu.co", "Valida123")
        advanceUntilIdle()
        assertEquals(learner, vm.uiState.value.currentUser)

        vm.sendPasswordReset("laura@edu.co")
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.resetSentMessage)

        vm.updateProfile("Laura Sofia Gomez", null)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.profileSavedMessage)

        vm.signOut()
        advanceUntilIdle()
        assertNull(vm.uiState.value.currentUser)
    }

    @Test
    fun `LearnerViewModel observa grupos y sesiones registra asistencia QR y calcula porcentaje personal`() = runTest {
        val group = Grupo("g1", "ADSO-01", "Software", estado = EstadoGrupo.ACTIVO)
        val sesClosed = SesionFormacion("s0", "g1", "i1", "Clase 0", "", 1000L, 2000L, EstadoSesion.CERRADA)
        val sesActive = SesionFormacion("s1", "g1", "i1", "Clase 1", "", 3000L, 4000L, EstadoSesion.ACTIVA, "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10")
        val att0 = Asistencia("s0_apr1", "s0", "g1", "apr1", "Laura", "300001", "tok-0")

        val fakeGroupRepo = object : GroupRepository {
            override fun observeGroupsForUser(uid: String, rol: RolUsuario) = flowOf(DomainResult.Success(listOf(group)))
            override fun observeEnrollmentsByGroup(groupId: String): Flow<DomainResult<List<Inscripcion>>> = flowOf(DomainResult.Success(emptyList()))
            override suspend fun createGroup(codigoFicha: String, nombre: String, descripcion: String, instructorUids: List<String>) = DomainResult.Error(AppError.Unexpected(""))
            override suspend fun updateGroup(groupId: String, codigoFicha: String, nombre: String, descripcion: String, estado: EstadoGrupo, instructorUids: List<String>) = DomainResult.Success(Unit)
            override suspend fun setEnrollmentStatus(groupId: String, aprendizUid: String, estado: EstadoInscripcion) = DomainResult.Success(Unit)
        }
        val fakeSessionRepo = object : SessionRepository {
            override fun observeSessionsForGroups(groupIds: List<String>) = flowOf(DomainResult.Success(listOf(sesActive, sesClosed)))
            override fun observeSessionById(sessionId: String) = flowOf(DomainResult.Success(sesActive))
            override suspend fun createSession(groupId: String, instructorUid: String, titulo: String, descripcion: String, inicioProgramadoMs: Long, finProgramadoMs: Long, duracionMinutos: Int, iniciarAhora: Boolean) = DomainResult.Error(AppError.Unexpected(""))
            override suspend fun transitionSessionState(sessionId: String, nuevoEstado: EstadoSesion, duracionMinutos: Int?) = DomainResult.Error(AppError.Unexpected(""))
            override suspend fun regenerateQr(sessionId: String, duracionMinutos: Int) = DomainResult.Error(AppError.Unexpected(""))
        }
        val fakeAttendanceRepo = object : AttendanceRepository {
            override suspend fun registerAttendance(payload: QrPayload): DomainResult<Asistencia> =
                if (payload.qrToken == sesActive.qrToken) {
                    DomainResult.Success(Asistencia("s1_apr1", "s1", "g1", "apr1", "Laura", "300001", payload.qrToken, registradoEnMs = 3500L))
                } else {
                    DomainResult.Error(AppError.QrExpiredOrReplaced)
                }
            override fun observeAttendanceBySession(sessionId: String) = flowOf(DomainResult.Success(emptyList<Asistencia>()))
            override fun observeAttendanceByLearner(aprendizUid: String) = flowOf(DomainResult.Success(listOf(att0)))
            override suspend fun getAttendanceByGroup(groupId: String) = DomainResult.Success(listOf(att0))
        }

        val vm = LearnerViewModel(
            fakeGroupRepo,
            fakeSessionRepo,
            fakeAttendanceRepo,
            RegisterAttendanceUseCase(fakeAttendanceRepo),
            CalculateAttendanceStatsUseCase()
        )
        vm.startObserving("apr1")
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.groups.size)
        assertEquals(2, vm.uiState.value.sessions.size)
        val personal = vm.computePersonalStats("apr1")
        assertEquals(100.0, personal.porcentajePersonal!!, 0.001)

        vm.submitQrPayload(QrPayload(1, "s1", "g1", sesActive.qrToken!!).toJson())
        advanceUntilIdle()
        assertTrue(vm.uiState.value.scanResult is ScanResultUi.Success)

        vm.clearScanResult()
        vm.submitQrPayload(QrPayload(1, "s1", "g1", "token-reemplazado-123456").toJson())
        advanceUntilIdle()
        assertTrue(vm.uiState.value.scanResult is ScanResultUi.Rejected)

        vm.stopObserving()
        assertEquals(0, vm.uiState.value.groups.size)
    }

    @Test
    fun `InstructorViewModel y AdminViewModel gestionan sesiones, reportes, usuarios y grupos`() = runTest {
        val group = Grupo("g1", "ADSO-01", "Software", estado = EstadoGrupo.ACTIVO, instructorUids = listOf("i1"))
        val sesActive = SesionFormacion("s1", "g1", "i1", "Clase 1", "", 1000L, 5000L, EstadoSesion.ACTIVA, "tok-1234567890abcdef")
        val enrollment = Inscripcion("g1_a1", "g1", "a1", EstadoInscripcion.ACTIVA)
        val learner = Usuario("a1", "Laura Gomez", "laura@edu.co", "300001", RolUsuario.APRENDIZ)
        val audit = EventoAuditoria("log1", "adm1", "GROUP_CREATED", "GROUP", "g1", "Creacion")

        val fakeUserRepo = object : UserRepository {
            override fun observeAllUsers() = flowOf(DomainResult.Success(listOf(learner)))
            override suspend fun getUsersByIds(uids: List<String>) = DomainResult.Success(listOf(learner))
            override suspend fun createUserWithAuth(nombreCompleto: String, email: String, documento: String, passwordTemporal: String, rol: RolUsuario, especialidad: String?) =
                DomainResult.Success(Usuario("u_new", nombreCompleto, email, documento, rol, especialidad))
            override suspend fun updateUserByAdmin(targetUid: String, nombreCompleto: String, documento: String, rol: RolUsuario, especialidad: String?, activo: Boolean) =
                DomainResult.Success(Unit)
        }
        val fakeGroupRepo = object : GroupRepository {
            override fun observeGroupsForUser(uid: String, rol: RolUsuario) = flowOf(DomainResult.Success(listOf(group)))
            override fun observeEnrollmentsByGroup(groupId: String) = flowOf(DomainResult.Success(listOf(enrollment)))
            override suspend fun createGroup(codigoFicha: String, nombre: String, descripcion: String, instructorUids: List<String>) =
                DomainResult.Success(group.copy(codigoFicha = codigoFicha, nombre = nombre))
            override suspend fun updateGroup(groupId: String, codigoFicha: String, nombre: String, descripcion: String, estado: EstadoGrupo, instructorUids: List<String>) =
                DomainResult.Success(Unit)
            override suspend fun setEnrollmentStatus(groupId: String, aprendizUid: String, estado: EstadoInscripcion) =
                DomainResult.Success(Unit)
        }
        val fakeSessionRepo = object : SessionRepository {
            override fun observeSessionsForGroups(groupIds: List<String>) = flowOf(DomainResult.Success(listOf(sesActive)))
            override fun observeSessionById(sessionId: String) = flowOf(DomainResult.Success(sesActive))
            override suspend fun createSession(groupId: String, instructorUid: String, titulo: String, descripcion: String, inicioProgramadoMs: Long, finProgramadoMs: Long, duracionMinutos: Int, iniciarAhora: Boolean) =
                DomainResult.Success(sesActive.copy(titulo = titulo))
            override suspend fun transitionSessionState(sessionId: String, nuevoEstado: EstadoSesion, duracionMinutos: Int?) =
                DomainResult.Success(sesActive.copy(estado = nuevoEstado))
            override suspend fun regenerateQr(sessionId: String, duracionMinutos: Int) =
                DomainResult.Success(sesActive.copy(qrToken = "nuevo-token-9876543210", duracionMinutos = duracionMinutos))
        }
        val fakeAttendanceRepo = object : AttendanceRepository {
            override suspend fun registerAttendance(payload: QrPayload) = DomainResult.Error(AppError.Unexpected(""))
            override fun observeAttendanceBySession(sessionId: String) = flowOf(DomainResult.Success(emptyList<Asistencia>()))
            override fun observeAttendanceByLearner(aprendizUid: String) = flowOf(DomainResult.Success(emptyList<Asistencia>()))
            override suspend fun getAttendanceByGroup(groupId: String) = DomainResult.Success(emptyList<Asistencia>())
        }
        val fakeAuditRepo = object : AuditRepository {
            override fun observeRecentLogs(limit: Int) = flowOf(DomainResult.Success(listOf(audit)))
            override suspend fun logEvent(accion: String, entidadTipo: String, entidadId: String, detalle: String) {}
        }

        val instVm = InstructorViewModel(
            fakeGroupRepo, fakeSessionRepo, fakeAttendanceRepo, fakeUserRepo,
            CreateSessionUseCase(fakeSessionRepo),
            TransitionSessionStateUseCase(fakeSessionRepo),
            RegenerateSessionQrUseCase(fakeSessionRepo),
            CalculateAttendanceStatsUseCase()
        )
        instVm.startObserving("i1")
        advanceUntilIdle()
        assertEquals(1, instVm.uiState.value.groups.size)

        var activeNavId = ""
        instVm.createSession(group, "i1", "Taller QR", "", 1000L, 5000L, 5, true) { sId, _ -> activeNavId = sId }
        advanceUntilIdle()
        assertEquals("s1", activeNavId)

        instVm.regenerateQr(sesActive, 15)
        advanceUntilIdle()
        assertEquals(15, instVm.uiState.value.activeSession?.duracionMinutos)

        assertNull(instVm.calculateGroupReport("g1", 5000L, 1000L))
        assertNotNull(instVm.uiState.value.errorMessage)
        instVm.stopObserving()

        val adminVm = AdminViewModel(
            fakeUserRepo, fakeGroupRepo, fakeSessionRepo, fakeAttendanceRepo, fakeAuditRepo,
            CreateUserUseCase(fakeUserRepo),
            UpdateUserByAdminUseCase(fakeUserRepo),
            CreateGroupUseCase(fakeGroupRepo),
            UpdateGroupUseCase(fakeGroupRepo),
            ManageEnrollmentUseCase(fakeGroupRepo)
        )
        adminVm.startObserving("adm1")
        advanceUntilIdle()
        assertEquals(1, adminVm.uiState.value.users.size)
        assertEquals(1, adminVm.uiState.value.auditLogs.size)
        assertEquals(1, adminVm.openSessionsCount())

        adminVm.createGroup("ADSO-99", "Nuevo Grupo", "", listOf("i1"))
        advanceUntilIdle()
        assertNotNull(adminVm.uiState.value.actionSuccess)
        adminVm.stopObserving()
        assertEquals(0, adminVm.uiState.value.users.size)
    }
}
