package com.asistenciaqr.app.domain

import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.QrPayload
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.domain.result.AppError
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.validator.FormValidator
import com.asistenciaqr.app.domain.validator.QrPayloadParser
import com.asistenciaqr.app.domain.validator.SessionStateMachine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsAndQrParserTest {

    @Test
    fun `validarEmail acepta correos validos y rechaza formatos erroneos`() {
        assertNull(FormValidator.validarEmail("laura.gomez@asistenciaqr.edu.co"))
        assertNotNull(FormValidator.validarEmail(""))
        assertNotNull(FormValidator.validarEmail("sin-arroba.edu"))
        assertNotNull(FormValidator.validarEmail("usuario@dominio"))
        assertNotNull(FormValidator.validarEmail("${"a".repeat(145)}@correo.co"))
    }

    @Test
    fun `validarPassword, validarNombre, validarDocumento, validarCodigoGrupo y textos opcionales`() {
        assertNull(FormValidator.validarPassword("Secreta123"))
        assertNotNull(FormValidator.validarPassword(""))
        assertNotNull(FormValidator.validarPassword("12345"))

        assertNull(FormValidator.validarNombre("Carlos Mendez"))
        assertNotNull(FormValidator.validarNombre("Ab"))
        assertNotNull(FormValidator.validarNombre("123456"))
        assertNotNull(FormValidator.validarNombre("a".repeat(121)))

        assertNull(FormValidator.validarDocumento("1004521890"))
        assertNull(FormValidator.validarDocumento("CC-998811"))
        assertNotNull(FormValidator.validarDocumento(""))
        assertNotNull(FormValidator.validarDocumento("123"))
        assertNotNull(FormValidator.validarDocumento("100 452"))

        assertNull(FormValidator.validarCodigoGrupo("adso-3407799"))
        assertNotNull(FormValidator.validarCodigoGrupo(""))
        assertNotNull(FormValidator.validarCodigoGrupo("AB"))
        assertNotNull(FormValidator.validarCodigoGrupo("ADSO 01!"))

        assertNull(FormValidator.validarEspecialidad(null))
        assertNull(FormValidator.validarEspecialidad("Kotlin y Firebase"))
        assertNotNull(FormValidator.validarEspecialidad("x".repeat(101)))

        assertNull(FormValidator.validarDescripcion(null))
        assertNull(FormValidator.validarDescripcion("Jornada Diurna"))
        assertNotNull(FormValidator.validarDescripcion("d".repeat(301)))
    }

    @Test
    fun `validarSesion verifica fin posterior a inicio y TTL entre 1 y 60 minutos`() {
        assertNull(FormValidator.validarSesion("Clase Kotlin Flows", 1000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("AB", 1000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("t".repeat(121), 1000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("Clase valida", 5000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("Clase valida", 6000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("Clase valida", 1000L, 5000L, 0))
        assertNotNull(FormValidator.validarSesion("Clase valida", 1000L, 5000L, 61))
        assertNotNull(FormValidator.validarRangoFechas(2000L, 1000L))
        assertNull(FormValidator.validarRangoFechas(1000L, 2000L))
    }

    @Test
    fun `SessionStateMachine impide reabrir sesiones cerradas o canceladas`() {
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.PROGRAMADA))
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.ACTIVA))
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.CANCELADA))
        assertFalse(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.CERRADA))

        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.ACTIVA, EstadoSesion.ACTIVA))
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.ACTIVA, EstadoSesion.CERRADA))
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.ACTIVA, EstadoSesion.CANCELADA))

        assertFalse(SessionStateMachine.puedeTransicionar(EstadoSesion.CERRADA, EstadoSesion.ACTIVA))
        assertFalse(SessionStateMachine.puedeTransicionar(EstadoSesion.CANCELADA, EstadoSesion.ACTIVA))
    }

    @Test
    fun `QrPayloadParser decodifica QR v1 valido y rechaza QR ajenos o corruptos`() {
        val payload = QrPayload(
            version = 1,
            sessionId = "ses_01",
            groupId = "grp_adso",
            qrToken = "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"
        )
        val parsed = QrPayloadParser.parse(payload.toJson())
        assertTrue(parsed is DomainResult.Success)
        assertEquals(payload, (parsed as DomainResult.Success).data)

        val externalQr = QrPayloadParser.parse("https://google.com")
        assertTrue(externalQr is DomainResult.Error)
        assertEquals(AppError.InvalidQrPayload, (externalQr as DomainResult.Error).error)

        val wrongVersion = QrPayloadParser.parse("""{"v":2,"sessionId":"s1","groupId":"g1","qrToken":"9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"}""")
        assertTrue(wrongVersion is DomainResult.Error)

        val blankSession = QrPayloadParser.parse("""{"v":1,"sessionId":"   ","groupId":"g1","qrToken":"9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10"}""")
        assertTrue(blankSession is DomainResult.Error)

        val shortToken = QrPayloadParser.parse("""{"v":1,"sessionId":"s1","groupId":"g1","qrToken":"corto"}""")
        assertTrue(shortToken is DomainResult.Error)
    }

    @Test
    fun `modelos de dominio evaluan vigencia QR, pertenencia e inactivacion correctamente`() {
        val usuarioActivo = Usuario("u1", "Laura", "laura@edu.co", "100001", RolUsuario.APRENDIZ, activo = true)
        val usuarioInactivo = usuarioActivo.copy(activo = false)
        assertTrue(usuarioActivo.puedeOperar())
        assertFalse(usuarioInactivo.puedeOperar())

        val grupo = Grupo("g1", "ADSO-01", "Software", estado = EstadoGrupo.ACTIVO, instructorUids = listOf("i1"))
        assertTrue(grupo.tieneInstructor("i1"))
        assertFalse(grupo.tieneInstructor("i2"))

        val inscripcionActiva = Inscripcion("g1_u1", "g1", "u1", EstadoInscripcion.ACTIVA)
        assertTrue(inscripcionActiva.estaActiva())
        assertFalse(inscripcionActiva.copy(estado = EstadoInscripcion.INACTIVA).estaActiva())

        val sesion = SesionFormacion(
            sessionId = "s1",
            groupId = "g1",
            instructorUid = "i1",
            titulo = "Clase 1",
            inicioProgramadoMs = 1000L,
            finProgramadoMs = 5000L,
            estado = EstadoSesion.ACTIVA,
            qrToken = "9f8c2a1b-4d3e-4a7f-9b12-0c5e8a7d6f10",
            qrExpiresAtEpochMs = 10_000L
        )
        assertTrue(sesion.estaVigente(10_000L))
        assertFalse(sesion.estaVigente(10_001L))
        assertFalse(sesion.copy(qrExpiresAtEpochMs = null).estaVigente(5_000L))
        assertFalse(sesion.copy(estado = EstadoSesion.CERRADA).estaVigente(5_000L))
    }
}
