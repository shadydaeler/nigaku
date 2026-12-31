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

package eu.kanade.tachiyomi.ui.player.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.framework.CastButtonFactory
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.cast.CustomCastThemeFactory
import eu.kanade.tachiyomi.ui.player.cast.components.CastButton
import eu.kanade.tachiyomi.ui.player.controls.components.AutoPlaySwitch
import eu.kanade.tachiyomi.ui.player.controls.components.ControlsButton
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.automirrored.PaperPlaneRight
import mihon.icons.phosphor.regular.DotsThreeVertical
import mihon.icons.phosphor.regular.HighDefinition
import mihon.icons.phosphor.regular.MusicNote
import mihon.icons.phosphor.regular.Subtitles
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.appleSmokedGlass
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TopRightPlayerControls(
    // auto-play
    autoPlayEnabled: Boolean,
    onToggleAutoPlay: (Boolean) -> Unit,

    // subtitles
    onSubtitlesClick: () -> Unit,
    onSubtitlesLongClick: () -> Unit,

    // audio
    onAudioClick: () -> Unit,
    onAudioLongClick: () -> Unit,

    // video
    onQualityClick: () -> Unit,
    isEpisodeOnline: Boolean?,

    // more
    onMoreClick: () -> Unit,
    onMoreLongClick: () -> Unit,

    // cast
    castState: CastManager.CastState,
    onCastClick: () -> Unit,
    isCastEnabled: () -> Boolean,
    /** The Google Cast SDK's own route button; the direct backend uses [CastButton] and the cast sheet. */
    useGoogleCastButton: Boolean,
    onSendToCastClick: () -> Unit,
    isSendingToCast: Boolean,

    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .appleSmokedGlass(shape = AppleShapes.Capsule, alpha = 0.68f)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        AutoPlaySwitch(
            isChecked = autoPlayEnabled,
            onToggleAutoPlay = onToggleAutoPlay,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        if (isCastEnabled() && !useGoogleCastButton) {
            CastButton(
                castState = castState,
                onClick = onCastClick,
            )
        } else if (isCastEnabled()) {
            AndroidView(
                factory = { ctx ->
                    MediaRouteButton(ctx).apply {
                        CastButtonFactory.setUpMediaRouteButton(ctx, this)
                        dialogFactory = CustomCastThemeFactory()
                    }
                },
                modifier = Modifier.padding(horizontal = 4.dp),
            )
            // The SDK's dialog has no way to resend, and the cast sheet only opens for the direct backend.
            if (castState == CastManager.CastState.CONNECTED) {
                ControlsButton(
                    icon = Phosphor.AutoMirrored.PaperPlaneRight,
                    title = stringResource(TLMR.strings.action_cast),
                    onClick = onSendToCastClick,
                    horizontalSpacing = 8.dp,
                    enabled = !isSendingToCast,
                )
            }
        }
        ControlsButton(
            icon = Phosphor.Regular.Subtitles,
            title = stringResource(AYMR.strings.pref_player_subtitle),
            onClick = onSubtitlesClick,
            onLongClick = onSubtitlesLongClick,
            horizontalSpacing = 8.dp,
        )
        ControlsButton(
            icon = Phosphor.Regular.MusicNote,
            title = stringResource(AYMR.strings.pref_player_audio),
            onClick = onAudioClick,
            onLongClick = onAudioLongClick,
            horizontalSpacing = 8.dp,
        )
        if (isEpisodeOnline == true) {
            ControlsButton(
                icon = Phosphor.Regular.HighDefinition,
                title = stringResource(TLMR.strings.pref_converted_quality),
                onClick = onQualityClick,
                onLongClick = onQualityClick,
                horizontalSpacing = 8.dp,
            )
        }
        ControlsButton(
            icon = Phosphor.Regular.DotsThreeVertical,
            title = stringResource(AYMR.strings.player_sheets_more_title),
            onClick = onMoreClick,
            onLongClick = onMoreLongClick,
            horizontalSpacing = 8.dp,
        )
    }
}
