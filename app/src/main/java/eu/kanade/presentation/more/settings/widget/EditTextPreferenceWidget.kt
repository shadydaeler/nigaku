package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Cancel
import mihon.icons.materialsymbols.rounded.Error
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.AlertDialogContent
import tachiyomi.presentation.core.components.material.TextButton
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun EditTextPreferenceWidget(
    title: String,
    subtitle: String?,
    dialogSubtitle: String? = null,
    icon: ImageVector?,
    value: String,
    onConfirm: suspend (String) -> Boolean,
    singleLine: Boolean = true,
    canBeBlank: Boolean = false,
    formatSubtitle: Boolean = true,
    validate: (String) -> Boolean = { true },
    errorMessage: @Composable ((String) -> String)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    var isDialogShown by remember { mutableStateOf(false) }

    TextPreferenceWidget(
        title = title,
        subtitle = if (formatSubtitle) subtitle?.format(value) else subtitle,
        icon = icon,
        onPreferenceClick = { isDialogShown = true },
    )

    if (isDialogShown) {
        val scope = rememberCoroutineScope()
        val haptics = currentAppleHaptics()
        val onDismissRequest = { isDialogShown = false }
        var textFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
            mutableStateOf(TextFieldValue(value))
        }
        val isError = (textFieldValue.text.isBlank() && !canBeBlank) || !validate(textFieldValue.text)

        BasicAlertDialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                usePlatformDefaultWidth = true,
            ),
        ) {
            AlertDialogContent(
                title = { Text(text = title) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (dialogSubtitle != null) {
                            Text(
                                text = dialogSubtitle,
                                style = AppleTypography.footnote,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 12.dp),
                            )
                        }
                        OutlinedTextField(
                            value = textFieldValue,
                            onValueChange = { textFieldValue = it },
                            shape = AppleShapes.Medium,
                            trailingIcon = {
                                if (isError) {
                                    Icon(imageVector = MaterialSymbols.Rounded.Error, contentDescription = null)
                                } else {
                                    IconButton(
                                        onClick = {
                                            haptics.lightImpact()
                                            textFieldValue = TextFieldValue("")
                                        },
                                    ) {
                                        Icon(imageVector = MaterialSymbols.Rounded.Cancel, contentDescription = null)
                                    }
                                }
                            },
                            supportingText = {
                                if (!validate(textFieldValue.text) && errorMessage != null) {
                                    Text(errorMessage(textFieldValue.text))
                                }
                            },
                            keyboardOptions = keyboardOptions,
                            isError = isError,
                            singleLine = singleLine,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                buttons = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = {
                                haptics.lightImpact()
                                onDismissRequest()
                            },
                        ) {
                            Text(text = stringResource(MR.strings.action_cancel))
                        }
                        TextButton(
                            enabled =
                            textFieldValue.text != value &&
                                (textFieldValue.text.isNotBlank() || canBeBlank) &&
                                validate(textFieldValue.text),
                            onClick = {
                                scope.launch {
                                    if (onConfirm(textFieldValue.text)) {
                                        haptics.confirm()
                                        onDismissRequest()
                                    } else {
                                        haptics.reject()
                                    }
                                }
                            },
                        ) {
                            Text(text = stringResource(MR.strings.action_ok))
                        }
                    }
                },
            )
        }
    }
}
