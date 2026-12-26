package tachiyomi.presentation.core.apple

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AppleSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badgeCounts: List<Int?> = emptyList(),
) {
    if (items.isEmpty()) return

    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()
    val density = LocalDensity.current

    val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    var trackWidthPx by remember { mutableIntStateOf(0) }
    val segmentWidthPx = if (trackWidthPx > 0) trackWidthPx.toFloat() / items.size else 0f

    val thumbOffsetPx by animateFloatAsState(
        targetValue = safeSelectedIndex * segmentWidthPx,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            appleSpring(response = 0.28f, damping = 1.0f)
        },
        label = "appleSegmentedThumbOffset",
    )

    val trackColor = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        Color(0xFF767680).copy(alpha = 0.12f)
    }
    val thumbColor = if (appleColors.isDark) {
        Color(0xFF636366)
    } else {
        Color.White
    }

    Box(
        modifier = modifier
            .clip(AppleShapes.Capsule)
            .background(color = trackColor, shape = AppleShapes.Capsule)
            .then(
                if (accessibility.increaseContrast) {
                    Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                } else {
                    Modifier
                },
            )
            .padding(3.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .onSizeChanged { trackWidthPx = it.width },
        ) {
            if (trackWidthPx > 0) {
                Box(
                    modifier = Modifier
                        .offset { IntOffset(thumbOffsetPx.roundToInt(), 0) }
                        .width(with(density) { segmentWidthPx.toDp() })
                        .fillMaxHeight()
                        .then(
                            if (!appleColors.isDark) {
                                Modifier.shadow(elevation = 2.dp, shape = AppleShapes.Capsule, clip = false)
                            } else {
                                Modifier
                            },
                        )
                        .background(color = thumbColor, shape = AppleShapes.Capsule),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEachIndexed { index, label ->
                    val isSelected = index == safeSelectedIndex
                    val badgeCount = badgeCounts.getOrNull(index)
                    val interactionSource = remember { MutableInteractionSource() }
                    val contentColor by animateColorAsState(
                        targetValue = if (isSelected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = tween(durationMillis = 150),
                        label = "segmentContentColor",
                    )

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 32.dp)
                            .clip(AppleShapes.Capsule)
                            .applePressable(
                                pressedScale = 0.96f,
                                interactionSource = interactionSource,
                            )
                            .selectable(
                                selected = isSelected,
                                onClick = {
                                    if (index != safeSelectedIndex) {
                                        haptics.segmentTick()
                                        onSelect(index)
                                    }
                                },
                                role = Role.Tab,
                                interactionSource = interactionSource,
                                indication = null,
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            color = contentColor,
                            style = AppleTypography.subheadline.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (badgeCount != null) {
                            Text(
                                text = badgeCount.toString(),
                                color = contentColor.copy(alpha = 0.78f),
                                style = AppleTypography.caption2.tabular(),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppleScrollablePillTabs(
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    badgeCounts: List<Int?> = emptyList(),
) {
    if (items.isEmpty()) return

    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()
    val scrollState = rememberScrollState()
    val safeSelectedIndex = selectedIndex.coerceIn(0, items.lastIndex)
    val itemBounds = remember { mutableStateMapOf<Int, Pair<Int, Int>>() }
    var containerWidthPx by remember { mutableIntStateOf(0) }

    LaunchedEffect(safeSelectedIndex, containerWidthPx) {
        val bounds = itemBounds[safeSelectedIndex] ?: return@LaunchedEffect
        if (containerWidthPx <= 0) return@LaunchedEffect
        val (left, width) = bounds
        val targetScroll = (left - (containerWidthPx - width) / 2).coerceIn(0, scrollState.maxValue)
        if (reduceMotion) {
            scrollState.scrollTo(targetScroll)
        } else {
            scrollState.animateScrollTo(
                value = targetScroll,
                animationSpec = appleSpring(response = 0.35f, damping = 1.0f),
            )
        }
    }

    val inactiveColor = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        Color(0xFF767680).copy(alpha = 0.12f)
    }

    Row(
        modifier = modifier
            .onSizeChanged { containerWidthPx = it.width }
            .horizontalScroll(scrollState)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEachIndexed { index, label ->
            val isSelected = index == safeSelectedIndex
            val badgeCount = badgeCounts.getOrNull(index)
            val interactionSource = remember { MutableInteractionSource() }

            val pillBackground by animateColorAsState(
                targetValue = if (isSelected) appleColors.accent else inactiveColor,
                animationSpec = if (reduceMotion) {
                    tween(durationMillis = AppleMotion.ReducedMotionFadeDurationMs)
                } else {
                    appleSpring(response = 0.25f, damping = 1.0f)
                },
                label = "pillTabBackground",
            )
            val pillContentColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                animationSpec = tween(durationMillis = 150),
                label = "pillTabContent",
            )

            Row(
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        itemBounds[index] = coordinates.positionInParent().x.roundToInt() to coordinates.size.width
                    }
                    .defaultMinSize(minHeight = 36.dp)
                    .clip(AppleShapes.Capsule)
                    .applePressable(
                        pressedScale = 0.95f,
                        interactionSource = interactionSource,
                    )
                    .background(color = pillBackground, shape = AppleShapes.Capsule)
                    .then(
                        if (accessibility.increaseContrast && !isSelected) {
                            Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                        } else {
                            Modifier
                        },
                    )
                    .selectable(
                        selected = isSelected,
                        onClick = {
                            if (index != safeSelectedIndex) {
                                haptics.segmentTick()
                                onSelect(index)
                            }
                        },
                        role = Role.Tab,
                        interactionSource = interactionSource,
                        indication = null,
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    color = pillContentColor,
                    style = AppleTypography.subheadline.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (badgeCount != null) {
                    Text(
                        text = badgeCount.toString(),
                        color = pillContentColor.copy(alpha = if (isSelected) 0.9f else 0.7f),
                        style = AppleTypography.caption2.tabular(),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun AppleSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val reduceMotion = accessibility.reduceMotion
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(interactionSource, enabled) {
        if (!enabled) {
            isPressed = false
            return@LaunchedEffect
        }
        interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is PressInteraction.Press -> isPressed = true
                is PressInteraction.Release, is PressInteraction.Cancel -> isPressed = false
            }
        }
    }

    val trackColor = animateColorAsState(
        targetValue = if (checked) {
            appleColors.accent
        } else if (appleColors.isDark) {
            Color(0xFF39393D)
        } else {
            Color(0xFFE9E9EA)
        },
        animationSpec = tween(durationMillis = 150),
        label = "appleSwitchTrack",
    )

    val targetThumbWidth = if (isPressed && enabled && !reduceMotion) 32.dp else 27.dp
    val thumbWidth = animateDpAsState(
        targetValue = targetThumbWidth,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.22f, damping = 1.0f),
        label = "appleSwitchThumbWidth",
    )

    val thumbOffsetX = animateDpAsState(
        targetValue = if (checked) 51.dp - 2.dp - targetThumbWidth else 2.dp,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.25f, damping = 0.85f),
        label = "appleSwitchThumbOffset",
    )

    val interactiveModifier = if (onCheckedChange != null) {
        Modifier
            .minimumInteractiveComponentSize()
            .toggleable(
                value = checked,
                onValueChange = { newValue ->
                    if (newValue) haptics.toggleOn() else haptics.toggleOff()
                    onCheckedChange(newValue)
                },
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
            )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .alpha(if (enabled) 1f else 0.38f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 51.dp, height = 31.dp)
                .clip(AppleShapes.Capsule)
                .drawBehind {
                    drawRect(color = trackColor.value)
                }
                .then(
                    if (accessibility.increaseContrast && !checked) {
                        Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                    } else {
                        Modifier
                    },
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val widthPx = thumbWidth.value.toPx()
                        val heightPx = 27.dp.toPx()
                        val xPx = thumbOffsetX.value.toPx()
                        val yPx = (size.height - heightPx) / 2f
                        val radius = CornerRadius(heightPx / 2f, heightPx / 2f)
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.14f),
                            topLeft = Offset(x = xPx, y = yPx + 1.5.dp.toPx()),
                            size = Size(width = widthPx, height = heightPx),
                            cornerRadius = radius,
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(x = xPx, y = yPx),
                            size = Size(width = widthPx, height = heightPx),
                            cornerRadius = radius,
                        )
                    },
            )
        }
    }
}

@Composable
fun AppleGrabberHandle(
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val alpha = if (accessibility.increaseContrast) 0.55f else 0.28f
    val color = if (appleColors.isDark) {
        Color.White.copy(alpha = alpha)
    } else {
        Color(0xFF3C3C43).copy(alpha = alpha)
    }

    Box(
        modifier = modifier
            .size(width = 36.dp, height = 5.dp)
            .clip(AppleShapes.Capsule)
            .background(color = color, shape = AppleShapes.Capsule),
    )
}

@Composable
fun AppleGroupedCard(
    modifier: Modifier = Modifier,
    shape: Shape = AppleShapes.Medium,
    containerColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val resolvedColor = containerColor ?: appleColors.secondaryGroupedBackground

    Column(
        modifier = modifier
            .clip(shape)
            .background(color = resolvedColor, shape = shape)
            .then(
                if (accessibility.increaseContrast) {
                    Modifier.border(1.dp, appleColors.separator.copy(alpha = 0.85f), shape)
                } else {
                    Modifier
                },
            ),
        content = content,
    )
}

@Composable
fun AppleInsetDivider(
    modifier: Modifier = Modifier,
    startIndent: Dp = 16.dp,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val thickness = if (accessibility.increaseContrast) 1.dp else 0.5.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startIndent)
            .height(thickness)
            .background(color = appleColors.separator),
    )
}

@Composable
fun AppleIconBadge(
    icon: ImageVector,
    containerColor: Color,
    modifier: Modifier = Modifier,
    iconTint: Color = Color.White,
    size: Dp = 28.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(color = containerColor, shape = RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(size * 0.62f),
        )
    }
}

@Composable
fun AppleActivitySpinner(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    color: Color = LocalContentColor.current,
) {
    AppleActivitySpinner(
        modifier = modifier,
        progressProvider = { progress },
        color = color,
    )
}

@Composable
fun AppleActivitySpinner(
    modifier: Modifier = Modifier,
    progressProvider: () -> Float?,
    color: Color = LocalContentColor.current,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    val isIndeterminate by remember(progressProvider) {
        derivedStateOf { progressProvider() == null }
    }
    val animation = if (isIndeterminate) {
        rememberInfiniteTransition(label = "appleSpinner").animateFloat(
            initialValue = if (reduceMotion) 0.35f else 0f,
            targetValue = if (reduceMotion) 0.85f else 12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = if (reduceMotion) RepeatMode.Reverse else RepeatMode.Restart,
            ),
            label = "appleSpinnerPhase",
        )
    } else {
        null
    }
    // Observe discrete ticks during drawing so loading covers don't recompose every frame.
    val phase = remember(animation, reduceMotion) {
        derivedStateOf {
            val value = animation?.value ?: 0f
            if (reduceMotion) value else value.toInt().toFloat()
        }
    }

    val semanticsModifier = if (!isIndeterminate) {
        Modifier.semantics {
            val clamped = progressProvider()?.coerceIn(0f, 1f) ?: 0f
            progressBarRangeInfo = ProgressBarRangeInfo(current = clamped, range = 0f..1f)
        }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
            .then(semanticsModifier),
    ) {
        val tickCount = 12
        val radius = size.minDimension / 2f
        val innerRadius = radius * 0.46f
        val outerRadius = radius * 0.90f
        val strokeWidth = (size.minDimension * 0.105f).coerceAtLeast(1.5f)
        val center = Offset(size.width / 2f, size.height / 2f)

        val progress = progressProvider()?.coerceIn(0f, 1f)
        val litTicks = progress?.times(tickCount)
        val activeIndex = if (litTicks == null) phase.value.toInt() % tickCount else 0

        for (i in 0 until tickCount) {
            val tickAlpha = when {
                litTicks != null -> (litTicks - i).coerceIn(0f, 1f) * 0.90f

                reduceMotion -> phase.value

                else -> {
                    val delta = (activeIndex - i + tickCount) % tickCount
                    (1f - delta / 11f) * 0.77f + 0.18f
                }
            }
            if (tickAlpha <= 0.01f) continue

            val angleRad = (-90.0 + i * 30.0) * (PI / 180.0)
            val cosA = cos(angleRad).toFloat()
            val sinA = sin(angleRad).toFloat()

            drawLine(
                color = color.copy(alpha = color.alpha * tickAlpha),
                start = Offset(center.x + innerRadius * cosA, center.y + innerRadius * sinA),
                end = Offset(center.x + outerRadius * cosA, center.y + outerRadius * sinA),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
fun AppleGlassIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    size: Dp = 40.dp,
    hazeState: AppleHazeState? = null,
    smoked: Boolean = false,
    content: @Composable () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor = if (smoked) {
        Color.White
    } else {
        MaterialTheme.colorScheme.onSurface
    }.let { if (enabled) it else it.copy(alpha = 0.38f) }

    val glassModifier = if (smoked) {
        Modifier.appleSmokedGlass(shape = AppleShapes.Capsule)
    } else {
        Modifier.appleGlass(
            tier = AppleGlassTier.Capsule,
            shape = AppleShapes.Capsule,
            hazeState = hazeState,
        )
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .applePressable(
                    pressedScale = 0.92f,
                    enabled = enabled,
                    interactionSource = interactionSource,
                )
                .then(glassModifier),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

@Composable
fun ApplePillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val resolvedContainer = containerColor ?: appleColors.accent
    val resolvedContent = contentColor ?: MaterialTheme.colorScheme.onPrimary
    val effectiveContainer = if (enabled) resolvedContainer else resolvedContainer.copy(alpha = 0.38f)
    val effectiveContent = if (enabled) resolvedContent else resolvedContent.copy(alpha = 0.60f)

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 44.dp)
            .applePressable(
                pressedScale = 0.96f,
                enabled = enabled,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Capsule)
            .background(color = effectiveContainer, shape = AppleShapes.Capsule)
            .then(
                if (accessibility.increaseContrast) {
                    Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                } else {
                    Modifier
                },
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides effectiveContent,
            LocalTextStyle provides AppleTypography.headline,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )
        }
    }
}
