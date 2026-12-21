package com.asistenciaqr.app.presentation.admin

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.asistenciaqr.app.domain.model.EstadoGrupo
import com.asistenciaqr.app.domain.model.EstadoInscripcion
import com.asistenciaqr.app.domain.model.EstadoSesion
import com.asistenciaqr.app.domain.model.Grupo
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

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    adminUser: Usuario,
    state: AdminUiState,
    onRefresh: () -> Unit,
    onOpenUsers: () -> Unit,
    onOpenGroups: () -> Unit,
    onOpenRecords: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit
) {
    val activeUsers = state.users.count { it.activo }
    val activeGroups = state.groups.count { it.estado == EstadoGrupo.ACTIVO }
    val activeSessions = state.sessions.count { it.estado == EstadoSesion.ACTIVA }
    val instructorsCount = state.users.count { it.rol == RolUsuario.INSTRUCTOR && it.activo }
    val learnersCount = state.users.count { it.rol == RolUsuario.APRENDIZ && it.activo }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-03 · Panel Administrador",
                subtitle = adminUser.nombreCompleto,
                rol = RolUsuario.ADMINISTRADOR,
                onProfileClick = onOpenProfile,
                onSignOutClick = onSignOut
            )
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingStateView("Cargando indicadores institucionales...")
            return@Scaffold
        }

        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.errorMessage != null) {
                ErrorRetryCard(message = state.errorMessage, onRetry = onRefresh)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Usuarios Activos",
                    value = "$activeUsers",
                    subtitle = "$instructorsCount Instr. · $learnersCount Apr.",
                    containerColor = BrandColors.AdminContainer,
                    accentColor = BrandColors.AdminPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Grupos / Sesiones",
                    value = "$activeGroups",
                    subtitle = "$activeSessions sesión(es) activa(s)",
                    containerColor = BrandColors.LearnerContainer,
                    accentColor = BrandColors.LearnerDarkText,
                    modifier = Modifier.weight(1f)
                )
            }

            if (activeSessions > 0) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BrandColors.WarningBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Supervisión: Hay $activeSessions sesión(es) activa(s) con QR habilitado en curso.",
                        color = BrandColors.WarningAmber,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Text(
                text = "Módulos de Administración",
                style = MaterialTheme.typography.titleMedium,
                color = BrandColors.TextPrimary
            )

            AdminNavCard(
                title = "P-04 · Usuarios, Instructores y Aprendices",
                subtitle = "Registrar cuentas, asignar roles y activar/desactivar perfiles",
                icon = Icons.Default.People,
                onClick = onOpenUsers
            )
            AdminNavCard(
                title = "P-05 · Grupos, Asignación e Inscripciones",
                subtitle = "Crear grupos, asignar instructores y matricular aprendices",
                icon = Icons.Default.Groups,
                onClick = onOpenGroups
            )
            AdminNavCard(
                title = "P-06 · Registros Generales, Reportes y Auditoría",
                subtitle = "Consulta global de sesiones, asistencias, CSV y audit_logs",
                icon = Icons.Default.Assessment,
                onClick = onOpenRecords
            )
        }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = accentColor, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = BrandColors.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
        }
    }
}

@Composable
private fun AdminNavCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = BrandColors.AdminPrimary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
            }
        }
    }
}

@Composable
fun AdminUsersScreen(
    adminUid: String,
    state: AdminUiState,
    onCreateUser: (String, String, String, String, RolUsuario, String?) -> Unit,
    onUpdateUser: (String, String, String, String, RolUsuario, String?, Boolean) -> Unit,
    onClearFeedback: () -> Unit,
    onBack: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<RolUsuario?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<Usuario?>(null) }

    val filtered = remember(state.users, search, selectedRoleFilter) {
        state.users.filter { u ->
            val matchRole = selectedRoleFilter == null || u.rol == selectedRoleFilter
            val q = search.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                u.nombreCompleto.lowercase().contains(q) ||
                u.documento.lowercase().contains(q) ||
                u.email.lowercase().contains(q)
            matchRole && matchQuery
        }
    }

    if (showCreateDialog) {
        UserFormDialog(
            initialUser = null,
            isSelf = false,
            isSubmitting = state.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSaveNew = { nombre, email, doc, pass, rol, esp ->
                onCreateUser(nombre, email, doc, pass, rol, esp)
                showCreateDialog = false
            },
            onSaveEdit = { _, _, _, _, _ -> }
        )
    }

    editingUser?.let { target ->
        UserFormDialog(
            initialUser = target,
            isSelf = target.uid == adminUid,
            isSubmitting = state.isSubmitting,
            onDismiss = { editingUser = null },
            onSaveNew = { _, _, _, _, _, _ -> },
            onSaveEdit = { nombre, doc, rol, esp, activo ->
                onUpdateUser(adminUid, target.uid, nombre, doc, rol, esp, activo)
                editingUser = null
            }
        )
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-04 · Usuarios y Roles",
                subtitle = "${filtered.size} registro(s)",
                rol = RolUsuario.ADMINISTRADOR,
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onClearFeedback(); showCreateDialog = true },
                containerColor = BrandColors.AdminPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo usuario")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (state.errorMessage != null) ErrorRetryCard(message = state.errorMessage)
            if (state.actionSuccess != null) {
                Card(colors = CardDefaults.cardColors(containerColor = BrandColors.SuccessBg), modifier = Modifier.fillMaxWidth()) {
                    Text(state.actionSuccess, color = BrandColors.LearnerDarkText, modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Buscar por nombre, documento o correo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedRoleFilter == null,
                    onClick = { selectedRoleFilter = null },
                    label = { Text("Todos") }
                )
                FilterChip(
                    selected = selectedRoleFilter == RolUsuario.INSTRUCTOR,
                    onClick = { selectedRoleFilter = RolUsuario.INSTRUCTOR },
                    label = { Text("Instructores") }
                )
                FilterChip(
                    selected = selectedRoleFilter == RolUsuario.APRENDIZ,
                    onClick = { selectedRoleFilter = RolUsuario.APRENDIZ },
                    label = { Text("Aprendices") }
                )
            }
            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "Sin usuarios coincidentes",
                    subtitle = "Ajusta los filtros o registra un nuevo usuario."
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.uid }) { user ->
                        Card(
                            onClick = { onClearFeedback(); editingUser = user },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(user.nombreCompleto, style = MaterialTheme.typography.titleMedium)
                                    StatusBadge(
                                        label = if (user.activo) user.rol.name else "INACTIVO",
                                        backgroundColor = if (user.activo) BrandColors.AdminContainer else BrandColors.ErrorBg,
                                        textColor = if (user.activo) BrandColors.AdminPrimary else BrandColors.ErrorRed
                                    )
                                }
                                Text("Doc: ${user.documento} · ${user.email}", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                                if (!user.especialidad.isNullOrBlank()) {
                                    Text("Especialidad: ${user.especialidad}", style = MaterialTheme.typography.labelSmall, color = BrandColors.InstructorPrimary)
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
private fun UserFormDialog(
    initialUser: Usuario?,
    isSelf: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSaveNew: (String, String, String, String, RolUsuario, String?) -> Unit,
    onSaveEdit: (String, String, RolUsuario, String?, Boolean) -> Unit
) {
    var nombre by remember { mutableStateOf(initialUser?.nombreCompleto ?: "") }
    var email by remember { mutableStateOf(initialUser?.email ?: "") }
    var documento by remember { mutableStateOf(initialUser?.documento ?: "") }
    var password by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(initialUser?.rol ?: RolUsuario.APRENDIZ) }
    var especialidad by remember { mutableStateOf(initialUser?.especialidad ?: "") }
    var activo by remember { mutableStateOf(initialUser?.activo ?: true) }
    var nombreErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var docErr by remember { mutableStateOf<String?>(null) }
    var passErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialUser == null) "Nuevo Usuario" else "Editar Usuario") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; nombreErr = null },
                    label = { Text("Nombre completo *") },
                    isError = nombreErr != null,
                    supportingText = nombreErr?.let { msg -> { Text(msg) } }
                )
                if (initialUser == null) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; emailErr = null },
                        label = { Text("Correo electrónico *") },
                        isError = emailErr != null,
                        supportingText = emailErr?.let { msg -> { Text(msg) } }
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; passErr = null },
                        label = { Text("Contraseña temporal (>=6) *") },
                        isError = passErr != null,
                        supportingText = passErr?.let { msg -> { Text(msg) } }
                    )
                }
                OutlinedTextField(
                    value = documento,
                    onValueChange = { documento = it; docErr = null },
                    label = { Text("Documento *") },
                    isError = docErr != null,
                    supportingText = docErr?.let { msg -> { Text(msg) } }
                )

                Text("Rol:", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    RolUsuario.entries.forEach { option ->
                        FilterChip(
                            selected = rol == option,
                            enabled = !isSelf || option == RolUsuario.ADMINISTRADOR,
                            onClick = { rol = option },
                            label = { Text(option.name.take(5)) }
                        )
                    }
                }
                if (rol == RolUsuario.INSTRUCTOR) {
                    OutlinedTextField(value = especialidad, onValueChange = { especialidad = it }, label = { Text("Especialidad") })
                }
                if (initialUser != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Cuenta activa")
                        Switch(checked = activo, enabled = !isSelf, onCheckedChange = { activo = it })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    val v = com.asistenciaqr.app.domain.validator.FormValidator
                    nombreErr = v.validarNombre(nombre)
                    docErr = v.validarDocumento(documento)
                    if (initialUser == null) {
                        emailErr = v.validarEmail(email)
                        passErr = v.validarPassword(password)
                        if (nombreErr == null && emailErr == null && docErr == null && passErr == null) {
                            onSaveNew(nombre, email, documento, password, rol, especialidad.ifBlank { null })
                        }
                    } else if (nombreErr == null && docErr == null) {
                        onSaveEdit(nombre, documento, rol, especialidad.ifBlank { null }, activo)
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
fun AdminGroupsScreen(
    state: AdminUiState,
    onCreateGroup: (String, String, String, List<String>) -> Unit,
    onUpdateGroup: (String, String, String, String, EstadoGrupo, List<String>) -> Unit,
    onObserveEnrollments: (String) -> Unit,
    onToggleEnrollment: (String, String, EstadoInscripcion) -> Unit,
    onBack: () -> Unit
) {
    var showCreateGroup by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<Grupo?>(null) }
    var managingLearnersGroup by remember { mutableStateOf<Grupo?>(null) }

    val instructors = remember(state.users) { state.users.filter { it.rol == RolUsuario.INSTRUCTOR && it.activo } }
    val learners = remember(state.users) { state.users.filter { it.rol == RolUsuario.APRENDIZ && it.activo } }

    if (showCreateGroup || editingGroup != null) {
        GroupFormDialog(
            initialGroup = editingGroup,
            instructors = instructors,
            onDismiss = { showCreateGroup = false; editingGroup = null },
            onSave = { codigo, nombre, desc, estado, instIds ->
                val target = editingGroup
                if (target == null) {
                    onCreateGroup(codigo, nombre, desc, instIds)
                } else {
                    onUpdateGroup(target.groupId, codigo, nombre, desc, estado, instIds)
                }
                showCreateGroup = false
                editingGroup = null
            }
        )
    }

    managingLearnersGroup?.let { group ->
        LaunchedEffect(group.groupId) { onObserveEnrollments(group.groupId) }
        val currentEnrollments = state.enrollmentsByGroup[group.groupId].orEmpty()
        val activeSet = currentEnrollments.filter { it.estado == EstadoInscripcion.ACTIVA }.map { it.aprendizUid }.toSet()

        AlertDialog(
            onDismissRequest = { managingLearnersGroup = null },
            title = { Text("Aprendices · ${group.codigoFicha}") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(learners, key = { it.uid }) { learner ->
                        val isEnrolled = learner.uid in activeSet
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isEnrolled,
                                onCheckedChange = { checked ->
                                    onToggleEnrollment(
                                        group.groupId,
                                        learner.uid,
                                        if (checked) EstadoInscripcion.ACTIVA else EstadoInscripcion.INACTIVA
                                    )
                                }
                            )
                            Column {
                                Text(learner.nombreCompleto, style = MaterialTheme.typography.bodyMedium)
                                Text("Doc: ${learner.documento}", style = MaterialTheme.typography.labelSmall, color = BrandColors.TextSecondary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { managingLearnersGroup = null }) { Text("Listo") }
            }
        )
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-05 · Grupos e Integrantes",
                subtitle = "${state.groups.size} grupo(s)",
                rol = RolUsuario.ADMINISTRADOR,
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateGroup = true },
                containerColor = BrandColors.AdminPrimary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Crear grupo")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (state.errorMessage != null) ErrorRetryCard(message = state.errorMessage)
            if (state.groups.isEmpty()) {
                EmptyStateView(
                    title = "No hay grupos creados",
                    subtitle = "Crea un grupo de formación y asigna sus instructores y aprendices.",
                    actionLabel = "Crear Grupo",
                    onAction = { showCreateGroup = true }
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(state.groups, key = { it.groupId }) { group ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${group.codigoFicha} · ${group.nombre}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusBadge(
                                        label = group.estado.name,
                                        backgroundColor = if (group.estado == EstadoGrupo.ACTIVO) BrandColors.SuccessBg else BrandColors.ErrorBg,
                                        textColor = if (group.estado == EstadoGrupo.ACTIVO) BrandColors.LearnerDarkText else BrandColors.ErrorRed
                                    )
                                }
                                Text("${group.instructorUids.size} instructor(es) asignado(s)", style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { editingGroup = group }, modifier = Modifier.heightIn(min = 48.dp)) {
                                        Text("Editar / Instructores")
                                    }
                                    Button(
                                        onClick = { managingLearnersGroup = group },
                                        colors = ButtonDefaults.buttonColors(containerColor = BrandColors.LearnerPrimary),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text("Aprendices")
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
private fun GroupFormDialog(
    initialGroup: Grupo?,
    instructors: List<Usuario>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, EstadoGrupo, List<String>) -> Unit
) {
    var codigo by remember { mutableStateOf(initialGroup?.codigoFicha ?: "") }
    var nombre by remember { mutableStateOf(initialGroup?.nombre ?: "") }
    var desc by remember { mutableStateOf(initialGroup?.descripcion ?: "") }
    var estado by remember { mutableStateOf(initialGroup?.estado ?: EstadoGrupo.ACTIVO) }
    var selectedInstructors by remember { mutableStateOf(initialGroup?.instructorUids?.toSet() ?: emptySet()) }
    var codigoErr by remember { mutableStateOf<String?>(null) }
    var nombreErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initialGroup == null) "Nuevo Grupo" else "Editar Grupo") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = codigo,
                    onValueChange = { codigo = it; codigoErr = null },
                    label = { Text("Código / Ficha *") },
                    isError = codigoErr != null,
                    supportingText = codigoErr?.let { msg -> { Text(msg) } }
                )
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it; nombreErr = null },
                    label = { Text("Nombre del programa *") },
                    isError = nombreErr != null,
                    supportingText = nombreErr?.let { msg -> { Text(msg) } }
                )
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Descripción / Jornada") })
                if (initialGroup != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Grupo ACTIVO")
                        Switch(checked = estado == EstadoGrupo.ACTIVO, onCheckedChange = {
                            estado = if (it) EstadoGrupo.ACTIVO else EstadoGrupo.INACTIVO
                        })
                    }
                }
                Text("Instructores responsables:", style = MaterialTheme.typography.labelSmall)
                instructors.forEach { inst ->
                    val checked = inst.uid in selectedInstructors
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { c ->
                                selectedInstructors = if (c) selectedInstructors + inst.uid else selectedInstructors - inst.uid
                            }
                        )
                        Text(inst.nombreCompleto, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val v = com.asistenciaqr.app.domain.validator.FormValidator
                codigoErr = v.validarCodigoGrupo(codigo)
                nombreErr = v.validarNombre(nombre)
                if (codigoErr == null && nombreErr == null) {
                    onSave(codigo, nombre, desc, estado, selectedInstructors.toList())
                }
            }) {
                Text("Guardar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

@Composable
fun AdminRecordsAndAuditScreen(
    state: AdminUiState,
    onLoadGroupAttendances: (String) -> Unit,
    onBack: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val context = LocalContext.current
    val sdf = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-06 · Registros y Auditoría",
                subtitle = "Supervisión global",
                rol = RolUsuario.ADMINISTRADOR,
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Sesiones (${state.sessions.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Auditoría (${state.auditLogs.size})") })
            }

            if (tab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedButton(
                            onClick = {
                                val csv = buildString {
                                    appendLine("sessionId,groupId,titulo,estado,inicio")
                                    state.sessions.forEach { s ->
                                        appendLine("${s.sessionId},${s.groupId},\"${s.titulo}\",${s.estado},${sdf.format(Date(s.inicioProgramadoMs))}")
                                    }
                                }
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_SUBJECT, "Reporte Sesiones AsistenciaQR")
                                    putExtra(Intent.EXTRA_TEXT, csv)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Exportar reporte CSV"))
                            },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(Modifier.padding(4.dp))
                            Text("Exportar Sesiones CSV (DP-04)")
                        }
                    }
                    items(state.sessions, key = { it.sessionId }) { session ->
                        Card(
                            onClick = { onLoadGroupAttendances(session.groupId) },
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(session.titulo, style = MaterialTheme.typography.titleMedium)
                                    StatusBadge(
                                        label = session.estado.name,
                                        backgroundColor = BrandColors.AdminContainer,
                                        textColor = BrandColors.AdminPrimary
                                    )
                                }
                                Text(
                                    "${sdf.format(Date(session.inicioProgramadoMs))} · Grupo: ${session.groupId}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BrandColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            } else {
                if (state.auditLogs.isEmpty()) {
                    EmptyStateView("Sin eventos en auditoría", "Los cambios críticos aparecerán aquí automáticamente.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.auditLogs, key = { it.logId }) { log ->
                            Card(colors = CardDefaults.cardColors(containerColor = Color.White), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${log.accion} · ${log.entidadTipo}", style = MaterialTheme.typography.titleMedium)
                                    Text(log.detalle, style = MaterialTheme.typography.bodyMedium, color = BrandColors.TextSecondary)
                                    Text(
                                        "${sdf.format(Date(log.creadoEnMs))} · Actor: ${log.actorUid}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = BrandColors.AdminPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
