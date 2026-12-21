package com.asistenciaqr.app.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.domain.model.Usuario
import com.asistenciaqr.app.presentation.auth.AuthUiState
import com.asistenciaqr.app.presentation.components.ConfirmActionDialog
import com.asistenciaqr.app.presentation.components.ErrorRetryCard
import com.asistenciaqr.app.presentation.components.RoleTopAppBar
import com.asistenciaqr.app.presentation.components.StatusBadge
import com.asistenciaqr.app.presentation.theme.BrandColors
import com.asistenciaqr.app.presentation.theme.containerColorForRole
import com.asistenciaqr.app.presentation.theme.primaryColorForRole

@Composable
fun ProfileScreen(
    usuario: Usuario,
    state: AuthUiState,
    onSaveProfile: (String, String?) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    var nombre by rememberSaveable(usuario.uid) { mutableStateOf(usuario.nombreCompleto) }
    var especialidad by rememberSaveable(usuario.uid) { mutableStateOf(usuario.especialidad ?: "") }
    var nombreErr by remember { mutableStateOf<String?>(null) }
    var showSignOutDialog by remember { mutableStateOf(false) }

    if (showSignOutDialog) {
        ConfirmActionDialog(
            title = "Cerrar sesión",
            message = "¿Deseas cerrar tu sesión actual en AsistenciaQR?",
            confirmText = "Cerrar sesión",
            isDestructive = true,
            onConfirm = {
                showSignOutDialog = false
                onSignOut()
            },
            onDismiss = { showSignOutDialog = false }
        )
    }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-14 · Mi Perfil y Seguridad",
                subtitle = usuario.email,
                rol = usuario.rol,
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusBadge(
                label = "ROL: ${usuario.rol.name}",
                backgroundColor = containerColorForRole(usuario.rol),
                textColor = primaryColorForRole(usuario.rol)
            )

            if (state.generalError != null) {
                ErrorRetryCard(message = state.generalError)
            }

            if (state.profileSavedMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BrandColors.SuccessBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.profileSavedMessage,
                        color = BrandColors.LearnerDarkText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it; nombreErr = null },
                label = { Text("Nombre completo (editable)") },
                isError = nombreErr != null,
                supportingText = nombreErr?.let { msg -> { Text(msg) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (usuario.rol == RolUsuario.INSTRUCTOR) {
                OutlinedTextField(
                    value = especialidad,
                    onValueChange = { especialidad = it },
                    label = { Text("Especialidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            OutlinedTextField(
                value = usuario.documento,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("Documento (solo lectura)") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = usuario.email,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("Correo electrónico (solo lectura)") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val err = com.asistenciaqr.app.domain.validator.FormValidator.validarNombre(nombre)
                    nombreErr = err
                    if (err == null) {
                        onSaveProfile(nombre, especialidad.ifBlank { null })
                    }
                },
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = primaryColorForRole(usuario.rol)),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Guardar Cambios", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { showSignOutDialog = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandColors.ErrorRed),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text("Cerrar Sesión", fontWeight = FontWeight.Bold)
            }
        }
    }
}
