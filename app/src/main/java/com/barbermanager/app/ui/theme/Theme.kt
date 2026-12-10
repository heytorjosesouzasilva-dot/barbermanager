package com.barbermanager.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/* Paleta copiada do style.css do sistema web em PHP */
val NavSlate = Color(0xFF1F2937)      // .topnav
val Amber = Color(0xFFF59E0B)         // destaque (.btn-primary, .marca)
val AmberDark = Color(0xFFD97706)     // hover do botão
val PageBg = Color(0xFFF4F6F9)        // body
val TextMuted = Color(0xFF6B7280)
val BorderGray = Color(0xFFE5E7EB)
val AvisoBg = Color(0xFFFFF7ED)       // .aviso
val AvisoText = Color(0xFF7C2D12)

val Gold = AmberDark                  // nível Ouro / "confirmado"
val SuccessGreen = Color(0xFF16A34A)
val WarningAmber = Color(0xFFB45309)
val InfoBlue = Color(0xFF2563EB)
val DangerRed = Color(0xFFEF4444)     // .btn-danger

private val BarberColors = lightColorScheme(
    primary = Amber,
    onPrimary = Color.White,
    primaryContainer = AvisoBg,
    onPrimaryContainer = AvisoText,
    secondary = TextMuted,
    onSecondary = Color.White,
    background = PageBg,
    onBackground = Color(0xFF1F2937),
    surface = Color.White,
    onSurface = Color(0xFF1F2937),
    surfaceVariant = Color(0xFFF9FAFB),
    onSurfaceVariant = TextMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    surfaceContainerHighest = Color(0xFFF9FAFB),
    outline = Color(0xFF9CA3AF),
    outlineVariant = BorderGray,
    error = DangerRed,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

/* Títulos um pouco mais fortes que o padrão */
private val base = Typography()
private val BarberTypography = Typography(
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold)
)

/* Cantos arredondados (campos de texto usam o extraSmall) */
private val BarberShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun BarberManagerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BarberColors,
        typography = BarberTypography,
        shapes = BarberShapes,
        content = content
    )
}
