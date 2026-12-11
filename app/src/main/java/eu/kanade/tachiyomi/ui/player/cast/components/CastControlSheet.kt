import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.ui.player.CastManager
import eu.kanade.tachiyomi.ui.player.PlayerViewModel
import eu.kanade.tachiyomi.ui.player.cast.components.CastPlayerDialog
import eu.kanade.tachiyomi.ui.player.cast.components.CastQualityDialog
import eu.kanade.tachiyomi.ui.player.cast.components.QueueItemRow
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.i18n.stringResource

@SuppressLint("StateFlowValueCalledInComposition")
@Composable
fun CastControlSheet(
    castManager: CastManager,
    viewModel: PlayerViewModel,
    onDismissRequest: () -> Unit,
) {
    var showQualityDialog by remember { mutableStateOf(false) }
    var showQueueDialog by remember { mutableStateOf(false) }
    var showPlayerDialog by remember { mutableStateOf(false) }
    val queueItems by castManager.queueItems.collectAsState()
    val haptics = currentAppleHaptics()
    val itemInteraction = remember { MutableInteractionSource() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AppleGroupedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = AppleShapes.Large,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .applePressable(
                        pressedScale = 0.98f,
                        interactionSource = itemInteraction,
                    )
                    .clickable(
                        interactionSource = itemInteraction,
                        indication = null,
                        onClick = {
                            haptics.lightImpact()
                            showPlayerDialog = true
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = viewModel.mediaTitle.value,
                    style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }

        AppleInsetDivider(startIndent = 0.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilledTonalButton(
                onClick = {
                    haptics.lightImpact()
                    showQualityDialog = true
                },
                modifier = Modifier
                    .weight(1f)
                    .applePressable(0.96f),
            ) {
                Text(stringResource(TLMR.strings.title_cast_quality))
            }
            FilledTonalButton(
                onClick = {
                    haptics.lightImpact()
                    showQueueDialog = true
                },
                modifier = Modifier
                    .weight(1f)
                    .applePressable(0.96f),
            ) {
                Text(stringResource(TLMR.strings.cast_queue_title))
            }
        }

        if (queueItems.isNotEmpty()) {
            Text(
                text = stringResource(TLMR.strings.queue),
                style = AppleTypography.headline,
                modifier = Modifier.padding(vertical = 4.dp),
            )
            LazyColumn {
                items(queueItems) { item ->
                    QueueItemRow(
                        item = item,
                        castManager = castManager,
                    )
                }
            }
        }
    }

    if (showQualityDialog) {
        CastQualityDialog(
            viewModel = viewModel,
            castManager = castManager,
            onDismiss = { showQualityDialog = false },
        )
    }

    if (showPlayerDialog) {
        CastPlayerDialog(
            castManager = castManager,
            onDismiss = { showPlayerDialog = false },
        )
    }
}
