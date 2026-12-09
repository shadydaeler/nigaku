package eu.kanade.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.icerock.moko.resources.StringResource
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.VisibilityOff
import mihon.icons.materialsymbols.rounded.Warning
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.i18n.stringResource

val DownloadedOnlyBannerBackgroundColor
    @Composable get() = MaterialTheme.colorScheme.tertiary
val IncognitoModeBannerBackgroundColor
    @Composable get() = MaterialTheme.colorScheme.primary
val IndexingBannerBackgroundColor
    @Composable get() = MaterialTheme.colorScheme.secondary

private val IncognitoPillColor = Color(0xFF1E1B4B)
private val IncognitoPillBorder = Color(0xFF6366F1)
private val DownloadedOnlyPillColor = Color(0xFF0F766E)
private val DownloadedOnlyPillBorder = Color(0xFF2DD4BF)

@Composable
fun WarningBanner(
    textRes: StringResource,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.error)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = MaterialSymbols.Rounded.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onError,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(textRes),
            color = MaterialTheme.colorScheme.onError,
            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun AppStateBanners(
    downloadedOnlyMode: Boolean,
    incognitoMode: Boolean,
    indexing: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val anyActive = indexing || downloadedOnlyMode || incognitoMode

    val containerEnter = if (reduceMotion) {
        fadeIn(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        expandVertically(animationSpec = appleSpring(response = 0.35f, damping = 1.0f)) +
            fadeIn(animationSpec = tween(durationMillis = 180))
    }
    val containerExit = if (reduceMotion) {
        fadeOut(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        shrinkVertically(animationSpec = appleSpring(response = 0.30f, damping = 1.0f)) +
            fadeOut(animationSpec = tween(durationMillis = 140))
    }

    val pillEnter = if (reduceMotion) {
        fadeIn(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        expandVertically(animationSpec = appleSpring(response = 0.32f, damping = 1.0f)) +
            fadeIn(animationSpec = tween(durationMillis = 180)) +
            scaleIn(
                initialScale = 0.90f,
                animationSpec = appleSpring(response = 0.32f, damping = 0.85f),
            )
    }
    val pillExit = if (reduceMotion) {
        fadeOut(animationSpec = tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs))
    } else {
        shrinkVertically(animationSpec = appleSpring(response = 0.28f, damping = 1.0f)) +
            fadeOut(animationSpec = tween(durationMillis = 140)) +
            scaleOut(
                targetScale = 0.90f,
                animationSpec = appleSpring(response = 0.28f, damping = 1.0f),
            )
    }

    AnimatedVisibility(
        visible = anyActive,
        enter = containerEnter,
        exit = containerExit,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            // Priority order: Indexing > DownloadedOnly > IncognitoMode
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AnimatedVisibility(
                    visible = indexing,
                    enter = pillEnter,
                    exit = pillExit,
                ) {
                    IndexingDownloadBanner()
                }

                AnimatedVisibility(
                    visible = downloadedOnlyMode,
                    enter = pillEnter,
                    exit = pillExit,
                ) {
                    DownloadedOnlyModeBanner()
                }

                AnimatedVisibility(
                    visible = incognitoMode,
                    enter = pillEnter,
                    exit = pillExit,
                ) {
                    IncognitoModeBanner()
                }
            }
        }
    }
}

@Composable
private fun DownloadedOnlyModeBanner(modifier: Modifier = Modifier) {
    StatusPill(
        text = stringResource(MR.strings.label_downloaded_only),
        icon = MaterialSymbols.Rounded.Download,
        containerColor = DownloadedOnlyPillColor,
        borderColor = DownloadedOnlyPillBorder,
        contentColor = Color.White,
        modifier = modifier,
    )
}

@Composable
private fun IncognitoModeBanner(modifier: Modifier = Modifier) {
    StatusPill(
        text = stringResource(MR.strings.pref_incognito_mode),
        icon = MaterialSymbols.Rounded.VisibilityOff,
        containerColor = IncognitoPillColor,
        borderColor = IncognitoPillBorder,
        contentColor = Color.White,
        modifier = modifier,
    )
}

@Composable
private fun IndexingDownloadBanner(modifier: Modifier = Modifier) {
    val isDark = isSystemInDarkTheme()
    val accessibility = LocalAppleAccessibility.current
    val containerColor = if (isDark) Color(0xFF1C1C1E) else Color(0xFFF2F2F7)
    val contentColor = if (isDark) Color.White else Color(0xFF1C1C1E)
    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp
    val borderColor = if (isDark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.12f)

    Row(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = AppleShapes.Capsule, clip = false)
            .appleGlass(
                tier = AppleGlassTier.Capsule,
                shape = AppleShapes.Capsule,
                tintOverride = containerColor.copy(alpha = 0.88f),
                borderEnabled = false,
            )
            .border(width = borderWidth, color = borderColor, shape = AppleShapes.Capsule)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppleActivitySpinner(
            modifier = Modifier.size(14.dp),
            color = contentColor,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(MR.strings.download_notifier_cache_renewal),
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}

@Composable
private fun StatusPill(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    val accessibility = LocalAppleAccessibility.current
    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp

    Row(
        modifier = modifier
            .shadow(elevation = 6.dp, shape = AppleShapes.Capsule, clip = false)
            .appleGlass(
                tier = AppleGlassTier.Capsule,
                shape = AppleShapes.Capsule,
                tintOverride = containerColor.copy(alpha = 0.90f),
                borderEnabled = false,
            )
            .border(
                width = borderWidth,
                color = borderColor.copy(alpha = if (accessibility.increaseContrast) 0.85f else 0.45f),
                shape = AppleShapes.Capsule,
            )
            .padding(horizontal = 14.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(14.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            color = contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
        )
    }
}
