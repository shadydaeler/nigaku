package eu.kanade.presentation.more.settings.screen.player.editor.codeeditor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.zacsweers.metrox.viewmodel.assistedMetroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.AppBarActions
import eu.kanade.presentation.more.settings.screen.player.editor.components.UnsavedChangesDialog
import kotlinx.collections.immutable.persistentListOf
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Code
import mihon.icons.materialsymbols.rounded.Save
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.DISABLED_ALPHA
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.EmptyScreen
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun CodeEditScreen(filePath: String) {
    val navigator = LocalNavigator.current
    val screenModel = assistedMetroViewModel<CodeEditScreenModel, CodeEditScreenModel.Factory> {
        create(filePath)
    }

    val state by screenModel.state.collectAsState()
    val dialogShown by screenModel.dialogShown.collectAsState()
    val hasModified by screenModel.hasModified.collectAsState()
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()
    val undoStack = remember(filePath) { mutableStateListOf<TextFieldValue>() }

    BackHandler(enabled = hasModified) {
        screenModel.showDialog(CodeEditDialogs.GoBack)
    }

    when (dialogShown) {
        null -> {}

        CodeEditDialogs.GoBack -> {
            UnsavedChangesDialog(
                onDismissRequest = screenModel::dismissDialog,
                onConfirm = { navigator.pop() },
            )
        }
    }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                navigateUp = {
                    if (hasModified) {
                        screenModel.showDialog(CodeEditDialogs.GoBack)
                    } else {
                        navigator.pop()
                    }
                },
                titleContent = {
                    Text(
                        text = filePath.substringAfter("/"),
                        style = AppleTypography.headline,
                    )
                },
                actions = {
                    AppBarActions(
                        actions = persistentListOf(
                            AppBar.Action(
                                title = stringResource(MR.strings.action_save),
                                icon = Icons.Outlined.Save,
                                onClick = {
                                    haptics.confirm()
                                    screenModel.save()
                                },
                                enabled = hasModified,
                            ),
                        ),
                    )
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        when (state) {
            CodeEditScreenState.Loading -> {
                LoadingScreen()
            }

            is CodeEditScreenState.Error -> {
                EmptyScreen(
                    message = (state as CodeEditScreenState.Error).throwable.message ?: "Unknown exception",
                )
            }

            is CodeEditScreenState.Success -> {
                val successState = state as CodeEditScreenState.Success
                Box(modifier = Modifier.fillMaxSize()) {
                    CodeEditorContent(
                        state = successState,
                        contentPadding = contentPadding,
                        onEdit = { updated ->
                            if (updated.text != successState.content.text) {
                                if (undoStack.size >= MAX_UNDO_HISTORY) {
                                    undoStack.removeAt(0)
                                }
                                undoStack.add(successState.content)
                            }
                            screenModel.onEdit(updated)
                        },
                    )

                    FloatingCodeActionPill(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .imePadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        canUndo = undoStack.isNotEmpty(),
                        canSave = hasModified,
                        onUndo = {
                            val previous = undoStack.removeLastOrNull() ?: return@FloatingCodeActionPill
                            haptics.lightImpact()
                            screenModel.onEdit(previous)
                        },
                        onFormat = {
                            val formatted = formatEditorText(successState.content.text)
                            if (formatted != successState.content.text) {
                                haptics.contextClick()
                                if (undoStack.size >= MAX_UNDO_HISTORY) {
                                    undoStack.removeAt(0)
                                }
                                undoStack.add(successState.content)
                                val clampedCursor = successState.content.selection.start.coerceIn(0, formatted.length)
                                screenModel.onEdit(
                                    TextFieldValue(
                                        text = formatted,
                                        selection = TextRange(clampedCursor),
                                    ),
                                )
                            }
                        },
                        onSave = {
                            haptics.confirm()
                            screenModel.save()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CodeEditorContent(
    state: CodeEditScreenState.Success,
    contentPadding: PaddingValues,
    onEdit: (TextFieldValue) -> Unit,
) {
    val layoutDirection = LocalLayoutDirection.current
    val appleColors = LocalAppleColors.current

    val focusRequester = remember { FocusRequester() }
    var lineCount by remember { mutableIntStateOf(1) }

    val codeStyle = TextStyle(
        color = MaterialTheme.colorScheme.onSurface,
        fontFamily = FontFamily.Monospace,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    )

    AppleGroupedCard(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = contentPadding.calculateLeftPadding(layoutDirection) + 12.dp,
                end = contentPadding.calculateRightPadding(layoutDirection) + 12.dp,
                top = contentPadding.calculateTopPadding() + 8.dp,
                bottom = contentPadding.calculateBottomPadding() + 12.dp,
            ),
        shape = AppleShapes.Medium,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(bottom = 76.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .heightIn(min = 240.dp),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                BasicTextField(
                    modifier = Modifier
                        .background(appleColors.tertiaryGroupedBackground)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp, vertical = 12.dp)
                        .width((10.dp * lineCount.toString().length).coerceAtLeast(22.dp)),
                    value = IntRange(1, lineCount).joinToString(separator = "\n"),
                    readOnly = true,
                    textStyle = codeStyle.tabular().copy(
                        color = codeStyle.color.copy(alpha = DISABLED_ALPHA),
                        textAlign = TextAlign.End,
                    ),
                    onValueChange = {},
                )

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(appleColors.separator),
                )

                BasicTextField(
                    modifier = Modifier
                        .focusRequester(focusRequester)
                        .weight(1f)
                        .fillMaxHeight()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    value = state.content,
                    onValueChange = { onEdit(it) },
                    onTextLayout = { result ->
                        lineCount = result.lineCount
                    },
                    textStyle = codeStyle,
                    cursorBrush = SolidColor(appleColors.accent),
                )
            }
        }
    }

    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }
}

@Composable
private fun FloatingCodeActionPill(
    canUndo: Boolean,
    canSave: Boolean,
    onUndo: () -> Unit,
    onFormat: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val appleColors = LocalAppleColors.current

    Row(
        modifier = modifier
            .appleGlass(
                tier = AppleGlassTier.Capsule,
                shape = AppleShapes.Capsule,
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CodePillAction(
            icon = Icons.AutoMirrored.Rounded.Undo,
            label = "Undo",
            enabled = canUndo,
            tint = MaterialTheme.colorScheme.onSurface,
            onClick = onUndo,
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(20.dp)
                .background(appleColors.separator),
        )
        CodePillAction(
            icon = MaterialSymbols.Rounded.Code,
            label = "Format",
            enabled = true,
            tint = MaterialTheme.colorScheme.onSurface,
            onClick = onFormat,
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(20.dp)
                .background(appleColors.separator),
        )
        CodePillAction(
            icon = MaterialSymbols.Rounded.Save,
            label = stringResource(MR.strings.action_save),
            enabled = canSave,
            tint = if (canSave) appleColors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
            showLabel = true,
            onClick = onSave,
        )
    }
}

@Composable
private fun CodePillAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    tint: Color,
    onClick: () -> Unit,
    showLabel: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
            .applePressable(
                pressedScale = 0.94f,
                enabled = enabled,
                interactionSource = interactionSource,
            )
            .clip(AppleShapes.Capsule)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .alpha(if (enabled) 1f else 0.38f)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = if (showLabel) null else label,
            tint = tint,
            modifier = Modifier.size(18.dp),
        )
        if (showLabel) {
            Text(
                text = label,
                style = AppleTypography.subheadline.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1,
            )
        }
    }
}

private fun formatEditorText(raw: String): String {
    val normalized = raw
        .replace("\r\n", "\n")
        .replace("\t", "    ")
        .lines()
        .joinToString("\n") { it.trimEnd() }
    return normalized.replace(Regex("\n{3,}"), "\n\n")
}

private const val MAX_UNDO_HISTORY = 50
