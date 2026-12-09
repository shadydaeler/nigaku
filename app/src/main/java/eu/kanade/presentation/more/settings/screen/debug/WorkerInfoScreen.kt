package eu.kanade.presentation.more.settings.screen.debug

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEach
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import androidx.work.WorkQuery
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.util.lang.toDateTimestampString
import eu.kanade.tachiyomi.util.system.copyToClipboard
import eu.kanade.tachiyomi.util.system.workManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import mihon.app.di.appGraph
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.WorkerInfoRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ContentCopy
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.time.Instant

@Composable
fun WorkerInfoScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val appleColors = LocalAppleColors.current

    val viewModel = metroViewModel<WorkerInfoViewModel>()

    val is24HourSystem = rememberIs24HourSystem()
    // Keyed on the system 12/24h setting, which can change while the app is backgrounded.
    // Date/time prefs only change in Appearance, which recreates this screen on return.
    LaunchedEffect(is24HourSystem) { viewModel.onSystemTimeFormatChanged(is24HourSystem) }

    val enqueued by viewModel.enqueued.collectAsState()
    val finished by viewModel.finished.collectAsState()
    val running by viewModel.running.collectAsState()

    val runningCount = remember(running) { countWorkers(running) }
    val enqueuedCount = remember(enqueued) { countWorkers(enqueued) }
    val finishedCount = remember(finished) { countWorkers(finished) }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = {
            AppBar(
                title = WorkerInfoRoute.TITLE,
                navigateUp = navigator::pop,
                actions = {
                    AppBarActions(
                        listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_copy_to_clipboard),
                                icon = MaterialSymbols.Rounded.ContentCopy,
                                onClick = {
                                    context.copyToClipboard(
                                        WorkerInfoRoute.TITLE,
                                        enqueued + finished + running,
                                    )
                                },
                            ),
                        ),
                    )
                },
                scrollBehavior = it,
            )
        },
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding + PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "worker_summary") {
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WorkerStatColumn(
                            label = "Running",
                            count = runningCount,
                            accentColor = appleColors.accent,
                            modifier = Modifier.weight(1f),
                        )
                        WorkerStatColumn(
                            label = "Enqueued",
                            count = enqueuedCount,
                            accentColor = Color(0xFFFF9500),
                            modifier = Modifier.weight(1f),
                        )
                        WorkerStatColumn(
                            label = "Finished",
                            count = finishedCount,
                            accentColor = Color(0xFF34C759),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "running") {
                WorkerSectionCard(
                    title = "Running",
                    count = runningCount,
                    accentColor = appleColors.accent,
                    text = running,
                )
            }

            item(key = "enqueued") {
                WorkerSectionCard(
                    title = "Enqueued",
                    count = enqueuedCount,
                    accentColor = Color(0xFFFF9500),
                    text = enqueued,
                )
            }

            item(key = "finished") {
                WorkerSectionCard(
                    title = "Finished",
                    count = finishedCount,
                    accentColor = Color(0xFF34C759),
                    text = finished,
                )
            }
        }
    }
}

@Composable
private fun WorkerStatColumn(
    label: String,
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = count.toString(),
            style = AppleTypography.title2.tabular(),
            color = accentColor,
        )
        Text(
            text = label,
            style = AppleTypography.caption1,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WorkerSectionCard(
    title: String,
    count: Int,
    accentColor: Color,
    text: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title.uppercase(),
                style = AppleTypography.footnote.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.04.em,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Box(
                modifier = Modifier
                    .clip(AppleShapes.Capsule)
                    .background(accentColor.copy(alpha = 0.14f), AppleShapes.Capsule)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = count.toString(),
                    style = AppleTypography.caption1.tabular(),
                    color = accentColor,
                )
            }
        }

        AppleGroupedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = AppleShapes.Medium,
        ) {
            SelectionContainer {
                Text(
                    text = text.trimEnd(),
                    softWrap = false,
                    fontFamily = FontFamily.Monospace,
                    style = AppleTypography.footnote.tabular().copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(16.dp),
                )
            }
        }
    }
}

private fun countWorkers(text: String): Int {
    if (text.isBlank() || text.trim() == "-") return 0
    return text.lineSequence().count { it.startsWith("Id: ") }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class WorkerInfoViewModel(
    context: Context,
) : ViewModel() {

    private val workManager = context.workManager
    private val dateFormatPref = context.appGraph.uiPreferences.dateFormat
    private val timeFormatPref = context.appGraph.uiPreferences.timeFormat
    private val is24HourSystem = MutableStateFlow(DateFormat.is24HourFormat(context))

    private val dateTimeFormatter = combine(
        dateFormatPref.changes(),
        timeFormatPref.changes(),
        is24HourSystem,
    ) { date, time, is24 ->
        UiPreferences.dateTimeFormat(date, time, Locale.getDefault(), is24)
    }

    fun onSystemTimeFormatChanged(value: Boolean) {
        is24HourSystem.value = value
    }

    val finished = combine(
        workManager.getWorkInfosFlow(
            WorkQuery.fromStates(WorkInfo.State.SUCCEEDED, WorkInfo.State.FAILED, WorkInfo.State.CANCELLED),
        ),
        dateTimeFormatter,
        ::constructString,
    )
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")

    val running = combine(
        workManager.getWorkInfosFlow(WorkQuery.fromStates(WorkInfo.State.RUNNING)),
        dateTimeFormatter,
        ::constructString,
    )
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")

    val enqueued = combine(
        workManager.getWorkInfosFlow(WorkQuery.fromStates(WorkInfo.State.ENQUEUED)),
        dateTimeFormatter,
        ::constructString,
    )
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")

    private fun constructString(
        list: List<WorkInfo>,
        dateTimeFormatter: DateTimeFormatter,
    ) = buildString {
        if (list.isEmpty()) {
            appendLine("-")
        } else {
            list.fastForEach { workInfo ->
                appendLine("Id: ${workInfo.id}")
                appendLine("Tags:")
                workInfo.tags.forEach {
                    appendLine(" - $it")
                }
                appendLine("State: ${workInfo.state}")
                if (workInfo.state == WorkInfo.State.ENQUEUED) {
                    val timestamp = Instant.fromEpochMilliseconds(workInfo.nextScheduleTimeMillis)
                        .toLocalDateTime(TimeZone.currentSystemDefault())
                        .toDateTimestampString(dateTimeFormatter)
                    appendLine("Next scheduled run: $timestamp")
                    appendLine("Attempt #${workInfo.runAttemptCount + 1}")
                }
                appendLine()
            }
        }
    }
}
