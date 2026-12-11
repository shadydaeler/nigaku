package eu.kanade.presentation.entries.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Input
import androidx.compose.material.icons.automirrored.outlined.LabelOff
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Cast
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.NewLabel
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.EntryDownloadDropdownMenu
import eu.kanade.presentation.entries.DownloadAction
import eu.kanade.tachiyomi.R
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.Label
import mihon.icons.materialsymbols.rounded.BookmarkAdd
import mihon.icons.materialsymbols.rounded.BookmarkRemove
import mihon.icons.materialsymbols.rounded.Delete
import mihon.icons.materialsymbols.rounded.DoneAll
import mihon.icons.materialsymbols.rounded.Download
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.RemoveDone
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.time.Duration.Companion.seconds

@Composable
fun EntryBottomActionMenu(
    visible: Boolean,
    isManga: Boolean,
    modifier: Modifier = Modifier,
    onBookmarkClicked: (() -> Unit)? = null,
    onRemoveBookmarkClicked: (() -> Unit)? = null,
    onFillermarkClicked: (() -> Unit)? = null,
    onRemoveFillermarkClicked: (() -> Unit)? = null,
    onMarkAsViewedClicked: (() -> Unit)? = null,
    onMarkAsUnviewedClicked: (() -> Unit)? = null,
    onMarkPreviousAsViewedClicked: (() -> Unit)? = null,
    onDownloadClicked: (() -> Unit)? = null,
    onDeleteClicked: (() -> Unit)? = null,
    onExternalClicked: (() -> Unit)? = null,
    onInternalClicked: (() -> Unit)? = null,
    onSetDateClicked: (() -> Unit)? = null,
    onCastClicked: (() -> Unit)? = null,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) {
            fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            slideInVertically(
                animationSpec = appleSpring<IntOffset>(response = 0.32f, damping = 0.85f),
                initialOffsetY = { it },
            ) + fadeIn(tween(150))
        },
        exit = if (reduceMotion) {
            fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            slideOutVertically(
                animationSpec = appleSpring<IntOffset>(response = 0.28f, damping = 1.0f),
                targetOffsetY = { it },
            ) + fadeOut(tween(120))
        },
    ) {
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        val playerPreferences = remember(context) { context.appGraph.playerPreferences }
        val appleColors = LocalAppleColors.current
        val haptics = currentAppleHaptics()

        Box(
            modifier = modifier
                .padding(
                    WindowInsets.navigationBars
                        .only(WindowInsetsSides.Bottom)
                        .asPaddingValues(),
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            val haptic = LocalHapticFeedback.current
            val confirm = remember { List(13) { false }.toMutableStateList() }
            var resetJob by remember { mutableStateOf<Job?>(null) }
            val onLongClickItem: (Int) -> Unit = { toConfirmIndex ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                haptics.confirm()
                confirm.indices.forEach { i -> confirm[i] = i == toConfirmIndex }
                resetJob?.cancel()
                resetJob = scope.launch {
                    delay(1.seconds)
                    if (isActive) confirm[toConfirmIndex] = false
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .appleGlass(
                        tier = AppleGlassTier.Bar,
                        shape = AppleShapes.Large,
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBookmarkClicked != null) {
                    val bookmark = if (isManga) MR.strings.action_bookmark else AYMR.strings.action_bookmark_episode
                    Button(
                        title = stringResource(bookmark),
                        icon = MaterialSymbols.Rounded.BookmarkAdd,
                        toConfirm = confirm[0],
                        onLongClick = { onLongClickItem(0) },
                        onClick = onBookmarkClicked,
                    )
                }
                if (onRemoveBookmarkClicked != null) {
                    val removeBookmark = if (isManga) {
                        MR.strings.action_remove_bookmark
                    } else {
                        AYMR.strings.action_remove_bookmark_episode
                    }
                    Button(
                        title = stringResource(removeBookmark),
                        icon = MaterialSymbols.Rounded.BookmarkRemove,
                        toConfirm = confirm[1],
                        onLongClick = { onLongClickItem(1) },
                        onClick = onRemoveBookmarkClicked,
                    )
                }
                if (onFillermarkClicked != null) {
                    Button(
                        title = stringResource(AYMR.strings.action_fillermark_episode),
                        icon = Icons.Outlined.NewLabel,
                        toConfirm = confirm[2],
                        onLongClick = { onLongClickItem(2) },
                        onClick = onFillermarkClicked,
                    )
                }
                if (onRemoveFillermarkClicked != null) {
                    Button(
                        title = stringResource(AYMR.strings.action_remove_fillermark_episode),
                        icon = Icons.AutoMirrored.Outlined.LabelOff,
                        toConfirm = confirm[3],
                        onLongClick = { onLongClickItem(3) },
                        onClick = onRemoveFillermarkClicked,
                    )
                }
                if (onMarkAsViewedClicked != null) {
                    val viewed = if (isManga) MR.strings.action_mark_as_read else AYMR.strings.action_mark_as_seen
                    Button(
                        title = stringResource(viewed),
                        icon = MaterialSymbols.Rounded.DoneAll,
                        toConfirm = confirm[4],
                        onLongClick = { onLongClickItem(4) },
                        onClick = onMarkAsViewedClicked,
                    )
                }
                if (onMarkAsUnviewedClicked != null) {
                    val unviewed = if (isManga) MR.strings.action_mark_as_unread else AYMR.strings.action_mark_as_unseen
                    Button(
                        title = stringResource(unviewed),
                        icon = MaterialSymbols.Rounded.RemoveDone,
                        toConfirm = confirm[5],
                        onLongClick = { onLongClickItem(5) },
                        onClick = onMarkAsUnviewedClicked,
                    )
                }
                if (onMarkPreviousAsViewedClicked != null) {
                    val previousUnviewed = if (isManga) {
                        MR.strings.action_mark_previous_as_read
                    } else {
                        AYMR.strings.action_mark_previous_as_seen
                    }
                    Button(
                        title = stringResource(previousUnviewed),
                        icon = ImageVector.vectorResource(R.drawable.ic_done_prev_24dp),
                        toConfirm = confirm[6],
                        onLongClick = { onLongClickItem(6) },
                        onClick = onMarkPreviousAsViewedClicked,
                    )
                }
                if (onDownloadClicked != null) {
                    Button(
                        title = stringResource(MR.strings.action_download),
                        icon = MaterialSymbols.Rounded.Download,
                        toConfirm = confirm[7],
                        onLongClick = { onLongClickItem(7) },
                        onClick = onDownloadClicked,
                    )
                }
                if (onDeleteClicked != null) {
                    Button(
                        title = stringResource(MR.strings.action_delete),
                        icon = MaterialSymbols.Rounded.Delete,
                        toConfirm = confirm[8],
                        isDestructive = true,
                        onLongClick = { onLongClickItem(8) },
                        onClick = onDeleteClicked,
                    )
                }
                if (onSetDateClicked != null) {
                    Button(
                        title = stringResource(TLMR.strings.action_set_date),
                        icon = Icons.Outlined.EditCalendar,
                        toConfirm = confirm[9],
                        onLongClick = { onLongClickItem(9) },
                        onClick = onSetDateClicked,
                    )
                }
                if (!isManga && onExternalClicked != null && !playerPreferences.alwaysUseExternalPlayer().get()) {
                    Button(
                        title = stringResource(AYMR.strings.action_play_externally),
                        icon = Icons.AutoMirrored.Outlined.OpenInNew,
                        toConfirm = confirm[10],
                        onLongClick = { onLongClickItem(10) },
                        onClick = onExternalClicked,
                    )
                }
                if (!isManga && onInternalClicked != null && playerPreferences.alwaysUseExternalPlayer().get()) {
                    Button(
                        title = stringResource(AYMR.strings.action_play_internally),
                        icon = Icons.AutoMirrored.Outlined.Input,
                        toConfirm = confirm[11],
                        onLongClick = { onLongClickItem(11) },
                        onClick = onInternalClicked,
                    )
                }
                if (!isManga && onCastClicked != null) {
                    Button(
                        title = stringResource(TLMR.strings.action_cast),
                        icon = Icons.Outlined.Cast,
                        toConfirm = confirm[12],
                        onLongClick = { onLongClickItem(12) },
                        onClick = onCastClicked,
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.Button(
    title: String,
    icon: ImageVector,
    toConfirm: Boolean,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
    isDestructive: Boolean = false,
    content: (@Composable () -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val interactionSource = remember { MutableInteractionSource() }

    val animatedWeight by animateFloatAsState(
        targetValue = if (toConfirm) 2f else 1f,
        animationSpec = if (reduceMotion) snap() else appleSpring(response = 0.28f, damping = 0.90f),
        label = "bottomMenuActionWeight",
    )
    val contentTint = when {
        isDestructive -> appleColors.destructive
        toConfirm -> appleColors.accent
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .weight(animatedWeight)
            .clip(AppleShapes.Medium)
            .applePressable(
                pressedScale = 0.92f,
                interactionSource = interactionSource,
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onLongClick = onLongClick,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentTint) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentTint,
            )
            AnimatedVisibility(
                visible = toConfirm,
                enter = if (reduceMotion) {
                    fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    expandVertically(expandFrom = Alignment.Top) + fadeIn(tween(140))
                },
                exit = if (reduceMotion) {
                    fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                } else {
                    shrinkVertically(shrinkTowards = Alignment.Top) + fadeOut(tween(120))
                },
            ) {
                Text(
                    text = title,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    style = AppleTypography.caption2.copy(fontWeight = FontWeight.SemiBold),
                    color = contentTint,
                )
            }
            content?.invoke()
        }
    }
}

@Composable
fun LibraryBottomActionMenu(
    visible: Boolean,
    onChangeCategoryClicked: () -> Unit,
    onMarkAsViewedClicked: () -> Unit,
    onMarkAsUnviewedClicked: () -> Unit,
    onDownloadClicked: ((DownloadAction) -> Unit)?,
    onDeleteClicked: () -> Unit,
    onMigrateClicked: (() -> Unit)? = null,
    // SY -->
    onClickResetInfo: (() -> Unit)?,
    // SY <--
    isManga: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    AnimatedVisibility(
        visible = visible,
        enter = if (reduceMotion) {
            fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            slideInVertically(
                animationSpec = appleSpring<IntOffset>(response = 0.32f, damping = 0.85f),
                initialOffsetY = { it },
            ) + fadeIn(tween(180))
        },
        exit = if (reduceMotion) {
            fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
        } else {
            slideOutVertically(
                animationSpec = appleSpring<IntOffset>(response = 0.28f, damping = 1.0f),
                targetOffsetY = { it },
            ) + fadeOut(tween(120))
        },
    ) {
        val scope = rememberCoroutineScope()
        val haptics = currentAppleHaptics()
        val appleColors = LocalAppleColors.current

        Box(
            modifier = modifier
                .padding(
                    WindowInsets.navigationBars
                        .only(WindowInsetsSides.Bottom)
                        .asPaddingValues(),
                )
                .padding(horizontal = 16.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            val haptic = LocalHapticFeedback.current
            val confirm = remember { mutableStateListOf(false, false, false, false, false, false, false) }
            var resetJob by remember { mutableStateOf<Job?>(null) }
            val onLongClickItem: (Int) -> Unit = { toConfirmIndex ->
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                haptics.confirm()
                confirm.indices.forEach { i -> confirm[i] = i == toConfirmIndex }
                resetJob?.cancel()
                resetJob = scope.launch {
                    delay(1.seconds)
                    if (isActive) confirm[toConfirmIndex] = false
                }
            }
            val showOverflow = true
            var overflowExpanded by remember { mutableStateOf(false) }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .appleGlass(
                        tier = AppleGlassTier.Bar,
                        shape = AppleShapes.Large,
                    )
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    title = stringResource(MR.strings.action_move_category),
                    icon = MaterialSymbols.AutoMirroredRounded.Label,
                    toConfirm = confirm[0],
                    onLongClick = { onLongClickItem(0) },
                    onClick = onChangeCategoryClicked,
                )
                val viewed = if (isManga) MR.strings.action_mark_as_read else AYMR.strings.action_mark_as_seen
                Button(
                    title = stringResource(viewed),
                    icon = MaterialSymbols.Rounded.DoneAll,
                    toConfirm = confirm[1],
                    onLongClick = { onLongClickItem(1) },
                    onClick = onMarkAsViewedClicked,
                )
                val unviewed = if (isManga) MR.strings.action_mark_as_unread else AYMR.strings.action_mark_as_unseen
                Button(
                    title = stringResource(unviewed),
                    icon = MaterialSymbols.Rounded.RemoveDone,
                    toConfirm = confirm[2],
                    onLongClick = { onLongClickItem(2) },
                    onClick = onMarkAsUnviewedClicked,
                )
                if (onDownloadClicked != null) {
                    var downloadExpanded by remember { mutableStateOf(false) }
                    Button(
                        title = stringResource(MR.strings.action_download),
                        icon = MaterialSymbols.Rounded.Download,
                        toConfirm = confirm[3],
                        onLongClick = { onLongClickItem(3) },
                        onClick = { downloadExpanded = !downloadExpanded },
                    ) {
                        EntryDownloadDropdownMenu(
                            expanded = downloadExpanded,
                            onDismissRequest = { downloadExpanded = false },
                            onDownloadClicked = onDownloadClicked,
                            isManga = isManga,
                        )
                    }
                }
                if (showOverflow) {
                    Button(
                        title = stringResource(MR.strings.label_more),
                        icon = MaterialSymbols.Rounded.MoreVert,
                        toConfirm = false,
                        onLongClick = {},
                        onClick = { overflowExpanded = !overflowExpanded },
                    ) {
                        DropdownMenu(
                            expanded = overflowExpanded,
                            onDismissRequest = { overflowExpanded = false },
                        ) {
                            if (onMigrateClicked != null) {
                                val migrateInteraction = remember { MutableInteractionSource() }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(MR.strings.action_migrate),
                                            style = AppleTypography.callout,
                                        )
                                    },
                                    onClick = {
                                        haptics.lightImpact()
                                        onMigrateClicked()
                                        overflowExpanded = false
                                    },
                                    interactionSource = migrateInteraction,
                                    modifier = Modifier.applePressable(
                                        pressedScale = 0.97f,
                                        interactionSource = migrateInteraction,
                                    ),
                                )
                            }
                            val deleteInteraction = remember { MutableInteractionSource() }
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(MR.strings.action_delete),
                                        style = AppleTypography.callout,
                                        color = appleColors.destructive,
                                    )
                                },
                                onClick = {
                                    haptics.lightImpact()
                                    onDeleteClicked()
                                    overflowExpanded = false
                                },
                                interactionSource = deleteInteraction,
                                modifier = Modifier.applePressable(
                                    pressedScale = 0.97f,
                                    interactionSource = deleteInteraction,
                                ),
                            )
                            // SY -->
                            if (onClickResetInfo != null) {
                                val resetInteraction = remember { MutableInteractionSource() }
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = stringResource(TLMR.strings.reset_info),
                                            style = AppleTypography.callout,
                                        )
                                    },
                                    onClick = {
                                        haptics.lightImpact()
                                        onClickResetInfo()
                                        overflowExpanded = false
                                    },
                                    interactionSource = resetInteraction,
                                    modifier = Modifier.applePressable(
                                        pressedScale = 0.97f,
                                        interactionSource = resetInteraction,
                                    ),
                                )
                            }
                            // SY <--
                        }
                    }
                }
            }
        }
    }
}
