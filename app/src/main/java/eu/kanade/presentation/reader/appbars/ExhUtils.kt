package eu.kanade.presentation.reader.appbars

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Help
import mihon.icons.materialsymbols.rounded.Refresh
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleSwitch
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@Composable
@Suppress("UNUSED_PARAMETER", "LongMethod")
fun ExhUtils(
    isVisible: Boolean,
    onSetExhUtilsVisibility: (Boolean) -> Unit,
    backgroundColor: Color,
    isAutoScroll: Boolean,
    isAutoScrollEnabled: Boolean,
    onToggleAutoscroll: (Boolean) -> Unit,
    autoScrollFrequency: String,
    onSetAutoScrollFrequency: (String) -> Unit,
    onClickAutoScrollHelp: () -> Unit,
    onClickRetryAll: () -> Unit,
    onClickRetryAllHelp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = if (reduceMotion) fadeIn() else expandVertically() + fadeIn(),
            exit = if (reduceMotion) fadeOut() else shrinkVertically() + fadeOut(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .appleGlass(
                        tier = AppleGlassTier.Bar,
                        shape = AppleShapes.Large,
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val autoScrollInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .clip(AppleShapes.Medium)
                            .applePressable(
                                pressedScale = 0.97f,
                                enabled = isAutoScrollEnabled,
                                interactionSource = autoScrollInteraction,
                            )
                            .clickable(
                                enabled = isAutoScrollEnabled,
                                role = Role.Switch,
                                interactionSource = autoScrollInteraction,
                                indication = null,
                                onClick = {
                                    haptics.segmentTick()
                                    onToggleAutoscroll(!isAutoScroll)
                                },
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(TLMR.strings.eh_autoscroll),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        )
                        AppleSwitch(
                            checked = isAutoScroll,
                            onCheckedChange = null,
                            enabled = isAutoScrollEnabled,
                        )
                    }

                    Column(
                        modifier = Modifier.weight(0.85f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        var autoScrollFrequencyState by remember {
                            mutableStateOf(autoScrollFrequency)
                        }
                        OutlinedTextField(
                            value = autoScrollFrequencyState,
                            onValueChange = {
                                autoScrollFrequencyState = it
                                onSetAutoScrollFrequency(it)
                            },
                            isError = !isAutoScrollEnabled,
                            singleLine = true,
                            textStyle = AppleTypography.subheadline.tabular(),
                            shape = AppleShapes.Medium,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Decimal,
                            ),
                        )
                        AnimatedVisibility(!isAutoScrollEnabled) {
                            Text(
                                text = stringResource(TLMR.strings.eh_autoscroll_freq_invalid),
                                color = MaterialTheme.colorScheme.error,
                                style = AppleTypography.caption2,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }

                    ExhHelpIconButton(onClick = onClickAutoScrollHelp)
                }

                AppleInsetDivider(startIndent = 0.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val retryInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 40.dp)
                            .applePressable(
                                pressedScale = 0.96f,
                                interactionSource = retryInteraction,
                            )
                            .clip(AppleShapes.Capsule)
                            .background(
                                color = appleColors.tertiaryGroupedBackground.copy(alpha = 0.85f),
                                shape = AppleShapes.Capsule,
                            )
                            .clickable(
                                interactionSource = retryInteraction,
                                indication = null,
                                role = Role.Button,
                                onClick = {
                                    haptics.lightImpact()
                                    onClickRetryAll()
                                },
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Refresh,
                            contentDescription = null,
                            tint = appleColors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(TLMR.strings.eh_retry_all),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    ExhHelpIconButton(onClick = onClickRetryAllHelp)
                }
            }
        }

        val toggleInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 56.dp, minHeight = 32.dp)
                .applePressable(
                    pressedScale = 0.92f,
                    interactionSource = toggleInteraction,
                )
                .appleGlass(
                    tier = AppleGlassTier.Capsule,
                    shape = AppleShapes.Capsule,
                )
                .clip(AppleShapes.Capsule)
                .clickable(
                    interactionSource = toggleInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        haptics.lightImpact()
                        onSetExhUtilsVisibility(!isVisible)
                    },
                )
                .padding(horizontal = 18.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isVisible) {
                    Icons.Outlined.KeyboardArrowUp
                } else {
                    Icons.Outlined.KeyboardArrowDown
                },
                contentDescription = null,
                tint = appleColors.accent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ExhHelpIconButton(
    onClick: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    IconButton(
        onClick = {
            haptics.lightImpact()
            onClick()
        },
        interactionSource = interactionSource,
        modifier = Modifier
            .clip(AppleShapes.Capsule)
            .applePressable(
                pressedScale = 0.90f,
                interactionSource = interactionSource,
            ),
    ) {
        Icon(
            imageVector = MaterialSymbols.AutoMirroredRounded.Help,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
@PreviewLightDark
private fun ExhUtilsPreview() {
    Surface {
        ExhUtils(
            isVisible = true,
            onSetExhUtilsVisibility = {},
            backgroundColor = Color.Black,
            isAutoScroll = true,
            isAutoScrollEnabled = true,
            onToggleAutoscroll = {},
            autoScrollFrequency = "3.0",
            onSetAutoScrollFrequency = {},
            onClickAutoScrollHelp = {},
            onClickRetryAll = {},
            onClickRetryAllHelp = {},
        )
    }
}
