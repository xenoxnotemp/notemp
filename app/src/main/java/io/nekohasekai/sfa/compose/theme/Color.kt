package io.nekohasekai.sfa.compose.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Primary colors from existing app
val SingBoxPrimary = Color(0xFFD81B60)
val SingBoxPrimaryDark = Color(0xFFA00037)
val SingBoxPrimaryLight = Color(0xFFFF5C8D)

// Service status colors
val ServiceRunning = Color(0xFF4CAF50)
val ServiceStopped = Color(0xFF9E9E9E)
val ServiceError = Color(0xFFF44336)

// Log colors
val LogRed = Color(0xFFFF2158)
val LogGreen = Color(0xFF2ECC71)
val LogYellow = Color(0xFFE5E500)
val LogBlue = Color(0xFF3498DB)
val LogPurple = Color(0xFFE500E5)
val LogRedLight = Color(0xFFE91E63)
val LogBlueLight = Color(0xFF00A6B2)
val LogWhite = Color(0xFFECECEC)

// Material You seed color
val SeedColor = Color(0xFFD81B60)

// Additional semantic colors
val SuccessGreen = Color(0xFF4CAF50)
val WarningOrange = Color(0xFFFF9800)
val ErrorRed = Color(0xFFF44336)
val InfoBlue = Color(0xFF2196F3)

@Immutable
data class SemanticColors(
    val success: Color,
    val warning: Color,
    val info: Color,
    val error: Color,
    val neutral: Color,
)

@Composable
fun rememberSemanticColors(): SemanticColors {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    return remember(isDark, scheme.error, scheme.onSurfaceVariant) {
        if (isDark) {
            SemanticColors(
                success = Color(0xFF81C784),
                warning = Color(0xFFFFB74D),
                info = Color(0xFF64B5F6),
                error = scheme.error,
                neutral = scheme.onSurfaceVariant,
            )
        } else {
            SemanticColors(
                success = Color(0xFF2E7D32),
                warning = Color(0xFFA86500),
                info = Color(0xFF1565C0),
                error = scheme.error,
                neutral = scheme.onSurfaceVariant,
            )
        }
    }
}
