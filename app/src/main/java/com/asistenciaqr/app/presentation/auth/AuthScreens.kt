package com.asistenciaqr.app.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.asistenciaqr.app.presentation.components.ErrorRetryCard
import com.asistenciaqr.app.presentation.components.RoleTopAppBar
import com.asistenciaqr.app.presentation.theme.BrandColors

@Composable
fun LoginScreen(
    state: AuthUiState,
    onLoginClick: (String, String) -> Unit,
    onForgotPasswordClick: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "AsistenciaQR",
                subtitle = "Control de asistencia educativa",
                rol = null
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 460.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BrandColors.AdminContainer),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCode2,
                        contentDescription = "Logo AsistenciaQR",
                        tint = BrandColors.AdminPrimary,
                        modifier = Modifier.padding(16.dp).size(56.dp)
                    )
                }

                Text(
                    text = "Iniciar Sesión",
                    style = MaterialTheme.typography.titleLarge,
                    color = BrandColors.TextPrimary
                )
                Text(
                    text = "Ingresa con tu cuenta institucional (Administrador, Instructor o Aprendiz).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrandColors.TextSecondary,
                    textAlign = TextAlign.Center
                )

                if (state.generalError != null) {
                    ErrorRetryCard(message = state.generalError)
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Correo electrónico") },
                    isError = state.emailError != null,
                    supportingText = state.emailError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Contraseña") },
                    isError = state.passwordError != null,
                    supportingText = state.passwordError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = { onLoginClick(email, password) },
                    enabled = !state.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandColors.AdminPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Ingresar", fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = onForgotPasswordClick,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("¿Olvidaste tu contraseña?")
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    state: AuthUiState,
    onSendReset: (String) -> Unit,
    onBack: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            RoleTopAppBar(
                title = "P-02 · Recuperar Acceso",
                subtitle = "Restablecimiento por correo",
                rol = null,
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
            Text(
                text = "Ingresa el correo electrónico asociado a tu cuenta para recibir un enlace de restablecimiento.",
                style = MaterialTheme.typography.bodyMedium,
                color = BrandColors.TextSecondary
            )

            if (state.generalError != null) {
                ErrorRetryCard(message = state.generalError)
            }

            if (state.resetSentMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = BrandColors.SuccessBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.resetSentMessage,
                        color = BrandColors.LearnerDarkText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                isError = state.emailError != null,
                supportingText = state.emailError?.let { msg -> { Text(msg) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSendReset(email) },
                enabled = !state.isLoading,
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.AdminPrimary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Enviar enlace de recuperación", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
