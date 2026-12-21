package com.asistenciaqr.app.presentation.learner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.asistenciaqr.app.data.qr.QrCodeAnalyzer
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.presentation.components.EmptyStateView
import com.asistenciaqr.app.presentation.components.ErrorRetryCard
import com.asistenciaqr.app.presentation.components.LoadingStateView
import com.asistenciaqr.app.presentation.components.RoleTopAppBar
import com.asistenciaqr.app.presentation.components.StatusBadge
import com.asistenciaqr.app.presentation.theme.BrandColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

@Composable
fun LearnerHomeScreen(
    aprendiz: Usuario,
    state: LearnerUiState,
    stats: com.asistenciaqr.app.domain.model.EstadisticasAprendiz,
    onOpenScanner: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOutClick: () -> Unit
) {
    val activeSessions = state.sessions.filter { it.estado == EstadoSesion.ACTIVA }
    val upcomingSessions = state.sessions.filter { it.estado == EstadoSesion.PROGRAMADA }
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-11 · Panel Aprendiz",
                subtitle = aprendiz.nombreCompleto,
                rol = RolUsuario.APRENDIZ,
                onProfileClick = onOpenProfile,
                onSignOutClick = onSignOutClick
            )
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingStateView("Cargando tus grupos y sesiones...")
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.errorMessage != null) {
                item { ErrorRetryCard(message = state.errorMessage) }
            }

            // Acceso principal de 1 toque hacia el escáner QR (RNF-07, CP-UI-02)
            item {
                Button(
                    onClick = onOpenScanner,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.LearnerPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Escanear código QR",
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        text = "Escanear Código QR",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Tarjeta resumen de porcentaje personal (RF-24, RNF-15 contraste #1B6912 sobre #EEF8EC)
            item {
                val pctStr = stats.porcentajePersonal?.let {
                    String.format(Locale.getDefault(), "%.1f%%", it)
                } ?: "N/A"
                Card(
                    onClick = onOpenHistory,
                    colors = CardDefaults.cardColors(containerColor = BrandColors.LearnerContainer),
                    border = BorderStroke(1.dp, BrandColors.LearnerPrimary.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Asistencia Personal: $pctStr",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandColors.LearnerDarkText
                            )
                            Text(
                                text = "${stats.totalAsistidas} presente(s) · ${stats.totalAusencias} ausencia(s)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.TextSecondary
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = "Ver historial",
                            tint = BrandColors.LearnerDarkText
                        )
                    }
                }
            }

            if (activeSessions.isNotEmpty()) {
                item {
                    Text(
                        text = "Sesiones Activas Ahora (${activeSessions.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandColors.LearnerDarkText
                    )
                }
                items(activeSessions, key = { it.sessionId }) { ses ->
                    Card(
                        onClick = onOpenScanner,
                        colors = CardDefaults.cardColors(containerColor = BrandColors.SuccessBg),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(ses.titulo, style = MaterialTheme.typography.titleMedium, color = BrandColors.LearnerDarkText)
                                StatusBadge("ACTIVA", Color.White, BrandColors.LearnerDarkText)
                            }
                            Text(
                                text = "Toca para abrir la cámara y registrar tu asistencia",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.LearnerDarkText
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mis Grupos Inscritos (${state.groups.size})", style = MaterialTheme.typography.titleMedium)
                    OutlinedButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Mi Historial", color = BrandColors.LearnerDarkText, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            if (state.groups.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "Aún no tienes grupos activos",
                        subtitle = "Un Administrador debe matricularte en tu grupo de formación."
                    )
                }
            } else {
                items(state.groups, key = { it.groupId }) { grp ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${grp.codigoFicha} · ${grp.nombre}", style = MaterialTheme.typography.titleMedium)
                            if (grp.descripcion.isNotBlank()) {
                                Text(grp.descripcion, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                            }
                        }
                    }
                }
            }

            if (upcomingSessions.isNotEmpty()) {
                item {
                    Text("Próximas Sesiones (${upcomingSessions.size})", style = MaterialTheme.typography.titleMedium)
                }
                items(upcomingSessions.take(5), key = { it.sessionId }) { ses ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(ses.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Inicio: ${sdf.format(Date(ses.inicioProgramadoMs))}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QrScannerScreen(
    state: LearnerUiState,
    onQrScanned: (String) -> Unit,
    onRetryScan: () -> Unit,
    onOpenHistory: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    // Solicitud just-in-time al ingresar al escáner (RNF-17, CP-SCAN-01)
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val analyzer = remember {
        QrCodeAnalyzer { rawValue ->
            onQrScanned(rawValue)
        }
    }

    LaunchedEffect(state.isSubmittingQr, state.scanResult) {
        analyzer.setPaused(state.isSubmittingQr || state.scanResult != null)
    }

    DisposableEffect(Unit) {
        onDispose {
            analyzer.close()
        }
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-12 · Escáner QR",
                subtitle = "Registro de asistencia en vivo",
                rol = RolUsuario.APRENDIZ,
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when {
                !hasCameraPermission -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandColors.WarningBg),
                        border = BorderStroke(1.dp, BrandColors.WarningAmber),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Permiso de cámara requerido",
                                tint = BrandColors.WarningAmber,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "Permiso de cámara necesario",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandColors.TextPrimary
                            )
                            Text(
                                text = "AsistenciaQR usa la cámara únicamente para leer el código QR del instructor sin almacenar fotografías.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.TextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.LearnerPrimary),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Conceder Permiso", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                        data = Uri.fromParts("package", context.packageName, null)
                                    }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Abrir Ajustes del Sistema")
                            }
                        }
                    }
                }

                state.scanResult is ScanResultUi.Success -> {
                    val res = state.scanResult
                    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()) }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandColors.SuccessBg),
                        border = BorderStroke(2.dp, BrandColors.LearnerPrimary),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Asistencia confirmada",
                                tint = BrandColors.LearnerPrimary,
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "¡Asistencia Registrada!",
                                style = MaterialTheme.typography.titleLarge,
                                color = BrandColors.LearnerDarkText,
                                fontWeight = FontWeight.Bold
                            )
                            res.groupName?.let {
                                Text("Grupo: $it", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextPrimary)
                            }
                            res.sessionTitle?.let {
                                Text("Sesión: $it", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextPrimary)
                            }
                            Text(
                                text = "Hora servidor: ${sdf.format(Date(res.asistencia.registradoEnMs))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandColors.LearnerDarkText
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(
                                onClick = onOpenHistory,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.LearnerPrimary),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Ver Mi Historial", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Volver al Inicio", color = BrandColors.LearnerDarkText)
                            }
                        }
                    }
                }

                state.scanResult is ScanResultUi.Rejected -> {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandColors.ErrorBg),
                        border = BorderStroke(1.dp, BrandColors.ErrorRed),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Registro rechazado",
                                tint = BrandColors.ErrorRed,
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = "No se pudo registrar la asistencia",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandColors.ErrorRed,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = state.scanResult.reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrandColors.TextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onRetryScan,
                                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.LearnerPrimary),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Escanear Nuevamente", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text("Volver")
                            }
                        }
                    }
                }

                else -> {
                    Text(
                        text = "Apunta la cámara hacia el código QR proyectado por tu instructor.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
                        val previewView = remember {
                            PreviewView(context).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                        }

                        LaunchedEffect(lifecycleOwner) {
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val analysis = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also {
                                        it.setAnalyzer(cameraExecutor, analyzer)
                                    }
                                runCatching {
                                    cameraProvider.unbindAll()
                                    val camera = cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        CameraSelector.DEFAULT_BACK_CAMERA,
                                        preview,
                                        analysis
                                    )
                                    boundCamera = camera
                                    camera.cameraControl.enableTorch(torchEnabled)
                                }
                            }, ContextCompat.getMainExecutor(context))
                        }

                        LaunchedEffect(boundCamera, torchEnabled) {
                            boundCamera?.cameraControl?.enableTorch(torchEnabled)
                        }

                        DisposableEffect(Unit) {
                            onDispose { cameraExecutor.shutdown() }
                        }

                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier.fillMaxSize()
                        )

                        if (state.isSubmittingQr) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(color = Color.White)
                                    Text("Validando asistencia con servidor...", color = Color.White)
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                torchEnabled = !torchEnabled
                                boundCamera?.cameraControl?.enableTorch(torchEnabled)
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(
                                imageVector = if (torchEnabled) Icons.Default.FlashlightOff else Icons.Default.FlashlightOn,
                                contentDescription = if (torchEnabled) "Apagar linterna" else "Encender linterna"
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(if (torchEnabled) "Apagar Linterna" else "Linterna")
                        }

                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Cancelar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LearnerHistoryScreen(
    aprendizUid: String,
    state: LearnerUiState,
    onSelectGroupFilter: (String?) -> Unit,
    onBack: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val selectedGroupId = state.selectedGroupFilterId
    val groupsMap = remember(state.groups) { state.groups.associateBy { it.groupId } }
    val sessionsMap = remember(state.sessions) { state.sessions.associateBy { it.sessionId } }

    val stats = remember(state.sessions, state.attendances, selectedGroupId) {
        val closed = state.sessions.filter { it.estado == EstadoSesion.CERRADA }
        com.asistenciaqr.app.domain.usecase.CalculateAttendanceStatsUseCase().calculateForLearner(
            aprendizUid = aprendizUid,
            sesionesCerradas = closed,
            asistenciasPropias = state.attendances,
            groupFilterId = selectedGroupId
        )
    }

    val timelineItems = remember(state.attendances, state.sessions, selectedGroupId) {
        val attendedBySession = state.attendances
            .filter { selectedGroupId == null || it.groupId == selectedGroupId }
            .associateBy { it.sessionId }

        val entries = mutableListOf<Triple<String, String, Boolean>>()
        val attendedRows = state.attendances.filter { selectedGroupId == null || it.groupId == selectedGroupId }
            .map { att ->
                val sesTitle = sessionsMap[att.sessionId]?.titulo ?: "Sesión ${att.sessionId}"
                val grpName = groupsMap[att.groupId]?.codigoFicha ?: att.groupId
                Triple(sesTitle, "$grpName · ${sdf.format(Date(att.registradoEnMs))}", true)
            }
        entries += attendedRows

        val missedRows = state.sessions
            .filter {
                it.estado == EstadoSesion.CERRADA &&
                    (selectedGroupId == null || it.groupId == selectedGroupId) &&
                    it.sessionId !in attendedBySession
            }
            .map { ses ->
                val grpName = groupsMap[ses.groupId]?.codigoFicha ?: ses.groupId
                Triple(ses.titulo, "$grpName · ${sdf.format(Date(ses.inicioProgramadoMs))}", false)
            }
        entries += missedRows
        entries.toList()
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-13 · Mi Historial",
                subtitle = "Asistencias y ausencias",
                rol = RolUsuario.APRENDIZ,
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val pctStr = stats.porcentajePersonal?.let {
                String.format(Locale.getDefault(), "%.1f%%", it)
            } ?: "N/A"
            Card(
                colors = CardDefaults.cardColors(containerColor = BrandColors.LearnerContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Porcentaje de Asistencia: $pctStr",
                        style = MaterialTheme.typography.titleMedium,
                        color = BrandColors.LearnerDarkText
                    )
                    Text(
                        text = "Presentes: ${stats.totalAsistidas} · Ausencias en sesiones cerradas: ${stats.totalAusencias}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrandColors.TextSecondary
                    )
                }
            }

            if (state.groups.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedGroupId == null,
                            onClick = { onSelectGroupFilter(null) },
                            label = { Text("Todos") }
                        )
                    }
                    items(state.groups, key = { it.groupId }) { grp ->
                        FilterChip(
                            selected = selectedGroupId == grp.groupId,
                            onClick = { onSelectGroupFilter(grp.groupId) },
                            label = { Text(grp.codigoFicha) }
                        )
                    }
                }
            }

            if (timelineItems.isEmpty()) {
                EmptyStateView(
                    title = "Sin registros todavía",
                    subtitle = "Tus asistencias escaneadas y ausencias en sesiones cerradas aparecerán aquí."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(timelineItems) { (title, subtitle, present) ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(title, style = MaterialTheme.typography.titleMedium)
                                    Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                                }
                                StatusBadge(
                                    label = if (present) "PRESENTE" else "AUSENTE",
                                    backgroundColor = if (present) BrandColors.SuccessBg else BrandColors.ErrorBg,
                                    textColor = if (present) BrandColors.LearnerDarkText else BrandColors.ErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
