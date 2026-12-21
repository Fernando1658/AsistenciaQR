package com.asistenciaqr.app.presentation.instructor

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.asistenciaqr.app.data.qr.QrGenerator
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
import com.asistenciaqr.app.domain.model.QrPayload
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.SesionFormacion
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.presentation.components.ConfirmActionDialog
import com.asistenciaqr.app.presentation.components.EmptyStateView
import com.asistenciaqr.app.presentation.components.ErrorRetryCard
import com.asistenciaqr.app.presentation.components.LoadingStateView
import com.asistenciaqr.app.presentation.components.RoleTopAppBar
import com.asistenciaqr.app.presentation.components.StatusBadge
import com.asistenciaqr.app.presentation.theme.BrandColors
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InstructorHomeScreen(
    instructor: Usuario,
    state: InstructorUiState,
    onOpenSessions: (String?) -> Unit,
    onOpenQr: (String, String) -> Unit,
    onOpenReports: (String?) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    val activeSessions = state.sessions.filter { it.estado == EstadoSesion.ACTIVA }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-07 · Panel Instructor",
                subtitle = instructor.nombreCompleto,
                rol = RolUsuario.INSTRUCTOR,
                onProfileClick = onOpenProfile,
                onSignOutClick = onSignOut
            )
        },
        floatingActionButton = {
            if (state.groups.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { onOpenSessions(state.groups.first().groupId) },
                    containerColor = BrandColors.InstructorPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva sesión")
                }
            }
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingStateView("Cargando tus grupos y sesiones...")
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.errorMessage != null) ErrorRetryCard(message = state.errorMessage)

            if (activeSessions.isNotEmpty()) {
                activeSessions.forEach { ses ->
                    Card(
                        onClick = { onOpenQr(ses.sessionId, ses.groupId) },
                        colors = CardDefaults.cardColors(containerColor = BrandColors.SuccessBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, tint = BrandColors.LearnerDarkText)
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Sesión ACTIVA: ${ses.titulo}", style = MaterialTheme.typography.titleMedium, color = BrandColors.LearnerDarkText)
                                Text("Tocar para proyectar QR en vivo →", style = MaterialTheme.typography.bodyMedium, color = BrandColors.LearnerPrimary)
                            }
                        }
                    }
                }
            }

            Text("Mis Grupos Asignados (${state.groups.size})", style = MaterialTheme.typography.titleMedium)

            if (state.groups.isEmpty()) {
                EmptyStateView(
                    title = "Sin grupos asignados",
                    subtitle = "Un Administrador debe asignarte como instructor responsable de un grupo."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.groups, key = { it.groupId }) { grupo ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${grupo.codigoFicha} · ${grupo.nombre}", style = MaterialTheme.typography.titleMedium)
                                if (grupo.descripcion.isNotBlank()) {
                                    Text(grupo.descripcion, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onOpenSessions(grupo.groupId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.InstructorPrimary),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Sesiones")
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenReports(grupo.groupId) },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Default.Assessment, contentDescription = null)
                                        Spacer(Modifier.padding(3.dp))
                                        Text("Reportes")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InstructorSessionsScreen(
    instructorUid: String,
    initialGroupId: String?,
    state: InstructorUiState,
    onCreateSession: (Grupo, String, String, String, Long, Long, Int, Boolean, (String, String) -> Unit) -> Unit,
    onTransitionSession: (SesionFormacion, EstadoSesion, ((String, String) -> Unit)?) -> Unit,
    onOpenQr: (String, String) -> Unit,
    onOpenReport: (String) -> Unit,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var confirmCancelSession by remember { mutableStateOf<SesionFormacion?>(null) }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val filtered = remember(state.sessions, initialGroupId, tab) {
        val byGroup = if (initialGroupId != null) state.sessions.filter { it.groupId == initialGroupId } else state.sessions
        when (tab) {
            0 -> byGroup.filter { it.estado == EstadoSesion.ACTIVA }
            1 -> byGroup.filter { it.estado == EstadoSesion.PROGRAMADA }
            else -> byGroup.filter { it.estado == EstadoSesion.CERRADA || it.estado == EstadoSesion.CANCELADA }
        }
    }

    if (showCreateDialog && state.groups.isNotEmpty()) {
        CreateSessionDialog(
            groups = state.groups,
            defaultGroupId = initialGroupId,
            isSubmitting = state.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { grupo, titulo, desc, ini, fin, dur, iniciarAhora ->
                onCreateSession(grupo, instructorUid, titulo, desc, ini, fin, dur, iniciarAhora) { sId, gId ->
                    onOpenQr(sId, gId)
                }
                showCreateDialog = false
            }
        )
    }

    confirmCancelSession?.let { target ->
        ConfirmActionDialog(
            title = "Cancelar sesión",
            message = "¿Confirmas cancelar '${target.titulo}'? Esta acción no se puede revertir.",
            confirmText = "Cancelar sesión",
            isDestructive = true,
            onConfirm = {
                onTransitionSession(target, EstadoSesion.CANCELADA, null)
                confirmCancelSession = null
            },
            onDismiss = { confirmCancelSession = null }
        )
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-08 · Sesiones de Clase",
                subtitle = "Activas · Próximas · Pasadas",
                rol = RolUsuario.INSTRUCTOR,
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            if (state.groups.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = BrandColors.InstructorPrimary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Crear sesión")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Activas") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Próximas") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Pasadas") })
            }

            if (state.errorMessage != null) ErrorRetryCard(message = state.errorMessage)

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "Sin sesiones en esta pestaña",
                    subtitle = "Crea una nueva sesión con el botón +.",
                    actionLabel = if (state.groups.isNotEmpty()) "Nueva Sesión" else null,
                    onAction = if (state.groups.isNotEmpty()) ({ showCreateDialog = true }) else null
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.sessionId }) { ses ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(ses.titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusBadge(
                                        label = ses.estado.name,
                                        backgroundColor = BrandColors.InstructorContainer,
                                        textColor = BrandColors.InstructorPrimary
                                    )
                                }
                                Text(
                                    "${sdf.format(Date(ses.inicioProgramadoMs))} · QR ${ses.duracionMinutos} min",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrandColors.TextSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    when (ses.estado) {
                                        EstadoSesion.PROGRAMADA -> {
                                            Button(
                                                onClick = {
                                                    onTransitionSession(ses, EstadoSesion.ACTIVA) { sId, gId ->
                                                        onOpenQr(sId, gId)
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.SuccessGreen),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Iniciar y QR") }
                                            OutlinedButton(
                                                onClick = { confirmCancelSession = ses },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Cancelar") }
                                        }
                                        EstadoSesion.ACTIVA -> {
                                            Button(
                                                onClick = { onOpenQr(ses.sessionId, ses.groupId) },
                                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.InstructorPrimary),
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Proyectar QR") }
                                        }
                                        EstadoSesion.CERRADA, EstadoSesion.CANCELADA -> {
                                            OutlinedButton(
                                                onClick = { onOpenReport(ses.groupId) },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) { Text("Ver Asistentes / Ausentes") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateSessionDialog(
    groups: List<Grupo>,
    defaultGroupId: String?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Grupo, String, String, Long, Long, Int, Boolean) -> Unit
) {
    var selectedGroup by remember {
        mutableStateOf(groups.firstOrNull { it.groupId == defaultGroupId } ?: groups.first())
    }
    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var duracionMin by remember { mutableIntStateOf(5) }
    var tituloErr by remember { mutableStateOf<String?>(null) }
    val now = remember { System.currentTimeMillis() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nueva Sesión de Formación") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Grupo:", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    groups.take(3).forEach { g ->
                        FilterChip(
                            selected = selectedGroup.groupId == g.groupId,
                            onClick = { selectedGroup = g },
                            label = { Text(g.codigoFicha) }
                        )
                    }
                }
                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it; tituloErr = null },
                    label = { Text("Tema / Título *") },
                    isError = tituloErr != null,
                    supportingText = tituloErr?.let { msg -> { Text(msg) } }
                )
                OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Observaciones") })
                Text("Vigencia del QR: $duracionMin min (1..60)", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(1, 2, 5, 10, 15, 30, 60).take(4).forEach { min ->
                        FilterChip(
                            selected = duracionMin == min,
                            onClick = { duracionMin = min },
                            label = { Text("$min min") }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 30, 60).forEach { min ->
                        FilterChip(
                            selected = duracionMin == min,
                            onClick = { duracionMin = min },
                            label = { Text("$min min") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    enabled = !isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.SuccessGreen),
                    onClick = {
                        val err = com.asistenciaqr.app.domain.validator.FormValidator.validarSesion(
                            titulo, now, now + 2 * 3600_000L, duracionMin
                        )
                        tituloErr = err
                        if (err == null) {
                            onSubmit(selectedGroup, titulo, descripcion, now, now + 2 * 3600_000L, duracionMin, true)
                        }
                    }
                ) { Text("Iniciar Ahora y Generar QR") }
                OutlinedButton(
                    enabled = !isSubmitting,
                    onClick = {
                        val err = com.asistenciaqr.app.domain.validator.FormValidator.validarSesion(
                            titulo, now + 3600_000L, now + 3 * 3600_000L, duracionMin
                        )
                        tituloErr = err
                        if (err == null) {
                            onSubmit(selectedGroup, titulo, descripcion, now + 3600_000L, now + 3 * 3600_000L, duracionMin, false)
                        }
                    }
                ) { Text("Guardar Programada") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun QrDisplayScreen(
    sessionId: String,
    groupId: String,
    state: InstructorUiState,
    onObserveSession: (String, String) -> Unit,
    onRegenerateQr: (SesionFormacion, Int) -> Unit,
    onCloseSession: (SesionFormacion) -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(sessionId) {
        onObserveSession(sessionId, groupId)
    }

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1000L)
        }
    }

    var showCloseDialog by remember { mutableStateOf(false) }
    val sesion = state.activeSession
    val stats = remember(state.enrollmentsByGroup, state.activeSessionAttendances, groupId) {
        val enrollments = state.enrollmentsByGroup[groupId].orEmpty()
        val presentUids = state.activeSessionAttendances.map { it.aprendizUid }.toSet()
        val activeTotal = enrollments.count { it.estado == com.asistenciaqr.app.domain.model.EstadoInscripcion.ACTIVA }
        presentUids.size to activeTotal
    }

    if (showCloseDialog && sesion != null) {
        ConfirmActionDialog(
            title = "Cerrar sesión de formación",
            message = "Al cerrar '${sesion.titulo}', ningún aprendiz podrá registrar asistencia posterior. ¿Deseas continuar?",
            confirmText = "Cerrar Sesión",
            isDestructive = true,
            onConfirm = {
                onCloseSession(sesion)
                showCloseDialog = false
            },
            onDismiss = { showCloseDialog = false }
        )
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-09 · QR Activo de Sesión",
                subtitle = sesion?.titulo ?: "Cargando...",
                rol = RolUsuario.INSTRUCTOR,
                onBackClick = onBack
            )
        }
    ) { padding ->
        if (sesion == null) {
            LoadingStateView("Cargando sesión y código QR...")
            return@Scaffold
        }

        val remainingMs = ((sesion.qrExpiresAtEpochMs ?: 0L) - nowMs).coerceAtLeast(0L)
        val isExpired = sesion.estado == EstadoSesion.ACTIVA && remainingMs == 0L
        val mm = (remainingMs / 1000L) / 60L
        val ss = (remainingMs / 1000L) % 60L
        val countdownStr = String.format(Locale.getDefault(), "%02d:%02d", mm, ss)

        val qrBitmap = remember(sesion.sessionId, sesion.groupId, sesion.qrToken) {
            val token = sesion.qrToken ?: return@remember null
            val payloadJson = QrPayload(
                version = 1,
                sessionId = sesion.sessionId,
                groupId = sesion.groupId,
                qrToken = token
            ).toJson()
            QrGenerator.generateBitmap(payloadJson, 640)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusBadge(
                label = when {
                    sesion.estado != EstadoSesion.ACTIVA -> sesion.estado.name
                    isExpired -> "CÓDIGO QR EXPIRADO"
                    else -> "● SESIÓN ACTIVA"
                },
                backgroundColor = if (sesion.estado == EstadoSesion.ACTIVA && !isExpired) BrandColors.SuccessBg else BrandColors.WarningBg,
                textColor = if (sesion.estado == EstadoSesion.ACTIVA && !isExpired) BrandColors.LearnerDarkText else BrandColors.WarningAmber
            )

            // Contenedor blanco invariable con quiet zone >= 16dp (RNF-16)
            if (qrBitmap != null && sesion.estado == EstadoSesion.ACTIVA) {
                Box(
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "Código QR temporal de asistencia",
                        modifier = Modifier.size(240.dp)
                    )
                }
            }

            Text(
                text = if (isExpired) "Código QR expirado (00:00)" else "Expira en: $countdownStr",
                style = MaterialTheme.typography.titleLarge,
                color = if (isExpired) BrandColors.ErrorRed else BrandColors.WarningAmber,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Presentes en vivo: ${stats.first} / ${stats.second}",
                style = MaterialTheme.typography.titleMedium,
                color = BrandColors.TextPrimary
            )

            if (sesion.estado == EstadoSesion.ACTIVA) {
                OutlinedButton(
                    onClick = { onRegenerateQr(sesion, sesion.duracionMinutos) },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.padding(4.dp))
                    Text("Regenerar Código QR", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { showCloseDialog = true },
                    enabled = !state.isSubmitting,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.ErrorRed),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
                }
            }

            if (state.activeSessionAttendances.isNotEmpty()) {
                Text("Asistentes registrados:", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
                state.activeSessionAttendances.forEach { att ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(att.aprendizNombre, fontWeight = FontWeight.Bold)
                                Text("Doc: ${att.aprendizDocumento}", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextSecondary)
                            }
                            StatusBadge("PRESENTE", BrandColors.SuccessBg, BrandColors.LearnerDarkText)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InstructorReportsScreen(
    initialGroupId: String?,
    state: InstructorUiState,
    onLoadGroupContext: (String) -> Unit,
    onCalculateGroupReport: (String, Long?, Long?) -> com.asistenciaqr.app.domain.model.ReporteGrupoResumen?,
    onBack: () -> Unit
) {
    val selectedGroupId = initialGroupId ?: state.groups.firstOrNull()?.groupId
    LaunchedEffect(selectedGroupId) {
        if (selectedGroupId != null) onLoadGroupContext(selectedGroupId)
    }

    val context = LocalContext.current
    val groupSessions = remember(state.sessions, selectedGroupId) {
        state.sessions.filter { it.groupId == selectedGroupId }
    }
    val report = remember(selectedGroupId, state.sessions, state.groupAttendances, state.enrollmentsByGroup) {
        if (selectedGroupId != null) onCalculateGroupReport(selectedGroupId, null, null) else null
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-10 · Asistentes y Ausencias",
                subtitle = "Reportes y porcentajes",
                rol = RolUsuario.INSTRUCTOR,
                onBackClick = onBack
            )
        }
    ) { padding ->
        if (selectedGroupId == null) {
            EmptyStateView("Sin grupo seleccionado", "Selecciona un grupo desde el panel principal.")
            return@Scaffold
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            report?.let { rep ->
                val pctStr = rep.porcentajeGlobal?.let { String.format(Locale.getDefault(), "%.1f%%", it) } ?: "N/A"
                Card(colors = CardDefaults.cardColors(containerColor = BrandColors.InstructorContainer), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Sesiones cerradas evaluadas: ${rep.sesionesEvaluadas}", style = MaterialTheme.typography.titleMedium)
                        Text("Presentes: ${rep.totalPresentes} | Ausentes: ${rep.totalAusentes}", style = MaterialTheme.typography.bodyMedium)
                        Text("Asistencia global del grupo: $pctStr", style = MaterialTheme.typography.titleMedium, color = BrandColors.InstructorPrimary)
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    val csv = buildString {
                        appendLine("sessionId,aprendizNombre,aprendizDocumento,estado")
                        state.groupAttendances.forEach { a ->
                            appendLine("${a.sessionId},\"${a.aprendizNombre}\",${a.aprendizDocumento},${a.estado}")
                        }
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "Reporte Grupo $selectedGroupId")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Compartir reporte CSV"))
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Icon(Icons.Default.Share, contentDescription = null)
                Spacer(Modifier.padding(4.dp))
                Text("Exportar Asistencia CSV (DP-04)")
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(groupSessions, key = { it.sessionId }) { ses ->
                    val sesAtt = state.groupAttendances.filter { it.sessionId == ses.sessionId }
                    val stats = remember(sesAtt, state.enrollmentsByGroup) {
                        val enrolls = state.enrollmentsByGroup[selectedGroupId].orEmpty()
                        val activeUids = enrolls.filter { it.estado == com.asistenciaqr.app.domain.model.EstadoInscripcion.ACTIVA }
                            .map { it.aprendizUid }.distinct()
                        val presentSet = sesAtt.map { it.aprendizUid }.toSet()
                        val absentNames = activeUids.filterNot { it in presentSet }.map { uid ->
                            state.usersById[uid]?.nombreCompleto ?: uid
                        }
                        val pct = if (activeUids.isNotEmpty()) (presentSet.size * 100.0) / activeUids.size else null
                        Triple(presentSet.size, absentNames, pct)
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(ses.titulo, style = MaterialTheme.typography.titleMedium)
                                StatusBadge(ses.estado.name, BrandColors.InstructorContainer, BrandColors.InstructorPrimary)
                            }
                            val pctText = stats.third?.let { String.format(Locale.getDefault(), "%.1f%%", it) } ?: "N/A"
                            Text("Presentes: ${stats.first} · Ausentes: ${stats.second.size} · $pctText")
                            if (stats.second.isNotEmpty() && ses.estado == EstadoSesion.CERRADA) {
                                Text(
                                    "Ausentes: ${stats.second.joinToString(", ")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrandColors.ErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
