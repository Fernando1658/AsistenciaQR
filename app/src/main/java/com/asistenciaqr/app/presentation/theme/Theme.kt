package com.asistenciaqr.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.asistenciaqr.app.domain.model.RolUsuario

object BrandColors {
    val AdminPrimary = Color(0xFF1E3A8A)
    val AdminContainer = Color(0xFFEEF2FF)
    val InstructorPrimary = Color(0xFF1D4ED8)
    val InstructorContainer = Color(0xFFEFF6FF)
    val LearnerPrimary = Color(0xFF258D19)
    val LearnerContainer = Color(0xFFEEF8EC)
    val LearnerDarkText = Color(0xFF1B6912)

    val SuccessGreen = Color(0xFF258D19)
    val SuccessBg = Color(0xFFE3F6E0)
    val WarningAmber = Color(0xFFB45309)
    val WarningBg = Color(0xFFFFFBEB)
    val ErrorRed = Color(0xFFDC2626)
    val ErrorBg = Color(0xFFFEF2F2)

    val SurfaceBackground = Color(0xFFF8FAFC)
    val TextPrimary = Color(0xFF0F172A)
    val TextSecondary = Color(0xFF475569)
}

fun primaryColorForRole(rol: RolUsuario?): Color = when (rol) {
    RolUsuario.ADMINISTRADOR -> BrandColors.AdminPrimary
    RolUsuario.INSTRUCTOR -> BrandColors.InstructorPrimary
    RolUsuario.APRENDIZ -> BrandColors.LearnerPrimary
    null -> BrandColors.AdminPrimary
}

fun containerColorForRole(rol: RolUsuario?): Color = when (rol) {
    RolUsuario.ADMINISTRADOR -> BrandColors.AdminContainer
    RolUsuario.INSTRUCTOR -> BrandColors.InstructorContainer
    RolUsuario.APRENDIZ -> BrandColors.LearnerContainer
    null -> BrandColors.AdminContainer
}

private val AppTypography = Typography(
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal, lineHeight = 20.sp),
    labelSmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp)
)

@Composable
fun AsistenciaQrTheme(
    activeRole: RolUsuario? = null,
    content: @Composable () -> Unit
) {
    val primary = primaryColorForRole(activeRole)
    val secondaryContainer = containerColorForRole(activeRole)
    val scheme = lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = secondaryContainer,
        onPrimaryContainer = BrandColors.TextPrimary,
        background = BrandColors.SurfaceBackground,
        onBackground = BrandColors.TextPrimary,
        surface = Color.White,
        onSurface = BrandColors.TextPrimary,
        error = BrandColors.ErrorRed,
        onError = Color.White
    )
    MaterialTheme(
        colorScheme = scheme,
        typography = AppTypography,
        content = content
    )
}
