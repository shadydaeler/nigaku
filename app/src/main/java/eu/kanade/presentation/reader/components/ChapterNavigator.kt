package eu.kanade.presentation.reader.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalSlider
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.theme.TachiyomiPreviewTheme
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.SkipNext
import mihon.icons.materialsymbols.rounded.SkipPrevious
import mihon.presentation.core.util.isTabletUi
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.roundToInt

enum class ChapterNavigatorType {
    HORIZONTAL_LTR,
    HORIZONTAL_RTL,
    VERTICAL_LEFT,
    VERTICAL_RIGHT,
    ;

    fun isHorizontal() = this in setOf(HORIZONTAL_LTR, HORIZONTAL_RTL)
}

@Composable
@Suppress("LongMethod")
fun ChapterNavigator(
    type: ChapterNavigatorType,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    // SY -->
    currentPageText: String,
    // SY <--
    totalPages: Int,
    onPageIndexChange: (Int) -> Unit,
    onPageIndexChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = currentAppleHaptics()

    val state = if (totalPages > 1) {
        key(totalPages) {
            rememberSliderState(
                value = currentPage.toFloat(),
                steps = totalPages - 2,
                trackRange = 1f..totalPages.toFloat(),
            )
        }
            .also {
                it.value = currentPage.toFloat()
            }
    } else {
        null
    }

    val interactionSource = remember { MutableInteractionSource() }
    val sliderDragged by interactionSource.collectIsDraggedAsState()
    LaunchedEffect(currentPage) {
        if (sliderDragged) {
            haptics.segmentTick()
        }
    }

    val isTabletUi = isTabletUi()
    val mainAxisPadding = if (isTabletUi) 24.dp else 12.dp

    val backgroundColor = MaterialTheme.colorScheme
        .surfaceColorAtElevation(3.dp)
        .copy(alpha = if (isSystemInDarkTheme()) 0.9f else 0.95f)
    val buttonColor = IconButtonDefaults.filledIconButtonColors(
        containerColor = backgroundColor,
        disabledContainerColor = backgroundColor,
    )

    val onPageChange: (Int) -> Unit = { onPageIndexChange(it - 1) }

    if (type.isHorizontal()) {
        HorizontalChapterNavigator(
            isRtl = type == ChapterNavigatorType.HORIZONTAL_RTL,
            state = state,
            onNextChapter = onNextChapter,
            enabledNext = enabledNext,
            onPreviousChapter = onPreviousChapter,
            enabledPrevious = enabledPrevious,
            currentPage = currentPage,
            currentPageText = currentPageText,
            totalPages = totalPages,
            onPageChange = onPageChange,
            onPageChangeFinished = onPageIndexChangeFinished,
            interactionSource = interactionSource,
            mainAxisPadding = mainAxisPadding,
            backgroundColor = backgroundColor,
            buttonColor = buttonColor,
            modifier = modifier,
            sliderDragged = sliderDragged,
        )
    } else {
        VerticalChapterNavigator(
            state = state,
            onNextChapter = onNextChapter,
            enabledNext = enabledNext,
            onPreviousChapter = onPreviousChapter,
            enabledPrevious = enabledPrevious,
            currentPage = currentPage,
            currentPageText = currentPageText,
            totalPages = totalPages,
            onPageChange = onPageChange,
            onPageChangeFinished = onPageIndexChangeFinished,
            interactionSource = interactionSource,
            mainAxisPadding = mainAxisPadding,
            backgroundColor = backgroundColor,
            buttonColor = buttonColor,
            modifier = modifier,
            sliderDragged = sliderDragged,
        )
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun HorizontalChapterNavigator(
    isRtl: Boolean,
    state: SliderState?,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    currentPageText: String,
    totalPages: Int,
    onPageChange: (Int) -> Unit,
    onPageChangeFinished: () -> Unit,
    interactionSource: MutableInteractionSource,
    mainAxisPadding: Dp,
    backgroundColor: Color,
    buttonColor: IconButtonColors,
    modifier: Modifier = Modifier,
    sliderDragged: Boolean = false,
) {
    val layoutDirection = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    // We explicitly handle direction based on the reader viewer rather than the system direction
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = mainAxisPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AnimatedVisibility(
                visible = sliderDragged && state != null && totalPages > 0,
                enter = if (reduceMotion) {
                    fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    fadeIn(appleSpring(0.24f, 1.0f)) + scaleIn(
                        animationSpec = appleSpring(0.24f, 0.90f),
                        initialScale = 0.90f,
                    )
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    fadeOut(tween(120)) + scaleOut(
                        animationSpec = tween(120),
                        targetScale = 0.92f,
                    )
                },
            ) {
                ScrubbingPageBubble(
                    currentPageText = currentPageText,
                    totalPages = totalPages,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ChapterJumpPillButton(
                    enabled = if (isRtl) enabledNext else enabledPrevious,
                    onClick = if (isRtl) onNextChapter else onPreviousChapter,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.SkipPrevious,
                        contentDescription = stringResource(
                            if (isRtl) MR.strings.action_next_chapter else MR.strings.action_previous_chapter,
                        ),
                    )
                }

                if (state != null) {
                    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .appleGlass(
                                    tier = AppleGlassTier.Capsule,
                                    shape = AppleShapes.Capsule,
                                )
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // SY -->
                            Box(contentAlignment = Alignment.CenterEnd) {
                                Text(
                                    text = currentPageText,
                                    style = AppleTypography.caption1.tabular(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                // SY <--
                                // Taking up full length so the slider doesn't shift when 'currentPage' length changes
                                Text(
                                    text = totalPages.toString(),
                                    style = AppleTypography.caption1.tabular(),
                                    color = Color.Transparent,
                                )
                            }

                            Slider(
                                state = state,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                onValueChange = { onPageChange(it.roundToInt()) },
                                onValueChangeFinished = onPageChangeFinished,
                                interactionSource = interactionSource,
                            )

                            Text(
                                text = totalPages.toString(),
                                style = AppleTypography.caption1.tabular(),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    Spacer(Modifier.weight(1f))
                }

                ChapterJumpPillButton(
                    enabled = if (isRtl) enabledPrevious else enabledNext,
                    onClick = if (isRtl) onPreviousChapter else onNextChapter,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.SkipNext,
                        contentDescription = stringResource(
                            if (isRtl) MR.strings.action_previous_chapter else MR.strings.action_next_chapter,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
@Suppress("UNUSED_PARAMETER")
fun VerticalChapterNavigator(
    state: SliderState?,
    onNextChapter: () -> Unit,
    enabledNext: Boolean,
    onPreviousChapter: () -> Unit,
    enabledPrevious: Boolean,
    currentPage: Int,
    currentPageText: String,
    totalPages: Int,
    onPageChange: (Int) -> Unit,
    onPageChangeFinished: () -> Unit,
    interactionSource: MutableInteractionSource,
    mainAxisPadding: Dp,
    backgroundColor: Color,
    buttonColor: IconButtonColors,
    modifier: Modifier = Modifier,
    sliderDragged: Boolean = false,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    Row(
        modifier = modifier
            .fillMaxHeight()
            .padding(vertical = mainAxisPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ChapterJumpPillButton(
                enabled = enabledPrevious,
                onClick = onPreviousChapter,
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.SkipPrevious,
                    contentDescription = stringResource(MR.strings.action_previous_chapter),
                    modifier = Modifier.rotate(90f),
                )
            }

            if (state != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(min = 48.dp)
                        .appleGlass(
                            tier = AppleGlassTier.Capsule,
                            shape = AppleShapes.Capsule,
                        )
                        .padding(vertical = 14.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = currentPageText,
                        style = AppleTypography.caption1.tabular(),
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    VerticalSlider(
                        state = state,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 8.dp),
                        onValueChange = { onPageChange(it.roundToInt()) },
                        onValueChangeFinished = onPageChangeFinished,
                        interactionSource = interactionSource,
                    )

                    Text(
                        text = totalPages.toString(),
                        style = AppleTypography.caption1.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Spacer(Modifier.weight(1f))
            }

            ChapterJumpPillButton(
                enabled = enabledNext,
                onClick = onNextChapter,
            ) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.SkipNext,
                    contentDescription = stringResource(MR.strings.action_next_chapter),
                    modifier = Modifier.rotate(90f),
                )
            }
        }

        AnimatedVisibility(
            visible = sliderDragged && state != null && totalPages > 0,
            enter = if (reduceMotion) {
                fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
            } else {
                fadeIn(appleSpring(0.24f, 1.0f))
            },
            exit = fadeOut(tween(120)),
        ) {
            ScrubbingPageBubble(
                currentPageText = currentPageText,
                totalPages = totalPages,
            )
        }
    }
}

@Composable
private fun ScrubbingPageBubble(
    currentPageText: String,
    totalPages: Int,
) {
    Box(
        modifier = Modifier
            .appleSmokedGlass(shape = AppleShapes.Capsule)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(MR.strings.page_format, "$currentPageText / $totalPages"),
            style = AppleTypography.caption1.tabular(),
            color = Color.White,
            maxLines = 1,
        )
    }
}

@Composable
private fun ChapterJumpPillButton(
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor = MaterialTheme.colorScheme.onSurface.let {
        if (enabled) it else it.copy(alpha = 0.38f)
    }

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 44.dp)
            .size(44.dp)
            .applePressable(
                pressedScale = 0.90f,
                enabled = enabled,
                interactionSource = interactionSource,
            )
            .appleGlass(
                tier = AppleGlassTier.Capsule,
                shape = AppleShapes.Capsule,
            )
            .clip(AppleShapes.Capsule)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptics.segmentTick()
                    onClick()
                },
            )
            .alpha(if (enabled) 1f else 0.6f),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}

@Preview
@Composable
private fun ChapterNavigatorPreview() {
    var currentPage by remember { mutableIntStateOf(1) }
    TachiyomiPreviewTheme {
        ChapterNavigator(
            type = ChapterNavigatorType.VERTICAL_RIGHT,
            onNextChapter = {},
            enabledNext = true,
            onPreviousChapter = {},
            enabledPrevious = true,
            currentPage = currentPage,
            currentPageText = currentPage.toString(),
            totalPages = 10,
            onPageIndexChange = { currentPage = (it + 1) },
            onPageIndexChangeFinished = {},
        )
    }
}
