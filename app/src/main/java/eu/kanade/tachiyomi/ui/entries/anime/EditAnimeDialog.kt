package eu.kanade.tachiyomi.ui.entries.anime

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import aniyomi.util.dropBlank
import aniyomi.util.trimOrNull
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.RadioMenuItem
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.track.components.TrackLogoIcon
import eu.kanade.tachiyomi.animesource.model.SAnime
import eu.kanade.tachiyomi.data.track.EnhancedAnimeTracker
import eu.kanade.tachiyomi.data.track.Tracker
import eu.kanade.tachiyomi.data.track.TrackerManager
import eu.kanade.tachiyomi.util.lang.chop
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Add
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.ExpandMore
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Sync
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.track.anime.interactor.GetAnimeTracks
import tachiyomi.domain.track.anime.model.AnimeTrack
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
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.source.local.entries.anime.isLocal

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
@Suppress("MagicNumber", "LongMethod")
fun EditAnimeDialog(
    anime: Anime,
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
    val haptics = currentAppleHaptics()

    val getTracks = remember { context.appGraph.getAnimeTracks }
    val trackerManager = remember { context.appGraph.trackerManager }
    var tracks by remember { mutableStateOf(emptyList<Pair<AnimeTrack, Tracker>>()) }
    var showTrackerSelectionDialog by remember { mutableStateOf(false) }
    var showAddTagDialog by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }

    val isLocal = remember(anime) { anime.isLocal() }
    var title by rememberSaveable(anime.id) {
        mutableStateOf(
            if (isLocal) {
                if (anime.title != anime.url) anime.title else ""
            } else {
                if (anime.title != anime.ogTitle) anime.title else ""
            },
        )
    }
    var author by rememberSaveable(anime.id) {
        mutableStateOf(
            if (isLocal) {
                anime.author.orEmpty()
            } else {
                if (anime.author != anime.ogAuthor) anime.author.orEmpty() else ""
            },
        )
    }
    var artist by rememberSaveable(anime.id) {
        mutableStateOf(
            if (isLocal) {
                anime.artist.orEmpty()
            } else {
                if (anime.artist != anime.ogArtist) anime.artist.orEmpty() else ""
            },
        )
    }
    var description by rememberSaveable(anime.id) {
        mutableStateOf(
            if (isLocal) {
                anime.description.orEmpty()
            } else {
                if (anime.description != anime.ogDescription) anime.description.orEmpty() else ""
            },
        )
    }
    var tags by rememberSaveable(anime.id) {
        mutableStateOf(anime.genre.orEmpty().dropBlank())
    }
    var selectedStatusIndex by rememberSaveable(anime.id) {
        mutableIntStateOf(
            if (anime.status != anime.ogStatus) {
                when (anime.status.toInt()) {
                    SAnime.UNKNOWN -> 0
                    SAnime.ONGOING -> 1
                    SAnime.COMPLETED -> 2
                    SAnime.LICENSED -> 3
                    SAnime.PUBLISHING_FINISHED, 61 -> 4
                    SAnime.CANCELLED, 62 -> 5
                    SAnime.ON_HIATUS, 63 -> 6
                    else -> 0
                }
            } else {
                0
            },
        )
    }

    val statusLabels = listOf(
        stringResource(MR.strings.label_default),
        stringResource(MR.strings.ongoing),
        stringResource(MR.strings.completed),
        stringResource(MR.strings.licensed),
        stringResource(MR.strings.publishing_finished),
        stringResource(MR.strings.cancelled),
        stringResource(MR.strings.on_hiatus),
    )

    val titleHint = if (isLocal) {
        stringResource(TLMR.strings.title_hint, anime.url)
    } else {
        stringResource(TLMR.strings.title_hint, anime.ogTitle)
    }
    val authorHint = stringResource(TLMR.strings.author_hint, anime.ogAuthor ?: "")
    val artistHint = stringResource(TLMR.strings.artist_hint, anime.ogArtist ?: "")
    val descriptionHint = stringResource(
        TLMR.strings.description_hint,
        anime.ogDescription?.takeIf { it.isNotBlank() }?.let { it.replace("\n", " ").chop(20) } ?: "",
    )

    val resetTagsAction: () -> Unit = {
        haptics.lightImpact()
        tags = if (anime.genre.isNullOrEmpty() || isLocal) {
            emptyList()
        } else {
            anime.ogGenre.orEmpty().dropBlank()
        }
    }
    val resetInfoAction: () -> Unit = {
        haptics.lightImpact()
        title = ""
        author = ""
        artist = ""
        description = ""
        resetTagsAction()
    }

    val applyTrackerMetadata: suspend (AnimeTrack, Tracker) -> Unit = { track, tracker ->
        autofillFromTracker(
            context = context,
            track = track,
            tracker = tracker,
            onApply = { newTitle, newAuthor, newArtist, newDescription ->
                newTitle?.takeIf { it.isNotBlank() }?.let { title = it }
                newAuthor?.takeIf { it.isNotBlank() }?.let { author = it }
                newArtist?.takeIf { it.isNotBlank() }?.let { artist = it }
                newDescription?.takeIf { it.isNotBlank() }?.let { description = it }
            },
        )
    }

    AdaptiveSheet(onDismissRequest = onDismissRequest) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    onClick = {
                        haptics.reject()
                        onDismissRequest()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                ) {
                    Text(
                        text = stringResource(MR.strings.action_cancel),
                        style = AppleTypography.callout,
                    )
                }

                Text(
                    text = stringResource(TLMR.strings.action_edit_info),
                    style = AppleTypography.headline,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                ApplePillButton(
                    onClick = {
                        val mappedStatus = when (selectedStatusIndex) {
                            1 -> SAnime.ONGOING
                            2 -> SAnime.COMPLETED
                            3 -> SAnime.LICENSED
                            4 -> SAnime.PUBLISHING_FINISHED
                            5 -> SAnime.CANCELLED
                            6 -> SAnime.ON_HIATUS
                            else -> null
                        }?.toLong()
                        onPositiveClick(
                            title,
                            author,
                            artist,
                            description,
                            tags,
                            mappedStatus,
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Cover Preview
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    ItemCover.Book(
                        data = anime,
                        modifier = Modifier.width(100.dp),
                        shape = AppleShapes.Medium,
                    )
                }

                // Status Picker
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = appleColors.tertiaryGroupedBackground,
                ) {
                    Box {
                        val statusInteraction = remember { MutableInteractionSource() }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .applePressable(pressedScale = 0.985f, interactionSource = statusInteraction)
                                .clickable(
                                    interactionSource = statusInteraction,
                                    indication = null,
                                    role = Role.DropdownList,
                                    onClick = {
                                        haptics.lightImpact()
                                        showStatusMenu = true
                                    },
                                )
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
                                    text = statusLabels.getOrElse(selectedStatusIndex) { statusLabels.first() },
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
                            expanded = showStatusMenu,
                            onDismissRequest = { showStatusMenu = false },
                        ) {
                            statusLabels.forEachIndexed { index, label ->
                                RadioMenuItem(
                                    text = { Text(text = label) },
                                    isChecked = selectedStatusIndex == index,
                                    onClick = {
                                        selectedStatusIndex = index
                                        showStatusMenu = false
                                    },
                                )
                            }
                        }
                    }
                }

                // Text Fields
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = appleColors.tertiaryGroupedBackground,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val fieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = appleColors.accent,
                            unfocusedBorderColor = appleColors.separator,
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    text = titleHint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = AppleTypography.subheadline,
                                )
                            },
                            singleLine = true,
                            textStyle = AppleTypography.subheadline,
                            shape = AppleShapes.Small,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = author,
                            onValueChange = { author = it },
                            placeholder = {
                                Text(
                                    text = authorHint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = AppleTypography.subheadline,
                                )
                            },
                            singleLine = true,
                            textStyle = AppleTypography.subheadline,
                            shape = AppleShapes.Small,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = artist,
                            onValueChange = { artist = it },
                            placeholder = {
                                Text(
                                    text = artistHint,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = AppleTypography.subheadline,
                                )
                            },
                            singleLine = true,
                            textStyle = AppleTypography.subheadline,
                            shape = AppleShapes.Small,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = {
                                Text(
                                    text = descriptionHint,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = AppleTypography.subheadline,
                                )
                            },
                            minLines = 2,
                            maxLines = 5,
                            textStyle = AppleTypography.subheadline,
                            shape = AppleShapes.Small,
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                // Editable Tag Chips
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = appleColors.tertiaryGroupedBackground,
                ) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tags.forEachIndexed { index, tag ->
                            EditableTagPill(
                                text = tag,
                                onRemove = {
                                    haptics.lightImpact()
                                    tags = tags.toMutableList().apply { removeAt(index) }
                                },
                            )
                        }
                        AddTagPill(
                            onClick = {
                                haptics.lightImpact()
                                showAddTagDialog = true
                            },
                        )
                    }
                }

                // Autofill & Reset Actions
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                    containerColor = appleColors.tertiaryGroupedBackground,
                ) {
                    EditActionRow(
                        label = stringResource(TLMR.strings.fill_from_tracker),
                        icon = MaterialSymbols.Rounded.Sync,
                        tint = appleColors.accent,
                        onClick = {
                            scope.launch {
                                val loadedTracks = getTracks(anime.id, getTracks, trackerManager)
                                tracks = loadedTracks
                                when {
                                    loadedTracks.isEmpty() -> {
                                        context.toast(context.stringResource(TLMR.strings.entry_not_tracked))
                                    }

                                    loadedTracks.size > 1 -> {
                                        showTrackerSelectionDialog = true
                                    }

                                    else -> {
                                        val (track, tracker) = loadedTracks.first()
                                        applyTrackerMetadata(track, tracker)
                                    }
                                }
                            }
                        },
                    )
                    AppleInsetDivider(startIndent = 48.dp)
                    EditActionRow(
                        label = stringResource(TLMR.strings.reset_tags),
                        icon = MaterialSymbols.Rounded.Refresh,
                        tint = MaterialTheme.colorScheme.onSurface,
                        onClick = resetTagsAction,
                    )
                    AppleInsetDivider(startIndent = 48.dp)
                    EditActionRow(
                        label = stringResource(TLMR.strings.reset_info),
                        icon = MaterialSymbols.Rounded.Refresh,
                        tint = appleColors.destructive,
                        onClick = resetInfoAction,
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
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

    if (showAddTagDialog) {
        AddTagDialog(
            onDismissRequest = { showAddTagDialog = false },
            onAddTag = { newTag ->
                val trimmed = newTag.trimOrNull()
                if (trimmed != null && trimmed !in tags) {
                    tags = tags + trimmed
                }
            },
        )
    }
}

@Composable
private fun EditableTagPill(
    text: String,
    onRemove: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val interactionSource = remember { MutableInteractionSource() }
    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp

    Row(
        modifier = Modifier
            .clip(AppleShapes.Capsule)
            .background(appleColors.secondaryGroupedBackground, AppleShapes.Capsule)
            .border(borderWidth, appleColors.separator, AppleShapes.Capsule)
            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = text,
            style = AppleTypography.caption1,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(AppleShapes.Capsule)
                .applePressable(pressedScale = 0.85f, interactionSource = interactionSource)
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    role = Role.Button,
                    onClick = onRemove,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Close,
                contentDescription = stringResource(MR.strings.action_remove),
                tint = appleColors.accent,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun AddTagPill(
    onClick: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .clip(AppleShapes.Capsule)
            .applePressable(pressedScale = 0.94f, interactionSource = interactionSource)
            .background(appleColors.accent.copy(alpha = 0.14f), AppleShapes.Capsule)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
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

@Composable
private fun EditActionRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applePressable(pressedScale = 0.985f, interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
            color = tint,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTagDialog(
    onDismissRequest: () -> Unit,
    onAddTag: (String) -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    var tagInput by remember { mutableStateOf("") }

    BasicAlertDialog(onDismissRequest = onDismissRequest) {
        AlertDialogContent(
            title = { Text(text = stringResource(TLMR.strings.add_tag)) },
            text = {
                OutlinedTextField(
                    value = tagInput,
                    onValueChange = { tagInput = it },
                    singleLine = true,
                    shape = AppleShapes.Small,
                    textStyle = AppleTypography.body,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            buttons = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TextButton(
                        onClick = {
                            haptics.reject()
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(text = stringResource(MR.strings.action_cancel))
                    }
                    TextButton(
                        onClick = {
                            haptics.confirm()
                            onAddTag(tagInput)
                            onDismissRequest()
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                    ) {
                        Text(
                            text = stringResource(MR.strings.action_ok),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Suppress("MagicNumber", "LongMethod", "CyclomaticComplexMethod")
@Composable
fun TrackerSelectDialog(
    tracks: List<Pair<AnimeTrack, Tracker>>,
    onDismissRequest: () -> Unit,
    onTrackerSelect: (
        tracker: Tracker,
        track: AnimeTrack,
    ) -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
    ) {
        AlertDialogContent(
            title = {
                Text(text = stringResource(TLMR.strings.select_tracker))
            },
            text = {
                FlowRow(
                    modifier = Modifier.padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    tracks.forEach { (animeTrack, tracker) ->
                        TrackLogoIcon(
                            tracker = tracker,
                            onClick = {
                                onTrackerSelect(tracker, animeTrack)
                                onDismissRequest()
                            },
                        )
                    }
                }
            },
            buttons = {
                TextButton(
                    onClick = {
                        haptics.reject()
                        onDismissRequest()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = appleColors.accent),
                ) {
                    Text(text = stringResource(MR.strings.action_cancel))
                }
            },
        )
    }
}

private suspend fun getTracks(
    animeId: Long,
    getTracks: GetAnimeTracks,
    trackerManager: TrackerManager,
): List<Pair<AnimeTrack, Tracker>> {
    return getTracks.await(animeId).mapNotNull { track ->
        trackerManager.get(track.trackerId)?.let { track to it }
    }.filterNot { (_, tracker) -> tracker is EnhancedAnimeTracker }
}

private suspend fun autofillFromTracker(
    context: Context,
    track: AnimeTrack,
    tracker: Tracker,
    onApply: (title: String?, author: String?, artist: String?, description: String?) -> Unit,
) {
    try {
        val metadata = tracker.getAnimeMetadata(track)
        if (metadata != null) {
            onApply(
                metadata.title,
                metadata.authors,
                metadata.artists,
                metadata.description,
            )
        }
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
