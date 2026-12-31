package eu.kanade.presentation.entries.manga.components

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mikepenz.markdown.model.markdownAnnotator
import com.mikepenz.markdown.model.markdownAnnotatorConfig
import com.mikepenz.markdown.utils.getUnescapedTextInNode
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.entries.components.DotSeparatorText
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.theme.LocalCoverAmbientColor
import eu.kanade.tachiyomi.source.MangaSource
import eu.kanade.tachiyomi.source.manga.getNameForMangaInfo
import eu.kanade.tachiyomi.source.model.SManga
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import mihon.app.di.appGraph
import mihon.core.navigation.LocalAnimatedVisibilityScope
import mihon.core.navigation.LocalSharedTransitionScope
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.fill.Heart
import mihon.icons.phosphor.regular.ArrowsClockwise
import mihon.icons.phosphor.regular.CaretDown
import mihon.icons.phosphor.regular.Check
import mihon.icons.phosphor.regular.Checks
import mihon.icons.phosphor.regular.Clock
import mihon.icons.phosphor.regular.CurrencyDollar
import mihon.icons.phosphor.regular.Globe
import mihon.icons.phosphor.regular.Heart
import mihon.icons.phosphor.regular.Hourglass
import mihon.icons.phosphor.regular.PaintBrush
import mihon.icons.phosphor.regular.Pause
import mihon.icons.phosphor.regular.Prohibit
import mihon.icons.phosphor.regular.User
import mihon.icons.phosphor.regular.Warning
import mihon.icons.phosphor.regular.X
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.findChildOfType
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.appleSpring
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.clickableNoIndication
import tachiyomi.presentation.core.util.collectAsState
import kotlin.math.roundToInt
import kotlin.time.Clock
import kotlin.time.Instant

@OptIn(ExperimentalSharedTransitionApi::class)
private fun Modifier.mangaSharedCover(sharedElementKey: String?): Modifier = composed {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val sharedTransitionScope = LocalSharedTransitionScope.current
    val animatedVisibilityScope = LocalAnimatedVisibilityScope.current
    if (reduceMotion || sharedElementKey == null || sharedTransitionScope == null || animatedVisibilityScope == null) {
        this
    } else {
        with(sharedTransitionScope) {
            this@mangaSharedCover.sharedElement(
                rememberSharedContentState(key = sharedElementKey),
                animatedVisibilityScope = animatedVisibilityScope,
            )
        }
    }
}

@Composable
fun MangaInfoBox(
    isTabletUi: Boolean,
    appBarPadding: Dp,
    manga: Manga,
    source: MangaSource,
    isStubSource: Boolean,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val groupedBackground = appleColors.groupedBackground
    val ambientColor = LocalCoverAmbientColor.current ?: appleColors.ambientHeroGlow

    Box(
        modifier = modifier
            .background(groupedBackground)
            .drawBehind {
                val glowRadius = size.maxDimension * 0.9f
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ambientColor.copy(alpha = if (appleColors.isDark) 0.28f else 0.16f),
                            ambientColor.copy(alpha = if (appleColors.isDark) 0.10f else 0.06f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.45f, size.height * 0.35f),
                        radius = glowRadius.coerceAtLeast(1f),
                    ),
                )
            },
    ) {
        // Blurred cover atmospheric backdrop fading smoothly into groupedBackground
        val backdropGradientColors = listOf(
            Color.Transparent,
            groupedBackground.copy(alpha = 0.55f),
            groupedBackground,
        )
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(manga)
                .crossfade(true)
                .build(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.verticalGradient(colors = backdropGradientColors),
                    )
                }
                .blur(12.dp)
                .alpha(if (appleColors.isDark) 0.22f else 0.14f),
        )

        // Manga & source info
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            if (!isTabletUi) {
                MangaAndSourceTitlesSmall(
                    appBarPadding = appBarPadding,
                    manga = manga,
                    source = source,
                    isStubSource = isStubSource,
                    onCoverClick = onCoverClick,
                    doSearch = doSearch,
                )
            } else {
                MangaAndSourceTitlesLarge(
                    appBarPadding = appBarPadding,
                    manga = manga,
                    source = source,
                    isStubSource = isStubSource,
                    onCoverClick = onCoverClick,
                    doSearch = doSearch,
                )
            }
        }
    }
}

@Composable
fun MangaActionRow(
    favorite: Boolean,
    trackingCount: Int,
    nextUpdate: Instant?,
    isUserIntervalMode: Boolean,
    onAddToLibraryClicked: () -> Unit,
    onWebViewClicked: (() -> Unit)?,
    onWebViewLongClicked: (() -> Unit)?,
    onTrackingClicked: () -> Unit,
    onEditIntervalClicked: (() -> Unit)?,
    onEditCategory: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    val nextUpdateDays = remember(nextUpdate) {
        return@remember if (nextUpdate != null) {
            val now = Clock.System.now()
            now.daysUntil(nextUpdate, TimeZone.currentSystemDefault()).coerceAtLeast(0)
        } else {
            null
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MangaActionButton(
            title = if (favorite) {
                stringResource(MR.strings.in_library)
            } else {
                stringResource(MR.strings.add_to_library)
            },
            icon = if (favorite) Phosphor.Fill.Heart else Phosphor.Regular.Heart,
            color = if (favorite) appleColors.accent else inactiveColor,
            active = favorite,
            onClick = onAddToLibraryClicked,
            onLongClick = onEditCategory,
        )
        MangaActionButton(
            title = if (trackingCount == 0) {
                stringResource(MR.strings.manga_tracking_tab)
            } else {
                pluralStringResource(MR.plurals.num_trackers, count = trackingCount, trackingCount)
            },
            icon = if (trackingCount == 0) Phosphor.Regular.ArrowsClockwise else Phosphor.Regular.Check,
            color = if (trackingCount == 0) inactiveColor else appleColors.accent,
            active = trackingCount > 0,
            onClick = onTrackingClicked,
        )
        MangaActionButton(
            title = when (nextUpdateDays) {
                null -> stringResource(MR.strings.not_applicable)

                0 -> stringResource(MR.strings.manga_interval_expected_update_soon)

                else -> pluralStringResource(
                    MR.plurals.day,
                    count = nextUpdateDays,
                    nextUpdateDays,
                )
            },
            icon = Phosphor.Regular.Hourglass,
            color = if (isUserIntervalMode) appleColors.accent else inactiveColor,
            active = isUserIntervalMode,
            onClick = { onEditIntervalClicked?.invoke() },
        )
        if (onWebViewClicked != null) {
            MangaActionButton(
                title = stringResource(MR.strings.action_web_view),
                icon = Phosphor.Regular.Globe,
                color = inactiveColor,
                active = false,
                onClick = onWebViewClicked,
                onLongClick = onWebViewLongClicked,
            )
        }
    }
}

@Composable
fun ExpandableMangaDescription(
    defaultExpandState: Boolean,
    description: String?,
    tagsProvider: () -> List<String>?,
    notes: String,
    onTagSearch: (String) -> Unit,
    onCopyTagToClipboard: (tag: String) -> Unit,
    onEditNotes: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion
    val haptics = currentAppleHaptics()

    Column(modifier = modifier) {
        val (expanded, onExpanded) = rememberSaveable {
            mutableStateOf(defaultExpandState)
        }
        val desc =
            description.takeIf { !it.isNullOrBlank() } ?: stringResource(
                MR.strings.description_placeholder,
            )
        MangaSummary(
            description = desc,
            expanded = expanded,
            notes = notes,
            onEditNotesClicked = onEditNotes,
            modifier = Modifier
                .padding(top = 8.dp)
                .padding(horizontal = 16.dp)
                .clickableNoIndication {
                    haptics.lightImpact()
                    onExpanded(!expanded)
                },
        )
        val tags = tagsProvider()
        if (!tags.isNullOrEmpty()) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .padding(vertical = 8.dp)
                    .animateContentSize(
                        animationSpec = if (reduceMotion) {
                            snap()
                        } else {
                            appleSpring(response = 0.35f, damping = 1.0f)
                        },
                    )
                    .fillMaxWidth(),
            ) {
                var showMenu by remember { mutableStateOf(false) }
                var tagSelected by remember { mutableStateOf("") }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(text = stringResource(MR.strings.action_search)) },
                        onClick = {
                            onTagSearch(tagSelected)
                            showMenu = false
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(text = stringResource(MR.strings.action_copy_to_clipboard)) },
                        onClick = {
                            onCopyTagToClipboard(tagSelected)
                            showMenu = false
                        },
                    )
                }
                if (expanded) {
                    FlowRow(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        tags.forEach {
                            TagsChip(
                                text = it,
                                onClick = {
                                    tagSelected = it
                                    showMenu = true
                                },
                            )
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(items = tags) {
                            TagsChip(
                                text = it,
                                onClick = {
                                    tagSelected = it
                                    showMenu = true
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaAndSourceTitlesLarge(
    appBarPadding: Dp,
    manga: Manga,
    source: MangaSource,
    isStubSource: Boolean,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val usePanoramaCover by uiPreferences.usePanoramaCoverMangaInfo.collectAsState()
    val sharedModifier = Modifier.mangaSharedCover("manga_cover_${manga.id}")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = appBarPadding + 16.dp, end = 16.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (usePanoramaCover) {
            ItemCover.Thumb(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(sharedModifier)
                    .applePressable(pressedScale = 0.97f)
                    .shadow(elevation = 10.dp, shape = AppleShapes.Medium, clip = false),
                data = ImageRequest.Builder(LocalContext.current)
                    .data(manga)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(MR.strings.manga_cover),
                shape = AppleShapes.Medium,
                onClick = onCoverClick,
            )
        } else {
            ItemCover.Book(
                modifier = Modifier
                    .fillMaxWidth(0.62f)
                    .then(sharedModifier)
                    .applePressable(pressedScale = 0.97f)
                    .shadow(elevation = 14.dp, shape = AppleShapes.Medium, clip = false),
                data = ImageRequest.Builder(LocalContext.current)
                    .data(manga)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(MR.strings.manga_cover),
                shape = AppleShapes.Medium,
                onClick = onCoverClick,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        MangaContentInfo(
            title = manga.title,
            author = manga.author,
            artist = manga.artist,
            status = manga.status,
            source = source,
            isStubSource = isStubSource,
            doSearch = doSearch,
            textAlign = TextAlign.Center,
            isLarge = true,
        )
    }
}

@Composable
private fun MangaAndSourceTitlesSmall(
    appBarPadding: Dp,
    manga: Manga,
    source: MangaSource,
    isStubSource: Boolean,
    onCoverClick: () -> Unit,
    doSearch: (query: String, global: Boolean) -> Unit,
) {
    val context = LocalContext.current
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val usePanoramaCover by uiPreferences.usePanoramaCoverMangaInfo.collectAsState()
    val topAlignCover by uiPreferences.topAlignCover.collectAsState()
    val sharedModifier = Modifier.mangaSharedCover("manga_cover_${manga.id}")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = appBarPadding + 14.dp, end = 16.dp, bottom = 8.dp),
    ) {
        if (usePanoramaCover) {
            ItemCover.Thumb(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(sharedModifier)
                    .applePressable(pressedScale = 0.97f)
                    .shadow(elevation = 10.dp, shape = AppleShapes.Medium, clip = false),
                data = ImageRequest.Builder(LocalContext.current)
                    .data(manga)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(MR.strings.manga_cover),
                shape = AppleShapes.Medium,
                onClick = onCoverClick,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!usePanoramaCover) {
                ItemCover.Book(
                    modifier = Modifier
                        .sizeIn(maxWidth = 108.dp)
                        .align(if (topAlignCover) Alignment.Top else Alignment.CenterVertically)
                        .then(sharedModifier)
                        .applePressable(pressedScale = 0.97f)
                        .shadow(elevation = 12.dp, shape = AppleShapes.Medium, clip = false),
                    data = ImageRequest.Builder(LocalContext.current)
                        .data(manga)
                        .crossfade(true)
                        .build(),
                    contentDescription = stringResource(MR.strings.manga_cover),
                    shape = AppleShapes.Medium,
                    onClick = onCoverClick,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MangaContentInfo(
                    title = manga.title,
                    author = manga.author,
                    artist = manga.artist,
                    status = manga.status,
                    source = source,
                    isStubSource = isStubSource,
                    doSearch = doSearch,
                    isLarge = false,
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.MangaContentInfo(
    title: String,
    author: String?,
    artist: String?,
    status: Long,
    source: MangaSource,
    isStubSource: Boolean,
    doSearch: (query: String, global: Boolean) -> Unit,
    textAlign: TextAlign? = LocalTextStyle.current.textAlign,
    isLarge: Boolean = false,
) {
    val context = LocalContext.current
    val haptics = currentAppleHaptics()
    val secondaryColor = MaterialTheme.colorScheme.onSurfaceVariant

    Text(
        text = title.ifBlank { stringResource(MR.strings.unknown_title) },
        style = if (isLarge) AppleTypography.title1 else AppleTypography.title2,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.clickableNoIndication(
            onLongClick = {
                if (title.isNotBlank()) {
                    haptics.contextClick()
                    context.copyToClipboard(
                        title,
                        title,
                    )
                }
            },
            onClick = { if (title.isNotBlank()) doSearch(title, true) },
        ),
        textAlign = textAlign,
    )

    Spacer(modifier = Modifier.height(2.dp))

    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Phosphor.Regular.User,
            contentDescription = null,
            tint = secondaryColor,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = author?.takeIf { it.isNotBlank() }
                ?: stringResource(MR.strings.unknown_author),
            style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
            color = secondaryColor,
            modifier = Modifier
                .clickableNoIndication(
                    onLongClick = {
                        if (!author.isNullOrBlank()) {
                            haptics.contextClick()
                            context.copyToClipboard(
                                author,
                                author,
                            )
                        }
                    },
                    onClick = { if (!author.isNullOrBlank()) doSearch(author, true) },
                ),
            textAlign = textAlign,
        )
    }

    if (!artist.isNullOrBlank() && author != artist) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Phosphor.Regular.PaintBrush,
                contentDescription = null,
                tint = secondaryColor,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = artist,
                style = AppleTypography.subheadline,
                color = secondaryColor,
                modifier = Modifier
                    .clickableNoIndication(
                        onLongClick = {
                            haptics.contextClick()
                            context.copyToClipboard(artist, artist)
                        },
                        onClick = { doSearch(artist, true) },
                    ),
                textAlign = textAlign,
            )
        }
    }

    Spacer(modifier = Modifier.height(2.dp))

    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = when (status) {
                SManga.ONGOING.toLong() -> Phosphor.Regular.Clock
                SManga.COMPLETED.toLong() -> Phosphor.Regular.Checks
                SManga.LICENSED.toLong() -> Phosphor.Regular.CurrencyDollar
                SManga.PUBLISHING_FINISHED.toLong() -> Phosphor.Regular.Check
                SManga.CANCELLED.toLong() -> Phosphor.Regular.X
                SManga.ON_HIATUS.toLong() -> Phosphor.Regular.Pause
                else -> Phosphor.Regular.Prohibit
            },
            contentDescription = null,
            tint = secondaryColor,
            modifier = Modifier
                .padding(end = 4.dp)
                .size(15.dp),
        )
        ProvideTextStyle(AppleTypography.footnote.copy(color = secondaryColor)) {
            Text(
                text = when (status) {
                    SManga.ONGOING.toLong() -> stringResource(MR.strings.ongoing)
                    SManga.COMPLETED.toLong() -> stringResource(MR.strings.completed)
                    SManga.LICENSED.toLong() -> stringResource(MR.strings.licensed)
                    SManga.PUBLISHING_FINISHED.toLong() -> stringResource(MR.strings.publishing_finished)
                    SManga.CANCELLED.toLong() -> stringResource(MR.strings.cancelled)
                    SManga.ON_HIATUS.toLong() -> stringResource(MR.strings.on_hiatus)
                    else -> stringResource(MR.strings.unknown)
                },
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            DotSeparatorText()
            if (isStubSource) {
                Icon(
                    imageVector = Phosphor.Regular.Warning,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(15.dp),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
            val sourcePreferences = remember { context.appGraph.sourcePreferences }
            Text(
                text = source.getNameForMangaInfo(sourcePreferences),
                modifier = Modifier.clickableNoIndication {
                    doSearch(source.query(), false)
                },
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

private fun MangaSource.query(): String = """src:"$name" lang:$lang""".takeIf { name.isNotBlank() } ?: "srcid:$id"

@Composable
private fun descriptionAnnotator(loadImages: Boolean, linkStyle: SpanStyle) = remember(loadImages, linkStyle) {
    markdownAnnotator(
        annotate = { content, child ->
            if (!loadImages && child.type == MarkdownElementTypes.IMAGE) {
                val inlineLink = child.findChildOfType(MarkdownElementTypes.INLINE_LINK)

                val url = inlineLink?.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)
                    ?.getUnescapedTextInNode(content)
                    ?: inlineLink?.findChildOfType(MarkdownElementTypes.AUTOLINK)
                        ?.findChildOfType(MarkdownTokenTypes.AUTOLINK)
                        ?.getUnescapedTextInNode(content)
                    ?: return@markdownAnnotator false

                val textNode = inlineLink?.findChildOfType(MarkdownElementTypes.LINK_TITLE)
                    ?: inlineLink?.findChildOfType(MarkdownElementTypes.LINK_TEXT)
                val altText = textNode?.findChildOfType(MarkdownTokenTypes.TEXT)
                    ?.getUnescapedTextInNode(content).orEmpty()

                withLink(LinkAnnotation.Url(url = url)) {
                    pushStyle(linkStyle)
                    appendInlineContent(MARKDOWN_INLINE_IMAGE_TAG)
                    append(altText)
                    pop()
                }

                return@markdownAnnotator true
            }

            if (child.type in DISALLOWED_MARKDOWN_TYPES) {
                append(content.substring(child.startOffset, child.endOffset))
                return@markdownAnnotator true
            }

            false
        },
        config = markdownAnnotatorConfig(
            eolAsNewLine = true,
        ),
    )
}

@Composable
private fun MangaSummary(
    description: String,
    notes: String,
    expanded: Boolean,
    onEditNotesClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val preferences = remember { context.appGraph.uiPreferences }
    val loadImages = remember { preferences.imagesInDescription.get() }
    val appleColors = LocalAppleColors.current
    val reduceMotion = LocalAppleAccessibility.current.reduceMotion

    val animProgress by animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = if (reduceMotion) {
            snap()
        } else {
            appleSpring(response = 0.35f, damping = 1.0f)
        },
        label = "summary",
    )
    var infoHeight by remember { mutableIntStateOf(0) }
    Layout(
        modifier = modifier.clipToBounds(),
        contents = listOf(
            {
                Text(
                    // Shows at least 3 lines if no notes
                    // when there are notes show 6
                    text = if (notes.isBlank()) "\n\n" else "\n\n\n\n\n",
                    style = AppleTypography.callout,
                )
            },
            {
                Column(
                    modifier = Modifier.onSizeChanged { size ->
                        infoHeight = size.height
                    },
                ) {
                    MangaNotesSection(
                        content = notes,
                        expanded = expanded,
                        onEditNotes = onEditNotesClicked,
                    )
                    SelectionContainer {
                        MarkdownRender(
                            content = description,
                            annotator = descriptionAnnotator(
                                loadImages = loadImages,
                                linkStyle = getMarkdownLinkStyle().toSpanStyle(),
                            ),
                            loadImages = loadImages,
                        )
                    }
                }
            },
            {
                val colors = listOf(Color.Transparent, appleColors.groupedBackground)
                Box(
                    modifier = Modifier.background(Brush.verticalGradient(colors = colors)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Phosphor.Regular.CaretDown,
                        contentDescription = stringResource(
                            if (expanded) MR.strings.manga_info_collapse else MR.strings.manga_info_expand,
                        ),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .background(Brush.radialGradient(colors = colors.asReversed()))
                            .rotate(180f * animProgress),
                    )
                }
            },
        ),
    ) { (shrunk, actual, scrim), constraints ->
        val shrunkHeight = shrunk.single()
            .measure(constraints)
            .height
        val heightDelta = (infoHeight - shrunkHeight).coerceAtLeast(0)
        val scrimHeight = 24.dp.roundToPx()

        val actualPlaceable = actual.single()
            .measure(constraints)
        val scrimPlaceable = scrim.single()
            .measure(Constraints.fixed(width = constraints.maxWidth, height = scrimHeight))

        val currentHeight = shrunkHeight + ((heightDelta + scrimHeight) * animProgress).roundToInt()
        layout(constraints.maxWidth, currentHeight) {
            actualPlaceable.place(0, 0)

            val scrimY = currentHeight - scrimHeight
            scrimPlaceable.place(0, scrimY)
        }
    }
}

@Composable
private fun TagsChip(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 32.dp)
            .applePressable(
                pressedScale = 0.95f,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Capsule)
            .background(color = appleColors.secondaryGroupedBackground, shape = AppleShapes.Capsule)
            .border(
                width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                color = appleColors.separator,
                shape = AppleShapes.Capsule,
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppleTypography.caption1,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun RowScope.MangaActionButton(
    title: String,
    icon: ImageVector,
    color: Color,
    active: Boolean,
    onClick: () -> Unit,
    badgeCount: Int? = null,
    onLongClick: (() -> Unit)? = null,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    val containerColor by animateColorAsState(
        targetValue = if (active) {
            appleColors.accent.copy(alpha = if (appleColors.isDark) 0.18f else 0.12f)
        } else {
            appleColors.secondaryGroupedBackground
        },
        animationSpec = tween(durationMillis = 150),
        label = "actionTileContainer",
    )
    val borderColor = if (active) {
        appleColors.accent.copy(alpha = if (accessibility.increaseContrast) 0.70f else 0.30f)
    } else {
        appleColors.separator.copy(alpha = if (accessibility.increaseContrast) 0.85f else 0.5f)
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 64.dp)
            .applePressable(
                pressedScale = 0.95f,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Medium)
            .background(color = containerColor, shape = AppleShapes.Medium)
            .border(
                width = if (accessibility.increaseContrast) 1.dp else 0.5.dp,
                color = borderColor,
                shape = AppleShapes.Medium,
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
                onLongClick = onLongClick?.let { longClick ->
                    {
                        haptics.contextClick()
                        longClick()
                    }
                },
            )
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp),
            )
            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(AppleShapes.Capsule)
                        .background(appleColors.accent, AppleShapes.Capsule)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = AppleTypography.caption2.tabular(),
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = title,
            color = color,
            style = AppleTypography.caption1,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
