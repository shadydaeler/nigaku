package eu.kanade.presentation.more.settings.screen.appearance

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.more.settings.widget.ThemeColorPickerWidget
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun AppCustomThemeColorPickerScreen() {
    val context = LocalContext.current
    val uiPreferences = remember(context) { context.appGraph.uiPreferences }

    val navigator = LocalNavigator.current
    val controller = rememberColorPickerController()
    val appleColors = LocalAppleColors.current

    val customColorPref = uiPreferences.colorTheme
    val customColor by customColorPref.collectAsState()

    val appThemePref = uiPreferences.appTheme

    val currentColor by remember {
        mutableIntStateOf(customColor)
    }

    val previewColor = controller.selectedColor.value

    LaunchedEffect(customColorPref) {
        customColorPref.set(currentColor)
    }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(TLMR.strings.pref_custom_color),
                navigateUp = navigator::pop,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            MiniPhoneThemePreviewCard(
                accentColor = previewColor,
            )

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Large,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 16.dp),
                ) {
                    ThemeColorPickerWidget(
                        controller = controller,
                        initialColor = Color(currentColor),
                        onItemClick = { color, appTheme ->
                            customColorPref.set(color.toArgb())
                            appThemePref.set(appTheme)
                            (context as? Activity)?.let { ActivityCompat.recreate(it) }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniPhoneThemePreviewCard(
    accentColor: Color,
) {
    val appleColors = LocalAppleColors.current
    val accentContentColor = if (accentColor.luminance() > 0.52f) Color.Black else Color.White
    val hexCode = remember(accentColor) {
        String.format("#%06X", 0xFFFFFF and accentColor.toArgb())
    }

    AppleGroupedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = AppleShapes.Large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(TLMR.strings.custom_color_description),
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .clip(AppleShapes.Capsule)
                        .background(accentColor.copy(alpha = 0.14f), AppleShapes.Capsule)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = hexCode,
                        style = AppleTypography.caption1.tabular(),
                        color = accentColor,
                    )
                }
            }

            // Mini iOS-style phone preview canvas
            val phoneShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .width(232.dp)
                    .clip(phoneShape)
                    .background(appleColors.groupedBackground, phoneShape)
                    .border(1.dp, appleColors.separator, phoneShape)
                    .padding(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Dynamic island / speaker pill
                    Box(
                        modifier = Modifier
                            .size(width = 54.dp, height = 12.dp)
                            .clip(AppleShapes.Capsule)
                            .background(
                                if (appleColors.isDark) Color.Black else Color(0xFF1C1C1E),
                                AppleShapes.Capsule,
                            ),
                    )

                    // Mini grouped card inside the phone canvas
                    AppleGroupedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppleShapes.Medium,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(accentColor),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.68f)
                                        .height(7.dp)
                                        .clip(AppleShapes.Capsule)
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.45f)
                                        .height(5.dp)
                                        .clip(AppleShapes.Capsule)
                                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 14.dp)
                                    .clip(AppleShapes.Capsule)
                                    .background(accentColor),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(2.dp)
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            }
                        }

                        AppleInsetDivider(startIndent = 12.dp)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .clip(AppleShapes.Capsule)
                                    .background(accentColor, AppleShapes.Capsule),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(MR.strings.action_apply),
                                    style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
                                    color = accentContentColor,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Floating bottom glass tab pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .appleGlass(
                                tier = AppleGlassTier.Capsule,
                                shape = AppleShapes.Capsule,
                            )
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 22.dp, height = 8.dp)
                                .clip(AppleShapes.Capsule)
                                .background(accentColor),
                        )
                        repeat(3) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)),
                            )
                        }
                    }
                }
            }
        }
    }
}
