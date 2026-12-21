package com.asistenciaqr.app.domain.usecase

import com.asistenciaqr.app.domain.model.Asistencia
import com.asistenciaqr.app.domain.model.EstadisticasAprendiz
import com.asistenciaqr.app.domain.model.EstadisticasAsistencia
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Inscripcion
import com.asistenciaqr.app.domain.model.ReporteGrupoResumen
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.repository.AttendanceRepository
import com.asistenciaqr.app.domain.result.DomainResult
import com.asistenciaqr.app.domain.validator.QrPayloadParser

class RegisterAttendanceUseCase(private val attendanceRepository: AttendanceRepository) {
    suspend operator fun invoke(rawQrContent: String): DomainResult<Asistencia> {
        val parsed = QrPayloadParser.parse(rawQrContent)
        return when (parsed) {
            is DomainResult.Error -> parsed
            is DomainResult.Success -> attendanceRepository.registerAttendance(parsed.data)
        }
    }
}

class CalculateAttendanceStatsUseCase {
    /**
     * Calcula presentes, ausentes nominales y porcentaje para una sesion evaluada (RN-11).
     */
    fun calculateForSession(
        inscripciones: List<Inscripcion>,
        asistencias: List<Asistencia>
    ): EstadisticasAsistencia {
        val activosUids = inscripciones
            .filter { it.estado == EstadoInscripcion.ACTIVA }
            .map { it.aprendizUid }
            .distinct()
        val presentesSet = asistencias.map { it.aprendizUid }.toSet()
        val presentesValidos = activosUids.count { it in presentesSet }
        val ausentesUids = activosUids.filterNot { it in presentesSet }
        val total = activosUids.size
        val porcentaje = if (total > 0) (presentesValidos * 100.0) / total else null
        return EstadisticasAsistencia(
            totalEsperado = total,
            totalPresentes = presentesValidos,
            totalAusentes = ausentesUids.size,
            porcentaje = porcentaje,
            idsAusentes = ausentesUids
        )
    }

    /**
     * Calcula el resumen consolidado de un grupo sobre sesiones cerradas en un rango opcional.
     */
    fun calculateForGroup(
        groupId: String,
        inscripciones: List<Inscripcion>,
        sesiones: List<SesionFormacion>,
        asistencias: List<Asistencia>,
        desdeMs: Long? = null,
        hastaMs: Long? = null
    ): ReporteGrupoResumen {
        val activosUids = inscripciones
            .filter { it.estado == EstadoInscripcion.ACTIVA }
            .map { it.aprendizUid }
            .toSet()

        val sesionesEvaluadas = sesiones.filter { s ->
            s.groupId == groupId &&
                s.estado == EstadoSesion.CERRADA &&
                (desdeMs == null || s.inicioProgramadoMs >= desdeMs) &&
                (hastaMs == null || s.inicioProgramadoMs <= hastaMs)
        }

        val sessionIds = sesionesEvaluadas.map { it.sessionId }.toSet()
        val presentes = asistencias.count { it.sessionId in sessionIds && it.aprendizUid in activosUids }
        val esperado = sesionesEvaluadas.size * activosUids.size
        val ausentes = (esperado - presentes).coerceAtLeast(0)
        val porcentaje = if (esperado > 0) (presentes * 100.0) / esperado else null

        return ReporteGrupoResumen(
            groupId = groupId,
            sesionesEvaluadas = sesionesEvaluadas.size,
            totalRegistrosEsperados = esperado,
            totalPresentes = presentes,
            totalAusentes = ausentes,
            porcentajeGlobal = porcentaje
        )
    }

    /**
     * Calcula el resumen personal de asistencia y ausencias para un aprendiz (RF-22, RF-24, P-11/P-13).
     */
    fun calculateForLearner(
        aprendizUid: String,
        sesionesCerradas: List<SesionFormacion>,
        asistenciasPropias: List<Asistencia>,
        groupFilterId: String? = null
    ): EstadisticasAprendiz {
        val ownAttendances = asistenciasPropias.filter {
            it.aprendizUid == aprendizUid && (groupFilterId == null || it.groupId == groupFilterId)
        }
        val attendedSessionIds = ownAttendances.map { it.sessionId }.toSet()
        val evaluatedClosed = sesionesCerradas.filter {
            it.estado == EstadoSesion.CERRADA && (groupFilterId == null || it.groupId == groupFilterId)
        }
        val totalClosed = evaluatedClosed.size
        val attendedCount = ownAttendances.size
        val missedCount = evaluatedClosed.count { it.sessionId !in attendedSessionIds }
        val denominator = evaluatedClosed.map { it.sessionId }.toSet().union(attendedSessionIds).size
        val pct = if (denominator > 0) (attendedCount * 100.0) / denominator else null
        return EstadisticasAprendiz(
            totalSesionesCerradas = totalClosed,
            totalAsistidas = attendedCount,
            totalAusencias = missedCount,
            porcentajePersonal = pct
        )
    }
}
