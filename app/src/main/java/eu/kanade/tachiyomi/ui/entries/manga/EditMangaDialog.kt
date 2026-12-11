package eu.kanade.tachiyomi.ui.entries.manga

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import aniyomi.util.dropBlank
import aniyomi.util.trimOrNull
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.track.components.TrackLogoIcon
import eu.kanade.tachiyomi.data.track.EnhancedMangaTracker
import eu.kanade.tachiyomi.data.track.Tracker
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.util.lang.chop
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.Check
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.ExpandMore
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.domain.track.manga.interactor.GetMangaTracks
import tachiyomi.domain.track.manga.model.MangaTrack
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.source.local.entries.manga.isLocal

@Composable
@Suppress("MagicNumber", "LongMethod")
fun EditMangaDialog(
    manga: Manga,
    onDismissRequest: () -> Unit,
    onPositiveClick: (
        title: String?,
        author: String?,
        artist: String?,
        description: String?,
        tags: List<String>?,
        status: Long?,
    ) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()

    val getTracks = remember { context.appGraph.getMangaTracks }
    val trackerManager = remember { context.appGraph.trackerManager }

    val isLocal = remember(manga) { manga.isLocal() }
    var title by remember(manga.id) {
        mutableStateOf(
            if (isLocal) {
                if (manga.title != manga.url) manga.title else ""
            } else {
                if (manga.title != manga.ogTitle) manga.title else ""
            },
        )
    }
    var author by remember(manga.id) {
        mutableStateOf(
            if (isLocal) {
                manga.author.orEmpty()
            } else {
                if (manga.author != manga.ogAuthor) manga.author.orEmpty() else ""
            },
        )
    }
    var artist by remember(manga.id) {
        mutableStateOf(
            if (isLocal) {
                manga.artist.orEmpty()
            } else {
                if (manga.artist != manga.ogArtist) manga.artist.orEmpty() else ""
            },
        )
    }
    var description by remember(manga.id) {
        mutableStateOf(
            if (isLocal) {
                manga.description.orEmpty()
            } else {
                if (manga.description != manga.ogDescription) manga.description.orEmpty() else ""
            },
        )
    }
    var tags by remember(manga.id) {
        mutableStateOf(manga.genre.orEmpty().dropBlank())
    }
    var selectedStatusIndex by remember(manga.id) {
        mutableIntStateOf(
            if (manga.status != manga.ogStatus) {
                when (manga.status.toInt()) {
                    SManga.UNKNOWN -> 0
                    SManga.ONGOING -> 1
                    SManga.COMPLETED -> 2
                    SManga.LICENSED -> 3
                    SManga.PUBLISHING_FINISHED, 61 -> 4
                    SManga.CANCELLED, 62 -> 5
                    SManga.ON_HIATUS, 63 -> 6
                    else -> 0
                }
            } else {
                0
            },
        )
    }

    val statusOptions = listOf(
        stringResource(MR.strings.label_default) to null,
        stringResource(MR.strings.ongoing) to SManga.ONGOING,
        stringResource(MR.strings.completed) to SManga.COMPLETED,
        stringResource(MR.strings.licensed) to SManga.LICENSED,
        stringResource(MR.strings.publishing_finished) to SManga.PUBLISHING_FINISHED,
        stringResource(MR.strings.cancelled) to SManga.CANCELLED,
        stringResource(MR.strings.on_hiatus) to SManga.ON_HIATUS,
    )

    val titleHint = if (isLocal) {
        stringResource(TLMR.strings.title_hint, manga.url)
    } else {
        stringResource(TLMR.strings.title_hint, manga.ogTitle)
    }
    val authorHint = if (isLocal) {
        stringResource(MR.strings.author)
    } else {
        stringResource(TLMR.strings.author_hint, manga.ogAuthor ?: "")
    }
    val artistHint = if (isLocal) {
        stringResource(MR.strings.artist)
    } else {
        stringResource(TLMR.strings.artist_hint, manga.ogArtist ?: "")
    }
    val descriptionHint = if (isLocal) {
        stringResource(TLMR.strings.description_hint, "")
    } else {
        stringResource(
            TLMR.strings.description_hint,
            manga.ogDescription?.takeIf { it.isNotBlank() }?.let { it.replace("\n", " ").chop(20) } ?: "",
        )
    }

    var showTrackerSelectionDialog by remember { mutableStateOf(false) }
    var tracks by remember { mutableStateOf(emptyList<Pair<MangaTrack, Tracker>>()) }
    var showAddTagDialog by remember { mutableStateOf(false) }
    var statusMenuExpanded by remember { mutableStateOf(false) }

    val resetTags = {
        tags = if (manga.genre.isNullOrEmpty() || isLocal) {
            emptyList()
        } else {
            manga.ogGenre.orEmpty()
        }
    }

    val resetInfo = {
        title = ""
        author = ""
        artist = ""
        description = ""
        resetTags()
    }

    val applyTrackerMetadata: suspend (MangaTrack, Tracker) -> Unit = { track, tracker ->
        try {
            val metadata = tracker.getMangaMetadata(track)
            metadata?.title?.takeIf { it.isNotBlank() }?.let { title = it }
            metadata?.authors?.takeIf { it.isNotBlank() }?.let { author = it }
            metadata?.artists?.takeIf { it.isNotBlank() }?.let { artist = it }
            metadata?.description?.takeIf { it.isNotBlank() }?.let { description = it }
        } catch (e: Throwable) {
            tracker.logcat(LogPriority.ERROR, e)
            context.toast(
                context.stringResource(
                    MR.strings.track_error,
                    tracker.name,
                    e.message ?: "",
                ),
            )
        }
    }

    val cardColor = if (appleColors.isDark) {
        appleColors.tertiaryGroupedBackground
    } else {
        appleColors.groupedBackground
    }

    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding(),
        ) {
            // Top bar: Cancel | Edit info | Save
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = onDismissRequest) {
                    Text(
                        text = stringResource(MR.strings.action_cancel),
                        style = AppleTypography.subheadline,
                    )
                }
                Text(
                    text = stringResource(TLMR.strings.action_edit_info),
                    style = AppleTypography.headline,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp),
                )
                ApplePillButton(
                    onClick = {
                        haptics.confirm()
                        onPositiveClick(
                            title,
                            author,
                            artist,
                            description,
                            tags,
                            statusOptions[selectedStatusIndex].second?.toLong(),
                        )
                        onDismissRequest()
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = stringResource(MR.strings.action_save),
                        style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }

            AppleInsetDivider(startIndent = 0.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 560.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Cover preview
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ItemCover.Book(
                        data = manga,
                        contentDescription = stringResource(MR.strings.manga_cover),
                        shape = AppleShapes.Medium,
                        modifier = Modifier.width(100.dp),
                    )
                }

                // Status selector
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = cardColor,
                ) {
                    Box {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    haptics.lightImpact()
                                    statusMenuExpanded = true
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(MR.strings.status),
                                style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = statusOptions[selectedStatusIndex].first,
                                    style = AppleTypography.subheadline,
                                    color = appleColors.accent,
                                )
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.ExpandMore,
                                    contentDescription = null,
                                    tint = appleColors.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = statusMenuExpanded,
                            onDismissRequest = { statusMenuExpanded = false },
                        ) {
                            statusOptions.forEachIndexed { index, (label, _) ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = label,
                                            style = AppleTypography.subheadline,
                                        )
                                    },
                                    trailingIcon = if (index == selectedStatusIndex) {
                                        {
                                            Icon(
                                                imageVector = MaterialSymbols.Rounded.Check,
                                                contentDescription = null,
                                                tint = appleColors.accent,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        haptics.segmentTick()
                                        selectedStatusIndex = index
                                        statusMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                // Text fields card
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = cardColor,
                ) {
                    EditMangaField(
                        value = title,
                        onValueChange = { title = it },
                        label = stringResource(MR.strings.title),
                        placeholder = titleHint,
                        singleLine = true,
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    EditMangaField(
                        value = author,
                        onValueChange = { author = it },
                        label = stringResource(MR.strings.author),
                        placeholder = authorHint,
                        singleLine = true,
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    EditMangaField(
                        value = artist,
                        onValueChange = { artist = it },
                        label = stringResource(MR.strings.artist),
                        placeholder = artistHint,
                        singleLine = true,
                    )
                    AppleInsetDivider(startIndent = 16.dp)
                    EditMangaField(
                        value = description,
                        onValueChange = { description = it },
                        label = null,
                        placeholder = descriptionHint,
                        singleLine = false,
                    )
                }

                // Tags editor card
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = cardColor,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            tags.forEachIndexed { index, tag ->
                                val interactionSource = remember { MutableInteractionSource() }
                                Row(
                                    modifier = Modifier
                                        .applePressable(
                                            pressedScale = 0.95f,
                                            interactionSource = interactionSource,
                                        )
                                        .clip(AppleShapes.Capsule)
                                        .background(appleColors.secondaryGroupedBackground, AppleShapes.Capsule)
                                        .border(
                                            width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                                            color = appleColors.separator,
                                            shape = AppleShapes.Capsule,
                                        )
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null,
                                            role = Role.Button,
                                            onClick = {
                                                haptics.lightImpact()
                                                tags = tags.toMutableList().apply { removeAt(index) }
                                            },
                                        )
                                        .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = tag,
                                        style = AppleTypography.caption1,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Icon(
                                        imageVector = MaterialSymbols.Rounded.Close,
                                        contentDescription = stringResource(MR.strings.action_delete),
                                        tint = appleColors.accent,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                            }

                            // Add Tag chip
                            val addTagInteraction = remember { MutableInteractionSource() }
                            Row(
                                modifier = Modifier
                                    .applePressable(
                                        pressedScale = 0.95f,
                                        interactionSource = addTagInteraction,
                                    )
                                    .clip(AppleShapes.Capsule)
                                    .background(
                                        appleColors.accent.copy(alpha = if (appleColors.isDark) 0.22f else 0.12f),
                                        AppleShapes.Capsule,
                                    )
                                    .clickable(
                                        interactionSource = addTagInteraction,
                                        indication = null,
                                        role = Role.Button,
                                        onClick = {
                                            haptics.lightImpact()
                                            showAddTagDialog = true
                                        },
                                    )
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = MaterialSymbols.Rounded.Add,
                                    contentDescription = null,
                                    tint = appleColors.accent,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = stringResource(TLMR.strings.add_tag),
                                    style = AppleTypography.caption1.copy(fontWeight = FontWeight.SemiBold),
                                    color = appleColors.accent,
                                )
                            }
                        }

                        AppleInsetDivider(startIndent = 0.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(
                                onClick = {
                                    haptics.lightImpact()
                                    resetTags()
                                },
                            ) {
                                Text(
                                    text = stringResource(TLMR.strings.reset_tags),
                                    style = AppleTypography.subheadline,
                                )
                            }

                            TextButton(
                                onClick = {
                                    haptics.lightImpact()
                                    resetInfo()
                                },
                            ) {
                                Text(
                                    text = stringResource(TLMR.strings.reset_info),
                                    style = AppleTypography.subheadline,
                                    color = appleColors.destructive,
                                )
                            }
                        }
                    }
                }

                // Fill from tracker CTA
                ApplePillButton(
                    onClick = {
                        scope.launch {
                            getTrackers(
                                manga = manga,
                                context = context,
                                getTracks = getTracks,
                                trackerManager = trackerManager,
                                onTracksLoaded = { loaded -> tracks = loaded },
                                onShowTrackerSelection = { showTrackerSelectionDialog = true },
                                onSingleTrackerSelected = { track, tracker ->
                                    applyTrackerMetadata(track, tracker)
                                },
                            )
                        }
                    },
                    containerColor = cardColor,
                    contentColor = appleColors.accent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(TLMR.strings.fill_from_tracker),
                        style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    if (showAddTagDialog) {
        var newTagText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddTagDialog = false },
            title = { Text(text = stringResource(TLMR.strings.add_tag)) },
            text = {
                OutlinedTextField(
                    value = newTagText,
                    onValueChange = { newTagText = it },
                    singleLine = true,
                    textStyle = AppleTypography.subheadline,
                    shape = AppleShapes.Medium,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddTagDialog = false }) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val trimmed = newTagText.trimOrNull()
                        if (trimmed != null) {
                            tags = tags + trimmed
                        }
                        showAddTagDialog = false
                    },
                ) {
                    Text(text = stringResource(MR.strings.action_ok))
                }
            },
        )
    }

    if (showTrackerSelectionDialog) {
        TrackerSelectDialog(
            tracks = tracks,
            onDismissRequest = { showTrackerSelectionDialog = false },
            onTrackerSelect = { tracker, track ->
                scope.launch {
                    applyTrackerMetadata(track, tracker)
                }
            },
        )
    }
}

@Composable
private fun EditMangaField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String?,
    placeholder: String,
    singleLine: Boolean,
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        maxLines = if (singleLine) 1 else 6,
        textStyle = AppleTypography.subheadline.copy(color = MaterialTheme.colorScheme.onSurface),
        label = label?.let {
            {
                Text(
                    text = it,
                    style = AppleTypography.caption1,
                )
            }
        },
        placeholder = {
            Text(
                text = placeholder,
                style = AppleTypography.subheadline,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                maxLines = if (singleLine) 1 else 2,
                overflow = TextOverflow.Ellipsis,
            )
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
    )
}

@Suppress("MagicNumber", "LongMethod", "CyclomaticComplexMethod")
@Composable
fun TrackerSelectDialog(
    tracks: List<Pair<MangaTrack, Tracker>>,
    onDismissRequest: () -> Unit,
    onTrackerSelect: (
        tracker: Tracker,
        track: MangaTrack,
    ) -> Unit,
) {
    AlertDialog(
        modifier = Modifier.fillMaxWidth(),
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(MR.strings.action_cancel))
            }
        },
        title = {
            Text(stringResource(TLMR.strings.select_tracker))
        },
        text = {
            FlowRow(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                tracks.forEach { (mangaTrack, tracker) ->
                    TrackLogoIcon(
                        tracker,
                        onClick = {
                            onTrackerSelect(tracker, mangaTrack)
                            onDismissRequest()
                        },
                    )
                }
            }
        },
    )
}

private suspend fun getTrackers(
    manga: Manga,
    context: Context,
    getTracks: GetMangaTracks,
    trackerManager: TrackerManager,
    onTracksLoaded: (List<Pair<MangaTrack, Tracker>>) -> Unit,
    onShowTrackerSelection: () -> Unit,
    onSingleTrackerSelected: suspend (MangaTrack, Tracker) -> Unit,
) {
    val loaded = getTracks.await(manga.id).mapNotNull { track ->
        trackerManager.get(track.trackerId)?.let { track to it }
    }
        .filterNot { (_, tracker) -> tracker is EnhancedMangaTracker }

    onTracksLoaded(loaded)

    if (loaded.isEmpty()) {
        context.toast(context.stringResource(TLMR.strings.entry_not_tracked))
        return
    }

    if (loaded.size > 1) {
        onShowTrackerSelection()
        return
    }

    onSingleTrackerSelected(loaded.first().first, loaded.first().second)
}
