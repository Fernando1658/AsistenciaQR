package com.asistenciaqr.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.asistenciaqr.app.presentation.auth.AuthViewModel
import com.asistenciaqr.app.presentation.navigation.AsistenciaQrNavGraph
import com.asistenciaqr.app.presentation.theme.AsistenciaQrTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val authViewModel: AuthViewModel = hiltViewModel()
            val authState by authViewModel.uiState.collectAsStateWithLifecycle()

            AsistenciaQrTheme(activeRole = authState.currentUser?.rol) {
                AsistenciaQrNavGraph(authViewModel = authViewModel)
            }
        }
    }
}
