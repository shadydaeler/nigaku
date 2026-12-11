package eu.kanade.presentation.more.settings.screen.debug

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.tachiyomi.data.backup.models.Backup
import eu.kanade.tachiyomi.util.system.copyToClipboard
import kotlinx.serialization.protobuf.schema.ProtoBufSchemaGenerator
import mihon.core.navigation.BackupSchemaRoute
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.ContentCopy
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun BackupSchemaScreen() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    val schema = remember {
        ProtoBufSchemaGenerator.generateSchemaText(
            Backup.serializer().descriptor,
        )
    }
    val lineNumbers = remember(schema) {
        val count = schema.lineSequence().count().coerceAtLeast(1)
        (1..count).joinToString("\n")
    }
    val lineCount = remember(schema) { schema.lineSequence().count() }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = {
            AppBar(
                title = BackupSchemaRoute.TITLE,
                navigateUp = navigator::pop,
                actions = {
                    AppBarActions(
                        listOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_copy_to_clipboard),
                                icon = MaterialSymbols.Rounded.ContentCopy,
                                onClick = {
                                    haptics.contextClick()
                                    context.copyToClipboard(BackupSchemaRoute.TITLE, schema)
                                },
                            ),
                        ),
                    )
                },
                scrollBehavior = it,
            )
        },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(contentPadding)
                .padding(PaddingValues(horizontal = 16.dp, vertical = 12.dp)),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppleGroupedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = AppleShapes.Medium,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Protobuf Schema",
                        style = AppleTypography.subheadline,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Box(
                        modifier = Modifier
                            .clip(AppleShapes.Capsule)
                            .background(appleColors.accent.copy(alpha = 0.14f), AppleShapes.Capsule)
                            .padding(horizontal = 9.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "$lineCount lines",
                            style = AppleTypography.caption1.tabular(),
                            color = appleColors.accent,
                        )
                    }
                }

                AppleInsetDivider(startIndent = 0.dp)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                ) {
                    Text(
                        text = lineNumbers,
                        style = AppleTypography.footnote.tabular().copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            textAlign = TextAlign.End,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 12.dp, end = 10.dp),
                    )
                    SelectionContainer {
                        Text(
                            text = schema,
                            softWrap = false,
                            style = AppleTypography.footnote.copy(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                                .padding(end = 14.dp),
                        )
                    }
                }
            }
        }
    }
}
