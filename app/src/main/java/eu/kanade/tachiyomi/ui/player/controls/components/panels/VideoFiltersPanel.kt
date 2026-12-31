/*
 * Copyright 2024 Abdallah Mehiz
 * https://github.com/abdallahmehiz/mpvKt
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package eu.kanade.tachiyomi.ui.player.controls.components.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.constraintlayout.compose.ConstraintLayout
import eu.kanade.presentation.player.components.SliderItem
import eu.kanade.tachiyomi.ui.player.VideoFilters
import eu.kanade.tachiyomi.ui.player.controls.CARDS_MAX_WIDTH
import eu.kanade.tachiyomi.ui.player.controls.components.ControlsButton
import eu.kanade.tachiyomi.ui.player.controls.panelCardsColors
import eu.kanade.tachiyomi.ui.player.controls.playerPanelGlass
import `is`.xyz.mpv.MPV
import mihon.app.di.appGraph
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.Info
import mihon.icons.phosphor.regular.X
import tachiyomi.core.common.preference.deleteAndGet
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.padding
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.collectAsState

@Composable
fun VideoFiltersPanel(
    mpv: MPV,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ConstraintLayout(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.padding.medium),
    ) {
        val filtersCard = createRef()

        FiltersCard(
            Modifier.constrainAs(filtersCard) {
                linkTo(parent.top, parent.bottom, bias = 0.8f)
                end.linkTo(parent.end)
            },
            mpv = mpv,
            onClose = onDismissRequest,
        )
    }
}

@Composable
fun FiltersCard(
    modifier: Modifier = Modifier,
    mpv: MPV,
    onClose: () -> Unit,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val decoderPreferences = remember { context.appGraph.decoderPreferences }
    val haptics = currentAppleHaptics()

    Card(
        colors = panelCardsColors(),
        shape = AppleShapes.Large,
        modifier = modifier
            .widthIn(max = CARDS_MAX_WIDTH)
            .playerPanelGlass(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = MaterialTheme.padding.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                stringResource(AYMR.strings.player_sheets_filters_title),
                style = AppleTypography.title3,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.padding.extraSmall),
            ) {
                TextButton(
                    onClick = {
                        haptics.lightImpact()
                        VideoFilters.entries.forEach {
                            mpv.setPropertyInt(it.mpvProperty, it.preference(decoderPreferences).deleteAndGet())
                        }
                    },
                    modifier = Modifier.applePressable(0.95f),
                ) {
                    Text(text = stringResource(MR.strings.action_reset))
                }
                ControlsButton(Phosphor.Regular.X, onClose, title = stringResource(MR.strings.action_close))
            }
        }
        AppleInsetDivider(startIndent = 0.dp)
        LazyColumn {
            items(VideoFilters.entries) { filter ->
                val value by filter.preference(decoderPreferences).collectAsState()
                SliderItem(
                    label = stringResource(filter.titleRes),
                    value = value,
                    valueText = value.toString(),
                    onChange = {
                        filter.preference(decoderPreferences).set(it)
                        mpv.setPropertyInt(filter.mpvProperty, it)
                    },
                    max = 100,
                    min = -100,
                )
            }
            item {
                if (decoderPreferences.gpuNext().get()) return@item
                Column(
                    modifier = Modifier
                        .padding(MaterialTheme.padding.medium)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.padding.medium),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Icon(Phosphor.Regular.Info, null)
                    Text(
                        text = stringResource(AYMR.strings.player_sheets_filters_warning),
                        style = AppleTypography.footnote,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
