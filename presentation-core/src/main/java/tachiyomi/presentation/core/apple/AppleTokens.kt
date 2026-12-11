package tachiyomi.presentation.core.apple

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

object AppleShapes {
    val Small = RoundedCornerShape(10.dp)
    val Medium = RoundedCornerShape(14.dp)
    val Large = RoundedCornerShape(22.dp)
    val Sheet = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    val Dialog = RoundedCornerShape(22.dp)
    val Capsule = CircleShape

    val MaterialShapes = Shapes(
        extraSmall = Small,
        small = Small,
        medium = Medium,
        large = Large,
        extraLarge = Dialog,
    )
}

@Immutable
data class AppleColorTokens(
    val isDark: Boolean,
    val isAmoled: Boolean,
    val groupedBackground: Color,
    val secondaryGroupedBackground: Color,
    val tertiaryGroupedBackground: Color,
    val separator: Color,
    val glassSurface: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val destructive: Color,
    val accent: Color,
    val ambientHeroGlow: Color,
)

val LocalAppleColors = compositionLocalOf { appleLightColors(Color(0xFF007AFF)) }

fun appleLightColors(
    accent: Color,
    ambientGlow: Color? = null,
): AppleColorTokens = AppleColorTokens(
    isDark = false,
    isAmoled = false,
    groupedBackground = Color(0xFFF2F2F7),
    secondaryGroupedBackground = Color(0xFFFFFFFF),
    tertiaryGroupedBackground = Color(0xFFF9F9FB),
    separator = Color(0xFF3C3C43).copy(alpha = 0.18f),
    glassSurface = Color(0xFFF9F9FB),
    glassBorderTop = Color.White.copy(alpha = 0.72f),
    glassBorderBottom = Color(0xFF3C3C43).copy(alpha = 0.12f),
    destructive = Color(0xFFFF3B30),
    accent = accent,
    ambientHeroGlow = ambientGlow ?: accent,
)

fun appleDarkColors(
    accent: Color,
    isAmoled: Boolean,
    ambientGlow: Color? = null,
): AppleColorTokens = AppleColorTokens(
    isDark = true,
    isAmoled = isAmoled,
    groupedBackground = if (isAmoled) Color.Black else Color(0xFF0D0D0F),
    secondaryGroupedBackground = Color(0xFF1C1C1E),
    tertiaryGroupedBackground = Color(0xFF2C2C2E),
    separator = Color(0xFF545458).copy(alpha = 0.38f),
    glassSurface = if (isAmoled) Color(0xFF141416) else Color(0xFF1C1C1E),
    glassBorderTop = Color.White.copy(alpha = 0.24f),
    glassBorderBottom = Color.White.copy(alpha = 0.06f),
    destructive = Color(0xFFFF453A),
    accent = accent,
    ambientHeroGlow = ambientGlow ?: accent,
)

fun appleColorsFromScheme(
    scheme: ColorScheme,
    isDark: Boolean,
    isAmoled: Boolean,
    ambientGlow: Color? = null,
): AppleColorTokens = if (isDark) {
    appleDarkColors(
        accent = scheme.primary,
        isAmoled = isAmoled,
        ambientGlow = ambientGlow,
    )
} else {
    appleLightColors(
        accent = scheme.primary,
        ambientGlow = ambientGlow,
    )
}

object AppleTypography {
    val largeTitle = TextStyle(
        fontSize = 34.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 40.sp,
        letterSpacing = (-0.025).em,
    )

    val title1 = TextStyle(
        fontSize = 28.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 33.sp,
        letterSpacing = (-0.020).em,
    )

    val title2 = TextStyle(
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 27.sp,
        letterSpacing = (-0.015).em,
    )

    val title3 = TextStyle(
        fontSize = 20.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 25.sp,
        letterSpacing = (-0.010).em,
    )

    val headline = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
        letterSpacing = (-0.010).em,
    )

    val body = TextStyle(
        fontSize = 17.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 23.sp,
        letterSpacing = 0.em,
    )

    val callout = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 21.sp,
        letterSpacing = 0.em,
    )

    val subheadline = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        letterSpacing = 0.002.em,
    )

    val footnote = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 18.sp,
        letterSpacing = 0.005.em,
    )

    val caption1 = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        letterSpacing = 0.010.em,
    )

    val caption2 = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 13.sp,
        letterSpacing = 0.015.em,
    )

    fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")

    val MaterialTypography = Typography(
        displayLarge = largeTitle,
        displayMedium = title1,
        displaySmall = title2,
        headlineLarge = title1,
        headlineMedium = title2,
        headlineSmall = title3,
        titleLarge = title3,
        titleMedium = headline,
        titleSmall = subheadline.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = body,
        bodyMedium = subheadline,
        bodySmall = footnote,
        labelLarge = subheadline.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = caption1,
        labelSmall = caption2,
    )
}
