package eu.kanade.tachiyomi.ui.download.anime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.util.relativeTimeSpanString
import eu.kanade.tachiyomi.data.download.anime.AnimeDownloadIssue
import eu.kanade.tachiyomi.data.download.anime.AnimeDownloadIssueLog
import kotlinx.collections.immutable.persistentListOf
import mihon.core.navigation.LocalNavigator
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.util.plus

/**
 * The last anime download failures, newest first: each video that failed, and each download that
 * gave up, also after it left the queue.
 */
@Composable
fun AnimeDownloadIssuesScreen() {
    val navigator = LocalNavigator.current
    val appleColors = LocalAppleColors.current
    val viewModel = metroViewModel<AnimeDownloadIssuesViewModel>()
    val issues by viewModel.issues.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(TLMR.strings.label_recent_download_issues),
                navigateUp = navigator::pop,
                actions = {
                    if (issues.isNotEmpty()) {
                        AppBarActions(
                            persistentListOf(
                                AppBar.OverflowAction(
                                    title = stringResource(TLMR.strings.action_clear_download_issues),
                                    onClick = viewModel::clear,
                                ),
                            ),
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        if (issues.isEmpty()) {
            EmptyScreen(
                stringRes = TLMR.strings.download_issues_empty,
                modifier = Modifier.padding(contentPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding + PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            ) {
                itemsIndexed(issues) { index, issue ->
                    val isFirst = index == 0
                    val isLast = index == issues.lastIndex
                    val shape = when {
                        issues.size == 1 -> AppleShapes.Medium
                        isFirst -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
                        isLast -> RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
                        else -> RectangleShape
                    }
                    AppleGroupedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = shape,
                    ) {
                        DownloadIssueItem(issue)
                        if (!isLast) {
                            AppleInsetDivider(startIndent = 16.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DownloadIssueItem(issue: AnimeDownloadIssue) {
    val appleColors = LocalAppleColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "${issue.animeTitle} - ${issue.episodeName}",
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = AppleTypography.body.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
        )
        // Shown like a failed download in the queue
        Text(
            text = issue.failure.reason,
            color = appleColors.destructive,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            style = AppleTypography.footnote,
        )
        if (issue.failure.failedVideos.isNotEmpty()) {
            Text(
                text = stringResource(TLMR.strings.download_failed_videos, issue.failure.failedVideos.joinToString()),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = AppleTypography.footnote,
            )
        }
        val outcome = when (issue.outcome) {
            AnimeDownloadIssue.Outcome.NEXT_VIDEO -> TLMR.strings.download_issue_next_video
            AnimeDownloadIssue.Outcome.RETRIED -> TLMR.strings.download_issue_retried
            AnimeDownloadIssue.Outcome.FAILED -> TLMR.strings.download_issue_failed
        }
        Text(
            text = listOf(relativeTimeSpanString(issue.time), issue.sourceName, stringResource(outcome))
                .joinToString(" • "),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = AppleTypography.footnote.tabular(),
        )
    }
}

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class)
class AnimeDownloadIssuesViewModel(
    private val issueLog: AnimeDownloadIssueLog,
) : ViewModel() {
    val issues = issueLog.issues

    fun clear() = issueLog.clear()
}
