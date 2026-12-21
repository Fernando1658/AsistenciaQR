package com.asistenciaqr.app.domain

import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.QrPayload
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
    }

    @Test
    fun `validarNombre y validarDocumento cumplen reglas de longitud y formato`() {
        assertNull(FormValidator.validarNombre("Carlos Mendez"))
        assertNotNull(FormValidator.validarNombre("Ab"))
        assertNotNull(FormValidator.validarNombre("123456"))

        assertNull(FormValidator.validarDocumento("1004521890"))
        assertNull(FormValidator.validarDocumento("CC-998811"))
        assertNotNull(FormValidator.validarDocumento("123"))
        assertNotNull(FormValidator.validarDocumento("100 452"))
    }

    @Test
    fun `validarSesion verifica fin posterior a inicio y TTL entre 1 y 60 minutos`() {
        assertNull(FormValidator.validarSesion("Clase Kotlin Flows", 1000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("AB", 1000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("Clase valida", 5000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("Clase valida", 6000L, 5000L, 5))
        assertNotNull(FormValidator.validarSesion("Clase valida", 1000L, 5000L, 0))
        assertNotNull(FormValidator.validarSesion("Clase valida", 1000L, 5000L, 61))
        assertNotNull(FormValidator.validarRangoFechas(2000L, 1000L))
        assertNull(FormValidator.validarRangoFechas(1000L, 2000L))
    }

    @Test
    fun `SessionStateMachine impide reabrir sesiones cerradas o canceladas`() {
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.ACTIVA))
        assertTrue(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.CANCELADA))
        assertFalse(SessionStateMachine.puedeTransicionar(EstadoSesion.PROGRAMADA, EstadoSesion.CERRADA))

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

        val shortToken = QrPayloadParser.parse("""{"v":1,"sessionId":"s1","groupId":"g1","qrToken":"corto"}""")
        assertTrue(shortToken is DomainResult.Error)
    }
}
