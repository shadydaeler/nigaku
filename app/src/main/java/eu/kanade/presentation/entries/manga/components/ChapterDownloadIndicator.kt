package eu.kanade.presentation.entries.manga.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.ItemDownloadIndicator
import eu.kanade.presentation.components.ItemDownloadState
import eu.kanade.tachiyomi.data.download.manga.model.MangaDownload
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

enum class ChapterDownloadAction {
    START,
    START_NOW,
    CANCEL,
    DELETE,
}

@Composable
fun ChapterDownloadIndicator(
    enabled: Boolean,
    downloadStateProvider: () -> MangaDownload.State,
    downloadProgressProvider: () -> Int,
    onClick: (ChapterDownloadAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val downloadState = downloadStateProvider()
    var isDownloadingMenuExpanded by remember { mutableStateOf(false) }
    var isDownloadedMenuExpanded by remember { mutableStateOf(false) }

    val mappedState = when (downloadState) {
        MangaDownload.State.NOT_DOWNLOADED -> ItemDownloadState.NotDownloaded
        MangaDownload.State.QUEUE -> ItemDownloadState.Queued
        MangaDownload.State.DOWNLOADING -> ItemDownloadState.Downloading
        MangaDownload.State.DOWNLOADED -> ItemDownloadState.Downloaded
        MangaDownload.State.ERROR -> ItemDownloadState.Error
    }

    val progress = if (mappedState == ItemDownloadState.Downloading) {
        (downloadProgressProvider() / 100f).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(modifier = modifier) {
        ItemDownloadIndicator(
            state = mappedState,
            progress = progress,
            enabled = enabled,
            onClick = {
                when (downloadState) {
                    MangaDownload.State.NOT_DOWNLOADED -> onClick(ChapterDownloadAction.START)

                    MangaDownload.State.QUEUE,
                    MangaDownload.State.DOWNLOADING,
                    -> isDownloadingMenuExpanded = true

                    MangaDownload.State.DOWNLOADED -> isDownloadedMenuExpanded = true

                    MangaDownload.State.ERROR -> onClick(ChapterDownloadAction.START)
                }
            },
            onLongClick = {
                when (downloadState) {
                    MangaDownload.State.NOT_DOWNLOADED -> onClick(ChapterDownloadAction.START_NOW)

                    MangaDownload.State.QUEUE,
                    MangaDownload.State.DOWNLOADING,
                    -> onClick(ChapterDownloadAction.CANCEL)

                    MangaDownload.State.DOWNLOADED -> isDownloadedMenuExpanded = true

                    MangaDownload.State.ERROR -> onClick(ChapterDownloadAction.START)
                }
            },
        )

        if (downloadState == MangaDownload.State.QUEUE || downloadState == MangaDownload.State.DOWNLOADING) {
            DropdownMenu(
                expanded = isDownloadingMenuExpanded,
                onDismissRequest = { isDownloadingMenuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(MR.strings.action_start_downloading_now)) },
                    onClick = {
                        onClick(ChapterDownloadAction.START_NOW)
                        isDownloadingMenuExpanded = false
                    },
                )
                DropdownMenuItem(
                    text = { Text(text = stringResource(MR.strings.action_cancel)) },
                    onClick = {
                        onClick(ChapterDownloadAction.CANCEL)
                        isDownloadingMenuExpanded = false
                    },
                )
            }
        }

        if (downloadState == MangaDownload.State.DOWNLOADED) {
            DropdownMenu(
                expanded = isDownloadedMenuExpanded,
                onDismissRequest = { isDownloadedMenuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(MR.strings.action_delete)) },
                    onClick = {
                        onClick(ChapterDownloadAction.DELETE)
                        isDownloadedMenuExpanded = false
                    },
                )
            }
        }
    }
}
