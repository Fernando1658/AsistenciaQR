package com.asistenciaqr.app.domain

import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.QrPayload
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.repository.AuthRepository
import com.asistenciaqr.app.domain.repository.GroupRepository
import com.asistenciaqr.app.domain.repository.SessionRepository
import com.asistenciaqr.app.domain.repository.UserRepository
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.usecase.CalculateAttendanceStatsUseCase
import com.asistenciaqr.app.domain.usecase.CreateSessionUseCase
import com.asistenciaqr.app.domain.usecase.RegisterAttendanceUseCase
import com.asistenciaqr.app.domain.usecase.SignInUseCase
import com.asistenciaqr.app.domain.usecase.UpdateUserByAdminUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UseCasesTest {

    private val calcStats = CalculateAttendanceStatsUseCase()

    @Test
    fun `CP-REP-03 CalculateAttendanceStatsUseCase calcula presentes, ausentes y evita division por cero`() {
        val enrollments = (1..10).map { i ->
            Inscripcion(
                enrollmentId = "grp1_u$i",
                groupId = "grp1",
                aprendizUid = "u$i",
                estado = EstadoInscripcion.ACTIVA
            )
        } + Inscripcion("grp1_u99", "grp1", "u99", EstadoInscripcion.INACTIVA)

        val attendances = (1..7).map { i ->
            Asistencia(
                attendanceId = "ses1_u$i",
                sessionId = "ses1",
                groupId = "grp1",
                aprendizUid = "u$i",
                aprendizNombre = "Aprendiz $i",
                aprendizDocumento = "300000$i",
                qrTokenUsado = "tok-1234567890abcdef"
            )
        }

        val stats = calcStats.calculateForSession(enrollments, attendances)
        assertEquals(10, stats.totalEsperado)
        assertEquals(7, stats.totalPresentes)
        assertEquals(3, stats.totalAusentes)
        assertEquals(70.0, stats.porcentaje!!, 0.001)
        assertEquals(listOf("u8", "u9", "u10"), stats.idsAusentes)

        val emptyStats = calcStats.calculateForSession(emptyList(), emptyList())
        assertEquals(0, emptyStats.totalEsperado)
        assertNull(emptyStats.porcentaje)
    }

    @Test
    fun `calculateForGroup y calculateForLearner calculan resumen consolidado con filtro de fechas`() {
        val enrollments = listOf(
            Inscripcion("g1_a1", "g1", "a1", EstadoInscripcion.ACTIVA),
            Inscripcion("g1_a2", "g1", "a2", EstadoInscripcion.ACTIVA)
        )
        val sessions = listOf(
            SesionFormacion("s1", "g1", "i1", "Ses 1", "", 1000L, 2000L, EstadoSesion.CERRADA),
            SesionFormacion("s2", "g1", "i1", "Ses 2", "", 5000L, 6000L, EstadoSesion.CERRADA),
            SesionFormacion("s3", "g1", "i1", "Ses 3", "", 7000L, 8000L, EstadoSesion.ACTIVA)
        )
        val attendances = listOf(
            Asistencia("s1_a1", "s1", "g1", "a1", "A1", "10001", "tok-1234567890abcdef"),
            Asistencia("s1_a2", "s1", "g1", "a2", "A2", "10002", "tok-1234567890abcdef"),
            Asistencia("s2_a1", "s2", "g1", "a1", "A1", "10001", "tok-1234567890abcdef")
        )

        val grpReport = calcStats.calculateForGroup("g1", enrollments, sessions, attendances)
        assertEquals(2, grpReport.sesionesEvaluadas)
        assertEquals(4, grpReport.totalRegistrosEsperados)
        assertEquals(3, grpReport.totalPresentes)
        assertEquals(1, grpReport.totalAusentes)
        assertEquals(75.0, grpReport.porcentajeGlobal!!, 0.001)

        val learner1Stats = calcStats.calculateForLearner("a1", sessions.filter { it.estado == EstadoSesion.CERRADA }, attendances.filter { it.aprendizUid == "a1" })
        assertEquals(2, learner1Stats.totalAsistidas)
        assertEquals(0, learner1Stats.totalAusencias)
        assertEquals(100.0, learner1Stats.porcentajePersonal!!, 0.001)

        val learner2Stats = calcStats.calculateForLearner("a2", sessions.filter { it.estado == EstadoSesion.CERRADA }, attendances.filter { it.aprendizUid == "a2" })
        assertEquals(1, learner2Stats.totalAsistidas)
        assertEquals(1, learner2Stats.totalAusencias)
        assertEquals(50.0, learner2Stats.porcentajePersonal!!, 0.001)
    }

    @Test
    fun `UpdateUserByAdminUseCase bloquea auto-desactivacion y degradacion de rol Admin (RN-16)`() = runTest {
        val fakeRepo = object : UserRepository {
            override fun observeAllUsers(): Flow<DomainResult<List<Usuario>>> = emptyFlow()
            override suspend fun getUsersByIds(uids: List<String>) = DomainResult.Success(emptyList<Usuario>())
            override suspend fun createUserWithAuth(nombreCompleto: String, email: String, documento: String, passwordTemporal: String, rol: RolUsuario, especialidad: String?) =
                DomainResult.Error(AppError.Unexpected("No usado"))
            override suspend fun updateUserByAdmin(targetUid: String, nombreCompleto: String, documento: String, rol: RolUsuario, especialidad: String?, activo: Boolean) =
                DomainResult.Success(Unit)
        }
        val useCase = UpdateUserByAdminUseCase(fakeRepo)

        val selfDeactivate = useCase("adm1", "adm1", "Admin Uno", "10000001", RolUsuario.ADMINISTRADOR, null, false)
        assertTrue(selfDeactivate is DomainResult.Error)

        val selfDowngrade = useCase("adm1", "adm1", "Admin Uno", "10000001", RolUsuario.INSTRUCTOR, null, true)
        assertTrue(selfDowngrade is DomainResult.Error)

        val otherUpdate = useCase("adm1", "apr2", "Laura Gomez", "30000001", RolUsuario.APRENDIZ, null, false)
        assertTrue(otherUpdate is DomainResult.Success)
    }

    @Test
    fun `CreateSessionUseCase rechaza grupo inactivo e instructor ajeno`() = runTest {
        val fakeSessionRepo = object : SessionRepository {
            override fun observeSessionsForGroups(groupIds: List<String>): Flow<DomainResult<List<SesionFormacion>>> = emptyFlow()
            override fun observeSessionById(sessionId: String): Flow<DomainResult<SesionFormacion?>> = emptyFlow()
            override suspend fun createSession(groupId: String, instructorUid: String, titulo: String, descripcion: String, inicioProgramadoMs: Long, finProgramadoMs: Long, duracionMinutos: Int, iniciarAhora: Boolean) =
                DomainResult.Success(SesionFormacion("s1", groupId, instructorUid, titulo, descripcion, inicioProgramadoMs, finProgramadoMs, EstadoSesion.ACTIVA))
            override suspend fun transitionSessionState(sessionId: String, nuevoEstado: EstadoSesion, duracionMinutos: Int?) =
                DomainResult.Error(AppError.Unexpected("No usado"))
            override suspend fun regenerateQr(sessionId: String, duracionMinutos: Int) =
                DomainResult.Error(AppError.Unexpected("No usado"))
        }
        val useCase = CreateSessionUseCase(fakeSessionRepo)
        val inactiveGroup = Grupo("g1", "ADSO-01", "Grupo", "", EstadoGrupo.INACTIVO, listOf("i1"))
        val resInactive = useCase(inactiveGroup, "i1", RolUsuario.INSTRUCTOR, "Clase 1", "", 1000L, 5000L, 5, true)
        assertTrue(resInactive is DomainResult.Error)

        val activeGroup = Grupo("g1", "ADSO-01", "Grupo", "", EstadoGrupo.ACTIVO, listOf("i1"))
        val resUnauthorized = useCase(activeGroup, "i2", RolUsuario.INSTRUCTOR, "Clase 1", "", 1000L, 5000L, 5, true)
        assertTrue(resUnauthorized is DomainResult.Error)
        assertEquals(AppError.PermissionDenied, (resUnauthorized as DomainResult.Error).error)

        val resValid = useCase(activeGroup, "i1", RolUsuario.INSTRUCTOR, "Clase 1", "", 1000L, 5000L, 5, true)
        assertTrue(resValid is DomainResult.Success)
    }

    @Test
    fun `RegisterAttendanceUseCase rechaza QR invalido antes de invocar repositorio y delega payload valido`() = runTest {
        var repoCalled = false
        val fakeAttendanceRepo = object : AttendanceRepository {
            override suspend fun registerAttendance(payload: QrPayload): DomainResult<Asistencia> {
                repoCalled = true
                return DomainResult.Success(
                    Asistencia("${payload.sessionId}_u1", payload.sessionId, payload.groupId, "u1", "Laura", "30001", payload.qrToken)
                )
            }
            override fun observeAttendanceBySession(sessionId: String): Flow<DomainResult<List<Asistencia>>> = emptyFlow()
            override fun observeAttendanceByLearner(aprendizUid: String): Flow<DomainResult<List<Asistencia>>> = emptyFlow()
            override suspend fun getAttendanceByGroup(groupId: String) = DomainResult.Success(emptyList<Asistencia>())
        }
        val useCase = RegisterAttendanceUseCase(fakeAttendanceRepo)
        val bad = useCase("QR_EXTERNO_INVALIDO")
        assertTrue(bad is DomainResult.Error)
        assertEquals(false, repoCalled)

        val ok = useCase(QrPayload(1, "ses1", "grp1", "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10").toJson())
        assertTrue(ok is DomainResult.Success)
        assertEquals(true, repoCalled)
    }

    @Test
    fun `SignInUseCase normaliza correo antes de autenticar`() = runTest {
        var receivedEmail = ""
        val fakeAuth = object : AuthRepository {
            override suspend fun signIn(email: String, password: String): DomainResult<Usuario> {
                receivedEmail = email
                return DomainResult.Success(Usuario("u1", "Laura", email, "300001", RolUsuario.APRENDIZ))
            }
            override suspend fun sendPasswordReset(email: String) = DomainResult.Success(Unit)
            override suspend fun getCurrentUserProfile() = DomainResult.Success(null)
            override suspend fun updateOwnProfile(nombreCompleto: String, especialidad: String?) = DomainResult.Error(AppError.Unexpected(""))
            override suspend fun signOut() {}
        }
        val res = SignInUseCase(fakeAuth)("  LAURA@AsistenciaQR.EDU.CO ", "Secret123")
        assertTrue(res is DomainResult.Success)
        assertEquals("laura@asistenciaqr.edu.co", receivedEmail)
    }
}
