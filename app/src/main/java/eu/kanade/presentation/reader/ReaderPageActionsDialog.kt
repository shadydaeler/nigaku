package eu.kanade.presentation.reader

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AdaptiveSheet
import eu.kanade.tachiyomi.source.model.Page
import eu.kanade.tachiyomi.ui.reader.model.ReaderPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.ContentCopy
import mihon.icons.materialsymbols.rounded.Photo
import mihon.icons.materialsymbols.rounded.Save
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGlassIconButton
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@Composable
@Suppress("ParameterNaming", "LongMethod")
fun ReaderPageActionsDialog(
    onDismissRequest: () -> Unit,
    // SY -->
    onSetAsCover: (useExtraPage: Boolean) -> Unit,
    onShare: (copy: Boolean, useExtraPage: Boolean) -> Unit,
    onSave: (useExtraPage: Boolean) -> Unit,
    onShareCombined: (copy: Boolean) -> Unit,
    onSaveCombined: () -> Unit,
    hasExtraPage: Boolean,
    // SY <--
    page: ReaderPage? = null,
    extraPage: ReaderPage? = null,
    mangaTitle: String? = null,
    chapterTitle: String? = null,
) {
    var showSetCoverDialog by remember { mutableStateOf(false) }
    // SY -->
    var useExtraPage by remember { mutableStateOf(false) }
    // SY <--
    val appleColors = LocalAppleColors.current

    AdaptiveSheet(onDismissRequest = onDismissRequest) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ShareSheetPreviewHeader(
                page = page,
                extraPage = extraPage,
                hasExtraPage = hasExtraPage,
                mangaTitle = mangaTitle,
                chapterTitle = chapterTitle,
                onClose = onDismissRequest,
            )

            AppleInsetDivider(startIndent = 0.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(appleColors.groupedBackground)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShareActionTile(
                        modifier = Modifier.weight(1f),
                        title = stringResource(
                            if (hasExtraPage) {
                                TLMR.strings.action_set_first_page_cover
                            } else {
                                MR.strings.set_as_cover
                            },
                        ),
                        icon = MaterialSymbols.Rounded.Photo,
                        onClick = {
                            useExtraPage = false
                            showSetCoverDialog = true
                        },
                    )
                    ShareActionTile(
                        modifier = Modifier.weight(1f),
                        title = stringResource(MR.strings.action_copy_to_clipboard),
                        icon = MaterialSymbols.Rounded.ContentCopy,
                        onClick = {
                            onShare(true, false)
                            onDismissRequest()
                        },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ShareActionTile(
                        modifier = Modifier.weight(1f),
                        title = stringResource(
                            if (hasExtraPage) {
                                TLMR.strings.action_share_first_page
                            } else {
                                MR.strings.action_share
                            },
                        ),
                        icon = MaterialSymbols.Rounded.Share,
                        onClick = {
                            onShare(false, false)
                            onDismissRequest()
                        },
                    )
                    ShareActionTile(
                        modifier = Modifier.weight(1f),
                        title = stringResource(
                            if (hasExtraPage) {
                                TLMR.strings.action_save_first_page
                            } else {
                                MR.strings.action_save
                            },
                        ),
                        icon = MaterialSymbols.Rounded.Save,
                        onClick = {
                            onSave(false)
                            onDismissRequest()
                        },
                    )
                }

                if (hasExtraPage) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ShareActionTile(
                            modifier = Modifier.weight(1f),
                            title = stringResource(TLMR.strings.action_set_second_page_cover),
                            icon = MaterialSymbols.Rounded.Photo,
                            onClick = {
                                useExtraPage = true
                                showSetCoverDialog = true
                            },
                        )
                        ShareActionTile(
                            modifier = Modifier.weight(1f),
                            title = stringResource(TLMR.strings.action_share_second_page),
                            icon = MaterialSymbols.Rounded.Share,
                            onClick = {
                                onShare(false, true)
                                onDismissRequest()
                            },
                        )
                        ShareActionTile(
                            modifier = Modifier.weight(1f),
                            title = stringResource(TLMR.strings.action_save_second_page),
                            icon = MaterialSymbols.Rounded.Save,
                            onClick = {
                                onSave(true)
                                onDismissRequest()
                            },
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ShareActionTile(
                            modifier = Modifier.weight(1f),
                            title = stringResource(TLMR.strings.action_share_combined_page),
                            icon = MaterialSymbols.Rounded.Share,
                            onClick = {
                                onShareCombined(false)
                                onDismissRequest()
                            },
                        )
                        ShareActionTile(
                            modifier = Modifier.weight(1f),
                            title = stringResource(TLMR.strings.action_save_combined_page),
                            icon = MaterialSymbols.Rounded.Save,
                            onClick = {
                                onSaveCombined()
                                onDismissRequest()
                            },
                        )
                    }
                }
            }
        }
    }

    if (showSetCoverDialog) {
        SetCoverDialog(
            onConfirm = {
                // SY -->
                onSetAsCover(useExtraPage)
                showSetCoverDialog = false
                useExtraPage = false
                // SY <--
            },
            onDismiss = { showSetCoverDialog = false },
        )
    }
}

@Composable
private fun ShareSheetPreviewHeader(
    page: ReaderPage?,
    extraPage: ReaderPage?,
    hasExtraPage: Boolean,
    mangaTitle: String?,
    chapterTitle: String?,
    onClose: () -> Unit,
) {
    val firstThumbnail by rememberPagePreviewBitmap(page)
    val secondThumbnail by rememberPagePreviewBitmap(extraPage)
    val pageLabel = when {
        page != null && extraPage != null -> stringResource(
            MR.strings.page_format,
            "${page.number}–${extraPage.number}",
        )

        page != null -> stringResource(MR.strings.page_format, page.number.toString())

        else -> null
    }
    val subtitleText = listOfNotNull(chapterTitle, pageLabel)
        .filter { it.isNotBlank() }
        .joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (hasExtraPage) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                PagePreviewThumbnail(
                    bitmap = firstThumbnail,
                    modifier = Modifier.size(width = 36.dp, height = 52.dp),
                )
                PagePreviewThumbnail(
                    bitmap = secondThumbnail,
                    modifier = Modifier.size(width = 36.dp, height = 52.dp),
                )
            }
        } else {
            PagePreviewThumbnail(
                bitmap = firstThumbnail,
                modifier = Modifier.size(width = 44.dp, height = 60.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = mangaTitle ?: pageLabel ?: stringResource(MR.strings.action_share),
                style = AppleTypography.headline,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitleText.isNotBlank()) {
                Text(
                    text = subtitleText,
                    style = AppleTypography.footnote,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        AppleGlassIconButton(
            onClick = onClose,
            size = 34.dp,
        ) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Close,
                contentDescription = stringResource(MR.strings.action_close),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun PagePreviewThumbnail(
    bitmap: ImageBitmap?,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    Box(
        modifier = modifier
            .clip(AppleShapes.Medium)
            .background(appleColors.tertiaryGroupedBackground, AppleShapes.Medium)
            .border(0.5.dp, appleColors.separator, AppleShapes.Medium),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Icon(
                imageVector = MaterialSymbols.Rounded.Photo,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun rememberPagePreviewBitmap(page: ReaderPage?) = produceState<ImageBitmap?>(
    initialValue = null,
    key1 = page,
) {
    value = withContext(Dispatchers.IO) {
        if (page == null || page.status != Page.State.READY) return@withContext null
        val streamProvider = page.stream ?: return@withContext null
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            streamProvider().use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > 256) {
                sampleSize *= 2
            }
            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            streamProvider().use {
                BitmapFactory.decodeStream(it, null, decodeOptions)?.asImageBitmap()
            }
        } catch (_: Throwable) {
            null
        }
    }
}

@Composable
private fun ShareActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .applePressable(
                pressedScale = 0.95f,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Medium)
            .background(appleColors.secondaryGroupedBackground, AppleShapes.Medium)
            .then(
                if (accessibility.increaseContrast) {
                    Modifier.border(1.dp, appleColors.separator, AppleShapes.Medium)
                } else {
                    Modifier
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.lightImpact()
                    onClick()
                },
            )
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = appleColors.accent,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = AppleTypography.caption1.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SetCoverDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    AlertDialog(
        shape = AppleShapes.Dialog,
        text = {
            Text(
                text = stringResource(MR.strings.confirm_set_image_as_cover),
                style = AppleTypography.body,
            )
        },
        confirmButton = {
            ApplePillButton(
                onClick = onConfirm,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(MR.strings.action_ok),
                    style = AppleTypography.subheadline,
                )
            }
        },
        dismissButton = {
            ApplePillButton(
                onClick = onDismiss,
                containerColor = appleColors.tertiaryGroupedBackground,
                contentColor = MaterialTheme.colorScheme.onSurface,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
            ) {
                Text(
                    text = stringResource(MR.strings.action_cancel),
                    style = AppleTypography.subheadline,
                )
            }
        },
        onDismissRequest = onDismiss,
    )
}
