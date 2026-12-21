package com.asistenciaqr.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.asistenciaqr.app.domain.model.RolUsuario
import com.asistenciaqr.app.presentation.admin.AdminDashboardScreen
import com.asistenciaqr.app.presentation.admin.AdminGroupsScreen
import com.asistenciaqr.app.presentation.admin.AdminRecordsAndAuditScreen
import com.asistenciaqr.app.presentation.admin.AdminUsersScreen
import com.asistenciaqr.app.presentation.admin.AdminViewModel
import com.asistenciaqr.app.presentation.auth.AuthViewModel
import com.asistenciaqr.app.presentation.auth.ForgotPasswordScreen
import com.asistenciaqr.app.presentation.auth.LoginScreen
import com.asistenciaqr.app.presentation.components.ConfirmActionDialog
import com.asistenciaqr.app.presentation.components.LoadingStateView
import com.asistenciaqr.app.presentation.instructor.InstructorHomeScreen
import com.asistenciaqr.app.presentation.instructor.InstructorReportsScreen
import com.asistenciaqr.app.presentation.instructor.InstructorSessionsScreen
import com.asistenciaqr.app.presentation.instructor.InstructorViewModel
import com.asistenciaqr.app.presentation.instructor.QrDisplayScreen
import com.asistenciaqr.app.presentation.learner.LearnerHistoryScreen
import com.asistenciaqr.app.presentation.learner.LearnerHomeScreen
import com.asistenciaqr.app.presentation.learner.LearnerViewModel
import com.asistenciaqr.app.presentation.learner.QrScannerScreen
import com.asistenciaqr.app.presentation.profile.ProfileScreen

object AppRoutes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val PROFILE = "profile"

    const val ADMIN_HOME = "admin_home"
    const val ADMIN_USERS = "admin_users"
    const val ADMIN_GROUPS = "admin_groups"
    const val ADMIN_RECORDS = "admin_records"

    const val INSTRUCTOR_HOME = "instructor_home"
    const val INSTRUCTOR_SESSIONS = "instructor_sessions?groupId={groupId}"
    const val INSTRUCTOR_QR = "instructor_qr/{sessionId}/{groupId}"
    const val INSTRUCTOR_REPORTS = "instructor_reports?groupId={groupId}"

    const val LEARNER_HOME = "learner_home"
    const val LEARNER_SCANNER = "learner_scanner"
    const val LEARNER_HISTORY = "learner_history"

    fun instructorSessions(groupId: String? = null): String =
        if (groupId != null) "instructor_sessions?groupId=$groupId" else "instructor_sessions"

    fun instructorQr(sessionId: String, groupId: String): String =
        "instructor_qr/$sessionId/$groupId"

    fun instructorReports(groupId: String? = null): String =
        if (groupId != null) "instructor_reports?groupId=$groupId" else "instructor_reports"
}

@Composable
fun AsistenciaQrNavGraph(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    val adminViewModel: AdminViewModel = hiltViewModel()
    val instructorViewModel: InstructorViewModel = hiltViewModel()
    val learnerViewModel: LearnerViewModel = hiltViewModel()

    var showSignOutConfirm by remember { mutableStateOf(false) }

    val performFullSignOut: () -> Unit = {
        adminViewModel.stopObserving()
        instructorViewModel.stopObserving()
        learnerViewModel.stopObserving()
        authViewModel.signOut()
        navController.navigate(AppRoutes.LOGIN) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    if (showSignOutConfirm) {
        ConfirmActionDialog(
            title = "Cerrar sesión",
            message = "¿Confirmas cerrar tu sesión actual en AsistenciaQR?",
            confirmText = "Cerrar sesión",
            isDestructive = true,
            onConfirm = {
                showSignOutConfirm = false
                performFullSignOut()
            },
            onDismiss = { showSignOutConfirm = false }
        )
    }

    // RoleGuard global: sincroniza sesion activa y redirige al panel autorizado (RF-03, RF-04)
    val currentUser = authState.currentUser
    LaunchedEffect(authState.isCheckingSession, currentUser?.uid, currentUser?.rol) {
        if (authState.isCheckingSession) return@LaunchedEffect
        if (currentUser == null) {
            adminViewModel.stopObserving()
            instructorViewModel.stopObserving()
            learnerViewModel.stopObserving()
            val curRoute = navController.currentBackStackEntry?.destination?.route
            if (curRoute != AppRoutes.LOGIN && curRoute != AppRoutes.FORGOT_PASSWORD) {
                navController.navigate(AppRoutes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            val targetRoute = when (currentUser.rol) {
                RolUsuario.ADMINISTRADOR -> {
                    adminViewModel.startObserving(currentUser.uid)
                    AppRoutes.ADMIN_HOME
                }
                RolUsuario.INSTRUCTOR -> {
                    instructorViewModel.startObserving(currentUser.uid)
                    AppRoutes.INSTRUCTOR_HOME
                }
                RolUsuario.APRENDIZ -> {
                    learnerViewModel.startObserving(currentUser.uid)
                    AppRoutes.LEARNER_HOME
                }
            }
            val curRoute = navController.currentBackStackEntry?.destination?.route
            if (curRoute == AppRoutes.SPLASH || curRoute == AppRoutes.LOGIN || curRoute == AppRoutes.FORGOT_PASSWORD) {
                navController.navigate(targetRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppRoutes.SPLASH
    ) {
        composable(AppRoutes.SPLASH) {
            LoadingStateView("Verificando sesión y permisos...")
        }

        composable(AppRoutes.LOGIN) {
            LoginScreen(
                state = authState,
                onLoginClick = { email, password -> authViewModel.signIn(email, password) },
                onForgotPasswordClick = {
                    authViewModel.clearFeedback()
                    navController.navigate(AppRoutes.FORGOT_PASSWORD)
                }
            )
        }

        composable(AppRoutes.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                state = authState,
                onSendReset = { email -> authViewModel.sendPasswordReset(email) },
                onBack = {
                    authViewModel.clearFeedback()
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.PROFILE) {
            val user = currentUser ?: return@composable
            ProfileScreen(
                usuario = user,
                state = authState,
                onSaveProfile = { nombre, esp -> authViewModel.updateProfile(nombre, esp) },
                onSignOut = performFullSignOut,
                onBack = {
                    authViewModel.clearFeedback()
                    navController.popBackStack()
                }
            )
        }

        // ==================== MODULO ADMINISTRADOR (P-03 .. P-06) ====================
        composable(AppRoutes.ADMIN_HOME) {
            val user = currentUser?.takeIf { it.rol == RolUsuario.ADMINISTRADOR } ?: return@composable
            val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()
            AdminDashboardScreen(
                adminUser = user,
                state = adminState,
                onRefresh = { adminViewModel.startObserving(user.uid) },
                onOpenUsers = { navController.navigate(AppRoutes.ADMIN_USERS) },
                onOpenGroups = { navController.navigate(AppRoutes.ADMIN_GROUPS) },
                onOpenRecords = { navController.navigate(AppRoutes.ADMIN_RECORDS) },
                onOpenProfile = { navController.navigate(AppRoutes.PROFILE) },
                onSignOut = { showSignOutConfirm = true }
            )
        }

        composable(AppRoutes.ADMIN_USERS) {
            val user = currentUser?.takeIf { it.rol == RolUsuario.ADMINISTRADOR } ?: return@composable
            val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()
            AdminUsersScreen(
                adminUid = user.uid,
                state = adminState,
                onCreateUser = { n, e, d, p, r, esp -> adminViewModel.createUser(n, e, d, p, r, esp) },
                onUpdateUser = { aUid, tUid, n, d, r, esp, act -> adminViewModel.updateUser(aUid, tUid, n, d, r, esp, act) },
                onClearFeedback = { adminViewModel.clearFeedback() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.ADMIN_GROUPS) {
            currentUser?.takeIf { it.rol == RolUsuario.ADMINISTRADOR } ?: return@composable
            val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()
            AdminGroupsScreen(
                state = adminState,
                onCreateGroup = { cod, nom, desc, inst -> adminViewModel.createGroup(cod, nom, desc, inst) },
                onUpdateGroup = { gId, cod, nom, desc, est, inst -> adminViewModel.updateGroup(gId, cod, nom, desc, est, inst) },
                onObserveEnrollments = { gId -> adminViewModel.observeGroupEnrollments(gId) },
                onToggleEnrollment = { gId, uId, est -> adminViewModel.toggleEnrollment(gId, uId, est) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(AppRoutes.ADMIN_RECORDS) {
            currentUser?.takeIf { it.rol == RolUsuario.ADMINISTRADOR } ?: return@composable
            val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()
            AdminRecordsAndAuditScreen(
                state = adminState,
                onLoadGroupAttendances = { gId -> adminViewModel.loadGroupAttendances(gId) },
                onBack = { navController.popBackStack() }
            )
        }

        // ==================== MODULO INSTRUCTOR (P-07 .. P-10) ====================
        composable(AppRoutes.INSTRUCTOR_HOME) {
            val user = currentUser?.takeIf { it.rol == RolUsuario.INSTRUCTOR } ?: return@composable
            val instState by instructorViewModel.uiState.collectAsStateWithLifecycle()
            InstructorHomeScreen(
                instructor = user,
                state = instState,
                onOpenSessions = { gId -> navController.navigate(AppRoutes.instructorSessions(gId)) },
                onOpenQr = { sId, gId -> navController.navigate(AppRoutes.instructorQr(sId, gId)) },
                onOpenReports = { gId -> navController.navigate(AppRoutes.instructorReports(gId)) },
                onOpenProfile = { navController.navigate(AppRoutes.PROFILE) },
                onSignOut = { showSignOutConfirm = true }
            )
        }

        composable(
            route = AppRoutes.INSTRUCTOR_SESSIONS,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            val user = currentUser?.takeIf { it.rol == RolUsuario.INSTRUCTOR } ?: return@composable
            val instState by instructorViewModel.uiState.collectAsStateWithLifecycle()
            val groupId = entry.arguments?.getString("groupId")
            InstructorSessionsScreen(
                instructorUid = user.uid,
                initialGroupId = groupId,
                state = instState,
                onCreateSession = { g, uid, t, d, ini, fin, dur, now, onActive ->
                    instructorViewModel.createSession(g, uid, t, d, ini, fin, dur, now, onActive)
                },
                onTransitionSession = { ses, st, cb -> instructorViewModel.transitionSession(ses, st, cb) },
                onOpenQr = { sId, gId -> navController.navigate(AppRoutes.instructorQr(sId, gId)) },
                onOpenReport = { gId -> navController.navigate(AppRoutes.instructorReports(gId)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.INSTRUCTOR_QR,
            arguments = listOf(
                navArgument("sessionId") { type = NavType.StringType },
                navArgument("groupId") { type = NavType.StringType }
            )
        ) { entry ->
            currentUser?.takeIf { it.rol == RolUsuario.INSTRUCTOR } ?: return@composable
            val instState by instructorViewModel.uiState.collectAsStateWithLifecycle()
            val sessionId = entry.arguments?.getString("sessionId") ?: return@composable
            val groupId = entry.arguments?.getString("groupId") ?: return@composable
            QrDisplayScreen(
                sessionId = sessionId,
                groupId = groupId,
                state = instState,
                onObserveSession = { sId, gId -> instructorViewModel.observeSessionLive(sId, gId) },
                onRegenerateQr = { ses, dur -> instructorViewModel.regenerateQr(ses, dur) },
                onCloseSession = { ses ->
                    instructorViewModel.transitionSession(ses, com.asistenciaqr.app.domain.model.EstadoSesion.CERRADA)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppRoutes.INSTRUCTOR_REPORTS,
            arguments = listOf(navArgument("groupId") { type = NavType.StringType; nullable = true; defaultValue = null })
        ) { entry ->
            currentUser?.takeIf { it.rol == RolUsuario.INSTRUCTOR } ?: return@composable
            val instState by instructorViewModel.uiState.collectAsStateWithLifecycle()
            val groupId = entry.arguments?.getString("groupId")
            InstructorReportsScreen(
                initialGroupId = groupId,
                state = instState,
                onLoadGroupContext = { gId -> instructorViewModel.loadGroupContext(gId) },
                onCalculateGroupReport = { gId, d, h -> instructorViewModel.calculateGroupReport(gId, d, h) },
                onBack = { navController.popBackStack() }
            )
        }

        // ==================== MODULO APRENDIZ (P-11 .. P-13) ====================
        composable(AppRoutes.LEARNER_HOME) {
            val user = currentUser?.takeIf { it.rol == RolUsuario.APRENDIZ } ?: return@composable
            val learnerState by learnerViewModel.uiState.collectAsStateWithLifecycle()
            val stats = learnerViewModel.computePersonalStats(user.uid, null)
            LearnerHomeScreen(
                aprendiz = user,
                state = learnerState,
                stats = stats,
                onOpenScanner = {
                    learnerViewModel.clearScanResult()
                    navController.navigate(AppRoutes.LEARNER_SCANNER)
                },
                onOpenHistory = { navController.navigate(AppRoutes.LEARNER_HISTORY) },
                onOpenProfile = { navController.navigate(AppRoutes.PROFILE) },
                onSignOutClick = { showSignOutConfirm = true }
            )
        }

        composable(AppRoutes.LEARNER_SCANNER) {
            currentUser?.takeIf { it.rol == RolUsuario.APRENDIZ } ?: return@composable
            val learnerState by learnerViewModel.uiState.collectAsStateWithLifecycle()
            QrScannerScreen(
                state = learnerState,
                onQrScanned = { raw -> learnerViewModel.submitQrPayload(raw) },
                onRetryScan = { learnerViewModel.clearScanResult() },
                onOpenHistory = {
                    navController.navigate(AppRoutes.LEARNER_HISTORY) {
                        popUpTo(AppRoutes.LEARNER_HOME)
                    }
                },
                onBack = {
                    learnerViewModel.clearScanResult()
                    navController.popBackStack()
                }
            )
        }

        composable(AppRoutes.LEARNER_HISTORY) {
            val user = currentUser?.takeIf { it.rol == RolUsuario.APRENDIZ } ?: return@composable
            val learnerState by learnerViewModel.uiState.collectAsStateWithLifecycle()
            LearnerHistoryScreen(
                aprendizUid = user.uid,
                state = learnerState,
                onSelectGroupFilter = { gId -> learnerViewModel.selectGroupFilter(gId) },
                onBack = { navController.popBackStack() }
            )
        }
    }
}
