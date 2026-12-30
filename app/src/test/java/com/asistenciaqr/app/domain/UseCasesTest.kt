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
            Inscripcion("grp1_u$i", "grp1", "u$i", EstadoInscripcion.ACTIVA)
        } + Inscripcion("grp1_u99", "grp1", "u99", EstadoInscripcion.INACTIVA)

        val attendances = (1..7).map { i ->
            Asistencia("ses1_u$i", "ses1", "grp1", "u$i", "Aprendiz $i", "300000$i", "tok-1234567890abcdef")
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
    fun `calculateForGroup y calculateForLearner calculan resumen consolidado con filtro de fechas y grupos`() {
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

        val filteredReport = calcStats.calculateForGroup("g1", enrollments, sessions, attendances, desdeMs = 4000L, hastaMs = 6000L)
        assertEquals(1, filteredReport.sesionesEvaluadas)
        assertEquals(50.0, filteredReport.porcentajeGlobal!!, 0.001)

        val noClosedReport = calcStats.calculateForGroup("g_empty", enrollments, sessions, attendances)
        assertNull(noClosedReport.porcentajeGlobal)

        val learner1Stats = calcStats.calculateForLearner("a1", sessions.filter { it.estado == EstadoSesion.CERRADA }, attendances.filter { it.aprendizUid == "a1" })
        assertEquals(2, learner1Stats.totalAsistidas)
        assertEquals(0, learner1Stats.totalAusencias)
        assertEquals(100.0, learner1Stats.porcentajePersonal!!, 0.001)

        val learner2Stats = calcStats.calculateForLearner("a2", sessions.filter { it.estado == EstadoSesion.CERRADA }, attendances.filter { it.aprendizUid == "a2" }, groupFilterId = "g1")
        assertEquals(1, learner2Stats.totalAsistidas)
        assertEquals(1, learner2Stats.totalAusencias)
        assertEquals(50.0, learner2Stats.porcentajePersonal!!, 0.001)

        val learnerEmpty = calcStats.calculateForLearner("a3", emptyList(), emptyList())
        assertNull(learnerEmpty.porcentajePersonal)
    }

    @Test
    fun `AuthUseCases validan entradas, normalizan correo, actualizan perfil y cierran sesion`() = runTest {
        var signedOut = false
        var lastEmail = ""
        val user = Usuario("u1", "Laura Gomez", "laura@edu.co", "300001", RolUsuario.APRENDIZ)
        val fakeAuth = object : AuthRepository {
            override suspend fun signIn(email: String, password: String): DomainResult<Usuario> {
                lastEmail = email
                return DomainResult.Success(user)
            }
            override suspend fun sendPasswordReset(email: String): DomainResult<Unit> {
                lastEmail = email
                return DomainResult.Success(Unit)
            }
            override suspend fun getCurrentUserProfile() = DomainResult.Success(user)
            override suspend fun updateOwnProfile(nombreCompleto: String, especialidad: String?) =
                DomainResult.Success(user.copy(nombreCompleto = nombreCompleto, especialidad = especialidad))
            override suspend fun signOut() { signedOut = true }
        }

        assertTrue(SignInUseCase(fakeAuth)("bad-email", "Secret123") is DomainResult.Error)
        assertTrue(SignInUseCase(fakeAuth)("laura@edu.co", "123") is DomainResult.Error)
        assertTrue(SignInUseCase(fakeAuth)("  LAURA@EDU.CO ", "Secret123") is DomainResult.Success)
        assertEquals("laura@edu.co", lastEmail)

        assertTrue(SendPasswordResetUseCase(fakeAuth)("bad") is DomainResult.Error)
        assertTrue(SendPasswordResetUseCase(fakeAuth)("  LAURA@EDU.CO ") is DomainResult.Success)

        assertEquals(user, (ValidateCurrentUserUseCase(fakeAuth)() as DomainResult.Success).data)

        assertTrue(UpdateOwnProfileUseCase(fakeAuth)("ab", null) is DomainResult.Error)
        assertTrue(UpdateOwnProfileUseCase(fakeAuth)("Nombre Valido", "e".repeat(101)) is DomainResult.Error)
        val updated = UpdateOwnProfileUseCase(fakeAuth)(" Laura Sofia ", "  Kotlin  ")
        assertEquals("Laura Sofia", (updated as DomainResult.Success).data.nombreCompleto)
        assertEquals("Kotlin", updated.data.especialidad)

        SignOutUseCase(fakeAuth)()
        assertTrue(signedOut)
    }

    @Test
    fun `UserAndGroupUseCases validan formularios, RN-16, normalizacion y matriculas`() = runTest {
        val fakeUserRepo = object : UserRepository {
            override fun observeAllUsers(): Flow<DomainResult<List<Usuario>>> = emptyFlow()
            override suspend fun getUsersByIds(uids: List<String>) = DomainResult.Success(emptyList<Usuario>())
            override suspend fun createUserWithAuth(nombreCompleto: String, email: String, documento: String, passwordTemporal: String, rol: RolUsuario, especialidad: String?) =
                DomainResult.Success(Usuario("u_new", nombreCompleto, email, documento, rol, especialidad))
            override suspend fun updateUserByAdmin(targetUid: String, nombreCompleto: String, documento: String, rol: RolUsuario, especialidad: String?, activo: Boolean) =
                DomainResult.Success(Unit)
        }

        val createUsr = CreateUserUseCase(fakeUserRepo)
        assertTrue(createUsr("ab", "a@b.co", "12345", "123456", RolUsuario.APRENDIZ, null) is DomainResult.Error)
        assertTrue(createUsr("Ana Perez", "bad", "12345", "123456", RolUsuario.APRENDIZ, null) is DomainResult.Error)
        assertTrue(createUsr("Ana Perez", "ana@edu.co", "12", "123456", RolUsuario.APRENDIZ, null) is DomainResult.Error)
        assertTrue(createUsr("Ana Perez", "ana@edu.co", "12345", "123", RolUsuario.APRENDIZ, null) is DomainResult.Error)
        val createdUsr = createUsr(" Ana Perez ", " ANA@EDU.CO ", " 10045218 ", "Pass123!", RolUsuario.INSTRUCTOR, " Android ")
        assertTrue(createdUsr is DomainResult.Success)
        assertEquals("ana@edu.co", (createdUsr as DomainResult.Success).data.email)

        val updateUsr = UpdateUserByAdminUseCase(fakeUserRepo)
        assertTrue(updateUsr("adm1", "adm1", "Admin", "100001", RolUsuario.ADMINISTRADOR, null, false) is DomainResult.Error)
        assertTrue(updateUsr("adm1", "adm1", "Admin", "100001", RolUsuario.INSTRUCTOR, null, true) is DomainResult.Error)
        assertTrue(updateUsr("adm1", "apr2", "Laura Gomez", "300001", RolUsuario.APRENDIZ, null, false) is DomainResult.Success)

        val fakeGroupRepo = object : GroupRepository {
            override fun observeGroupsForUser(uid: String, rol: RolUsuario): Flow<DomainResult<List<Grupo>>> = emptyFlow()
            override fun observeEnrollmentsByGroup(groupId: String): Flow<DomainResult<List<Inscripcion>>> = emptyFlow()
            override suspend fun createGroup(codigoFicha: String, nombre: String, descripcion: String, instructorUids: List<String>) =
                DomainResult.Success(Grupo("g1", codigoFicha, nombre, descripcion, EstadoGrupo.ACTIVO, instructorUids))
            override suspend fun updateGroup(groupId: String, codigoFicha: String, nombre: String, descripcion: String, estado: EstadoGrupo, instructorUids: List<String>) =
                DomainResult.Success(Unit)
            override suspend fun setEnrollmentStatus(groupId: String, aprendizUid: String, estado: EstadoInscripcion) =
                DomainResult.Success(Unit)
        }

        val createGrp = CreateGroupUseCase(fakeGroupRepo)
        assertTrue(createGrp("1", "Nombre", "", emptyList()) is DomainResult.Error)
        val grpOk = createGrp(" adso-01 ", " Desarrollo ", " Jornada ", listOf("i1", "i1"))
        assertEquals("ADSO-01", (grpOk as DomainResult.Success).data.codigoFicha)
        assertEquals(listOf("i1"), grpOk.data.instructorUids)

        val updateGrp = UpdateGroupUseCase(fakeGroupRepo)
        assertTrue(updateGrp("g1", "adso-01", "AB", "", EstadoGrupo.ACTIVO, emptyList()) is DomainResult.Error)
        assertTrue(updateGrp("g1", "adso-01", "Desarrollo", "", EstadoGrupo.INACTIVO, listOf("i1")) is DomainResult.Success)

        val enroll = ManageEnrollmentUseCase(fakeGroupRepo)
        assertTrue(enroll("", "apr1", EstadoInscripcion.ACTIVA) is DomainResult.Error)
        assertTrue(enroll("g1", "apr1", EstadoInscripcion.ACTIVA) is DomainResult.Success)
    }

    @Test
    fun `SessionAndQrUseCases validan transiciones, grupo activo, permisos y regeneracion QR`() = runTest {
        val fakeSessionRepo = object : SessionRepository {
            override fun observeSessionsForGroups(groupIds: List<String>): Flow<DomainResult<List<SesionFormacion>>> = emptyFlow()
            override fun observeSessionById(sessionId: String): Flow<DomainResult<SesionFormacion?>> = emptyFlow()
            override suspend fun createSession(groupId: String, instructorUid: String, titulo: String, descripcion: String, inicioProgramadoMs: Long, finProgramadoMs: Long, duracionMinutos: Int, iniciarAhora: Boolean) =
                DomainResult.Success(SesionFormacion("s1", groupId, instructorUid, titulo, descripcion, inicioProgramadoMs, finProgramadoMs, if (iniciarAhora) EstadoSesion.ACTIVA else EstadoSesion.PROGRAMADA))
            override suspend fun transitionSessionState(sessionId: String, nuevoEstado: EstadoSesion, duracionMinutos: Int?) =
                DomainResult.Success(SesionFormacion(sessionId, "g1", "i1", "Ses", "", 1000L, 5000L, nuevoEstado))
            override suspend fun regenerateQr(sessionId: String, duracionMinutos: Int) =
                DomainResult.Success(SesionFormacion(sessionId, "g1", "i1", "Ses", "", 1000L, 5000L, EstadoSesion.ACTIVA, "new-tok-1234567890", duracionMinutos))
        }

        val createSes = CreateSessionUseCase(fakeSessionRepo)
        val inactiveGroup = Grupo("g1", "ADSO-01", "Grupo", "", EstadoGrupo.INACTIVO, listOf("i1"))
        assertTrue(createSes(inactiveGroup, "i1", RolUsuario.INSTRUCTOR, "Clase 1", "", 1000L, 5000L, 5, true) is DomainResult.Error)

        val activeGroup = Grupo("g1", "ADSO-01", "Grupo", "", EstadoGrupo.ACTIVO, listOf("i1"))
        val unauthorized = createSes(activeGroup, "i2", RolUsuario.INSTRUCTOR, "Clase 1", "", 1000L, 5000L, 5, true)
        assertEquals(AppError.PermissionDenied, (unauthorized as DomainResult.Error).error)
        assertTrue(createSes(activeGroup, "adm1", RolUsuario.ADMINISTRADOR, "Clase Admin", "", 1000L, 5000L, 5, false) is DomainResult.Success)
        assertTrue(createSes(activeGroup, "i1", RolUsuario.INSTRUCTOR, "Clase 1", "", 1000L, 5000L, 5, true) is DomainResult.Success)

        val transition = TransitionSessionStateUseCase(fakeSessionRepo)
        val sesClosed = SesionFormacion("s1", "g1", "i1", "Ses", "", 1000L, 5000L, EstadoSesion.CERRADA)
        assertTrue(transition(sesClosed, EstadoSesion.ACTIVA) is DomainResult.Error)

        val sesProg = sesClosed.copy(estado = EstadoSesion.PROGRAMADA)
        assertTrue(transition(sesProg, EstadoSesion.ACTIVA, duracionMinutos = 0) is DomainResult.Error)
        assertTrue(transition(sesProg, EstadoSesion.ACTIVA, duracionMinutos = 10) is DomainResult.Success)

        val regen = RegenerateSessionQrUseCase(fakeSessionRepo)
        assertEquals(AppError.SessionNotActive, (regen(sesClosed, 5) as DomainResult.Error).error)
        val sesActive = sesClosed.copy(estado = EstadoSesion.ACTIVA)
        assertTrue(regen(sesActive, 99) is DomainResult.Error)
        assertTrue(regen(sesActive, 10) is DomainResult.Success)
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
}
