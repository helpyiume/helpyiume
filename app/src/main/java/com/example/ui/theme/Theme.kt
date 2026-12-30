package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AgeTier
import com.example.data.KidColorOption

private val KidsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private val ModernShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun HelpTumeTheme(
    selectedColor: KidColorOption = KidColorOption.GOOGLE_BLUE,
    ageTier: AgeTier = AgeTier.JUNIOR,
    isParentMode: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val shapes = if (!isParentMode && ageTier == AgeTier.KIDS) KidsShapes else ModernShapes

    val colorScheme = if (isParentMode) {
        if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF9EB2FF),
                onPrimary = Color(0xFF14204A),
                primaryContainer = Color(0xFF283566),
                onPrimaryContainer = Color(0xFFE3E8FF),
                secondary = Color(0xFF7DD3C0),
                onSecondary = Color(0xFF06372E),
                secondaryContainer = Color(0xFF183F3A),
                onSecondaryContainer = Color(0xFFD2F5EC),
                tertiary = Color(0xFFD9B8FF),
                onTertiary = Color(0xFF331B57),
                tertiaryContainer = Color(0xFF3E2963),
                onTertiaryContainer = Color(0xFFF0E6FF),
                error = Color(0xFFFF8E92),
                onError = Color(0xFF5D0008),
                errorContainer = Color(0xFF4D1A1D),
                onErrorContainer = SoftPeach,
                background = Color(0xFF0F1420),
                onBackground = Color(0xFFEEF1F8),
                surface = Color(0xFF181F30),
                onSurface = Color(0xFFEEF1F8),
                surfaceVariant = Color(0xFF212A40),
                onSurfaceVariant = Color(0xFFAEB9D0),
                outline = Color(0xFF2F3A56),
                outlineVariant = Color(0xFF232C44),
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF3A4F8F),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE5EAFA),
                onPrimaryContainer = Color(0xFF1B2B5E),
                secondary = Color(0xFF2D7F73),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD8F0EC),
                onSecondaryContainer = Color(0xFF0D4039),
                tertiary = Color(0xFF6B5B95),
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFEDE8F7),
                onTertiaryContainer = Color(0xFF2F234E),
                error = BerryCoral,
                onError = Color.White,
                errorContainer = SoftPeach,
                onErrorContainer = Color(0xFF6B1014),
                background = Color(0xFFF7F8FB),
                onBackground = Color(0xFF1B2233),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1B2233),
                surfaceVariant = Color(0xFFECEFF6),
                onSurfaceVariant = Color(0xFF566076),
                outline = Color(0xFFDDE2EE),
                outlineVariant = Color(0xFFEAEDF5),
            )
        }
    } else if (darkTheme) {
        darkColorScheme(
            primary = selectedColor.darkPrimaryColor,
            onPrimary = Color(0xFF0E1729),
            primaryContainer = selectedColor.darkContainerColor,
            onPrimaryContainer = selectedColor.containerColor,
            secondary = GoldLight,
            onSecondary = Color(0xFF3E2600),
            secondaryContainer = GoldContainerDark,
            onSecondaryContainer = Buttercream,
            tertiary = MintLight,
            onTertiary = Color(0xFF003731),
            tertiaryContainer = MintContainerDark,
            onTertiaryContainer = MintSplash,
            error = Color(0xFFFF8E92),
            onError = Color(0xFF5D0008),
            errorContainer = Color(0xFF4D1A1D),
            onErrorContainer = SoftPeach,
            background = Color(0xFF10141D),
            onBackground = Color(0xFFF1F4F9),
            surface = Color(0xFF181E2B),
            onSurface = Color(0xFFF1F4F9),
            surfaceVariant = Color(0xFF21293A),
            onSurfaceVariant = Color(0xFFAEB8CC),
            outline = Color(0xFF2D374C),
            outlineVariant = Color(0xFF222A3B),
        )
    } else {
        // Clean modern Google-like Material 3 surfaces (crisp alabaster canvas + pure white cards)
        lightColorScheme(
            primary = selectedColor.primaryColor,
            onPrimary = Color.White,
            primaryContainer = selectedColor.containerColor,
            onPrimaryContainer = selectedColor.onContainerColor,
            secondary = selectedColor.accentColor,
            onSecondary = Color.White,
            secondaryContainer = selectedColor.containerColor.copy(alpha = 0.65f),
            onSecondaryContainer = selectedColor.onContainerColor,
            tertiary = Color(0xFF0D9488),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFD5F5F1),
            onTertiaryContainer = Color(0xFF064740),
            error = BerryCoral,
            onError = Color.White,
            errorContainer = SoftPeach,
            onErrorContainer = Color(0xFF6B1014),
            background = Color(0xFFF8F9FC),
            onBackground = Color(0xFF19202E),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF19202E),
            surfaceVariant = Color(0xFFF0F2F7),
            onSurfaceVariant = Color(0xFF586276),
            outline = Color(0xFFE0E4ED),
            outlineVariant = Color(0xFFECEFF5),
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = shapes,
        content = content,
    )
}
