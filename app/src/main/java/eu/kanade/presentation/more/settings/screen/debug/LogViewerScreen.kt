package eu.kanade.presentation.more.settings.screen.debug

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.icerock.moko.resources.StringResource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.components.AppBarTitle
import eu.kanade.presentation.components.SearchToolbar
import eu.kanade.tachiyomi.util.CrashLogUtil
import eu.kanade.tachiyomi.util.system.AppLogEntry
import eu.kanade.tachiyomi.util.system.AppLogTail
import eu.kanade.tachiyomi.util.system.FileLogcatLogger
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ArrowDownward
import mihon.icons.materialsymbols.rounded.ContentCopy
import mihon.icons.materialsymbols.rounded.DeleteSweep
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleMotion
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.util.plus
import kotlin.time.Duration.Companion.seconds

@Composable
fun LogViewerScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val viewModel = metroViewModel<LogViewerViewModel>()
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()

    val entries by viewModel.visibleEntries.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val query by viewModel.query.collectAsState()
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    val listState = rememberLazyListState()
    // Follow the newest entry until the user scrolls away from the bottom.
    var followTail by remember { mutableStateOf(true) }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .collect { scrolling -> if (!scrolling) followTail = !listState.canScrollForward }
    }
    LaunchedEffect(entries) {
        if (followTail && entries.isNotEmpty()) listState.scrollToItem(entries.lastIndex)
    }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            SearchToolbar(
                titleContent = { AppBarTitle(stringResource(TLMR.strings.pref_log_viewer)) },
                searchQuery = query,
                onChangeSearchQuery = viewModel::setQuery,
                navigateUp = navigator::pop,
                placeholderText = stringResource(MR.strings.action_search_hint),
                actions = {
                    AppBarActions(
                        listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_copy_to_clipboard),
                                icon = MaterialSymbols.Rounded.ContentCopy,
                                onClick = { context.copyToClipboard(LOG_CLIP_LABEL, entries.toClipText()) },
                            ),
                            AppBar.Action(
                                title = stringResource(MR.strings.action_share),
                                icon = MaterialSymbols.Rounded.Share,
                                onClick = viewModel::share,
                            ),
                            AppBar.OverflowAction(
                                title = stringResource(TLMR.strings.log_viewer_action_clear),
                                onClick = { showClearDialog = true },
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = contentPadding.calculateTopPadding()),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(LogViewerFilter.entries) { option ->
                        LogFilterPillChip(
                            label = stringResource(option.label),
                            selected = filter == option,
                            onClick = {
                                if (filter != option) {
                                    haptics.segmentTick()
                                    viewModel.setFilter(option)
                                }
                            },
                        )
                    }
                }
                if (entries.isEmpty()) {
                    EmptyScreen(stringRes = TLMR.strings.log_viewer_empty, modifier = Modifier.fillMaxSize())
                } else {
                    LogEntryList(
                        entries = entries,
                        listState = listState,
                        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 84.dp),
                    )
                }
            }

            // Floating translucent glass action pill (Copy / Share / Clear) + optional scroll-to-bottom button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .appleGlass(
                            tier = AppleGlassTier.Capsule,
                            shape = AppleShapes.Capsule,
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassActionPillItem(
                        icon = MaterialSymbols.Rounded.ContentCopy,
                        label = stringResource(MR.strings.action_copy_to_clipboard),
                        enabled = entries.isNotEmpty(),
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = {
                            haptics.contextClick()
                            context.copyToClipboard(LOG_CLIP_LABEL, entries.toClipText())
                        },
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(20.dp)
                            .background(appleColors.separator),
                    )
                    GlassActionPillItem(
                        icon = MaterialSymbols.Rounded.Share,
                        label = stringResource(MR.strings.action_share),
                        enabled = entries.isNotEmpty(),
                        tint = appleColors.accent,
                        onClick = {
                            haptics.lightImpact()
                            viewModel.share()
                        },
                    )
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(20.dp)
                            .background(appleColors.separator),
                    )
                    GlassActionPillItem(
                        icon = MaterialSymbols.Rounded.DeleteSweep,
                        label = stringResource(TLMR.strings.log_viewer_action_clear),
                        enabled = entries.isNotEmpty(),
                        tint = appleColors.destructive,
                        onClick = {
                            haptics.contextClick()
                            showClearDialog = true
                        },
                    )
                }

                AnimatedVisibility(
                    visible = !followTail && entries.isNotEmpty(),
                    enter = if (accessibility.reduceMotion) {
                        fadeIn(tween(AppleMotion.ReducedMotionFadeDurationMs))
                    } else {
                        fadeIn(tween(150)) + scaleIn(initialScale = 0.85f)
                    },
                    exit = if (accessibility.reduceMotion) {
                        fadeOut(tween(AppleMotion.ReducedMotionFadeDurationMs))
                    } else {
                        fadeOut(tween(120)) + scaleOut(targetScale = 0.85f)
                    },
                ) {
                    AppleGlassIconButton(
                        onClick = {
                            followTail = true
                            scope.launch { listState.scrollToItem(entries.lastIndex) }
                        },
                        size = 44.dp,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.ArrowDownward,
                            contentDescription = stringResource(TLMR.strings.log_viewer_scroll_to_bottom),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            shape = AppleShapes.Dialog,
            containerColor = appleColors.secondaryGroupedBackground,
            tonalElevation = 0.dp,
            title = { Text(stringResource(TLMR.strings.log_viewer_action_clear)) },
            text = { Text(stringResource(TLMR.strings.log_viewer_clear_confirm)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        haptics.reject()
                        showClearDialog = false
                        followTail = true
                        viewModel.clearLog()
                    },
                ) {
                    Text(
                        text = stringResource(MR.strings.action_ok),
                        color = appleColors.destructive,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun LogFilterPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val interactionSource = remember { MutableInteractionSource() }

    val bgColor by animateColorAsState(
        targetValue = if (selected) appleColors.accent else appleColors.secondaryGroupedBackground,
        animationSpec = if (accessibility.reduceMotion) {
            tween(AppleMotion.ReducedMotionFadeDurationMs)
        } else {
            appleSpring(response = 0.25f, damping = 1.0f)
        },
        label = "logFilterPillBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(150),
        label = "logFilterPillText",
    )

    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 36.dp)
            .applePressable(
                pressedScale = 0.95f,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Capsule)
            .background(bgColor, AppleShapes.Capsule)
            .then(
                if (accessibility.increaseContrast && !selected) {
                    Modifier.border(1.dp, appleColors.separator, AppleShapes.Capsule)
                } else {
                    Modifier
                },
            )
            .clickable(
                role = Role.Tab,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = AppleTypography.subheadline.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun GlassActionPillItem(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
            .applePressable(
                pressedScale = 0.92f,
                enabled = enabled,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Capsule)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .alpha(if (enabled) 1f else 0.38f)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun LogEntryList(
    entries: List<AppLogEntry>,
    listState: LazyListState,
    contentPadding: PaddingValues,
) {
    val appleColors = LocalAppleColors.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val errorColor = MaterialTheme.colorScheme.error
    val warnColor = if (isDark) WARN_COLOR_DARK else WARN_COLOR_LIGHT

    LazyColumn(
        state = listState,
        contentPadding = contentPadding + PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        itemsIndexed(entries, key = { _, entry -> entry.id }) { index, entry ->
            val parsed = remember(entry.id, entry.text) { parseLogTimestampAndBody(entry.text) }
            val accentColor = when (entry.priority) {
                'E', 'A' -> errorColor
                'W' -> warnColor
                else -> appleColors.accent
            }
            val bodyColor = when (entry.priority) {
                'E', 'A' -> errorColor
                'W' -> warnColor
                else -> MaterialTheme.colorScheme.onSurface
            }

            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "#${index + 1}",
                        style = AppleTypography.caption1.tabular(),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (parsed.timestamp != null) {
                        Text(
                            text = parsed.timestamp,
                            style = AppleTypography.caption1.tabular().copy(fontFamily = FontFamily.Monospace),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }
                    entry.priority?.let { priority ->
                        Box(
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .background(accentColor.copy(alpha = 0.14f), AppleShapes.Capsule)
                                .padding(horizontal = 7.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = priority.toString(),
                                style = AppleTypography.caption2.tabular().copy(fontFamily = FontFamily.Monospace),
                                color = accentColor,
                            )
                        }
                    }
                }
                AppleInsetDivider(startIndent = 12.dp)
                SelectionContainer {
                    Text(
                        text = parsed.body,
                        color = bodyColor,
                        fontFamily = FontFamily.Monospace,
                        style = AppleTypography.footnote.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

private data class ParsedLogLine(
    val timestamp: String?,
    val body: String,
)

private val LOG_TIMESTAMP_REGEX = Regex(
    """^(\d{4}-\d{2}-\d{2}\s+\d{2}:\d{2}:\d{2}\.\d{3})\s+(.*)$""",
    setOf(RegexOption.DOT_MATCHES_ALL),
)

private fun parseLogTimestampAndBody(text: String): ParsedLogLine {
    val match = LOG_TIMESTAMP_REGEX.matchEntire(text) ?: return ParsedLogLine(timestamp = null, body = text)
    return ParsedLogLine(
        timestamp = match.groupValues[1],
        body = match.groupValues[2],
    )
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class LogViewerViewModel(
    private val context: Context,
    private val crashLogUtil: CrashLogUtil,
) : ViewModel() {

    private val tail = AppLogTail({ FileLogcatLogger.logFiles(context) })

    val filter = MutableStateFlow(LogViewerFilter.ALL)

    /** Null while the search field is closed. */
    val query = MutableStateFlow<String?>(null)

    // Polls only while the screen is collecting.
    private val entries: StateFlow<List<AppLogEntry>> = flow {
        while (true) {
            emit(tail.poll())
            delay(POLL_INTERVAL)
        }
    }
        .filterNotNull()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val visibleEntries: StateFlow<List<AppLogEntry>> = combine(entries, filter, query) { entries, filter, query ->
        entries.filter { matchesLogFilter(it, filter, query.orEmpty()) }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun setFilter(value: LogViewerFilter) {
        filter.value = value
    }

    fun setQuery(value: String?) {
        query.value = value
    }

    fun share() {
        viewModelScope.launch { crashLogUtil.dumpLogs() }
    }

    fun clearLog() {
        viewModelScope.launch(Dispatchers.IO) {
            FileLogcatLogger.clear(context)
            tail.invalidate()
        }
    }
}

private const val LOG_CLIP_LABEL = "Animetail log"
private val POLL_INTERVAL = 1.seconds

// Clipboard data goes through a binder transaction (about 1 MB), so copy at most this many
// characters, keeping the newest entries.
private const val MAX_COPY_CHARS = 200_000

private val WARN_COLOR_LIGHT = Color(0xFFB26A00)
private val WARN_COLOR_DARK = Color(0xFFFFB74D)

private val LogViewerFilter.label: StringResource
    get() = when (this) {
        LogViewerFilter.ALL -> MR.strings.all
        LogViewerFilter.ERRORS -> TLMR.strings.log_viewer_filter_errors
        LogViewerFilter.DOWNLOADS -> TLMR.strings.log_viewer_filter_downloads
        LogViewerFilter.CAST -> TLMR.strings.log_viewer_filter_cast
        LogViewerFilter.PLAYER -> TLMR.strings.log_viewer_filter_player
        LogViewerFilter.NETWORK -> TLMR.strings.log_viewer_filter_network
    }

private fun List<AppLogEntry>.toClipText(): String {
    val kept = ArrayDeque<String>()
    var length = 0
    for (entry in asReversed()) {
        if (length + entry.text.length + 1 > MAX_COPY_CHARS && kept.isNotEmpty()) break
        kept.addFirst(entry.text)
        length += entry.text.length + 1
    }
    return kept.joinToString("\n")
}
