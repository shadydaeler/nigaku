package eu.kanade.tachiyomi.ui.more

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.core.net.toUri
import aniyomi.util.trimOrNull
import eu.kanade.presentation.components.AppBar
import eu.kanade.tachiyomi.ui.player.PlayerActivity
import eu.kanade.tachiyomi.ui.player.network.NetworkStreamRequest
import eu.kanade.tachiyomi.ui.player.network.NetworkStreamRequest.NetworkHeader
import kotlinx.coroutines.launch
import mihon.core.navigation.LocalNavigator
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.i18n.MR
import tachiyomi.i18n.tail.TLMR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.ApplePillButton
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.core.common.i18n.stringResource as coreStringResource

/**
 * Screen that allows users to launch arbitrary network streams inside the built-in player.
 */
@Composable
fun NetworkStreamScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val appleColors = LocalAppleColors.current
    val haptics = currentAppleHaptics()

    var url by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var subtitleUrl by rememberSaveable { mutableStateOf("") }
    var subtitleLabel by rememberSaveable { mutableStateOf("") }
    var referer by rememberSaveable { mutableStateOf("") }
    var userAgent by rememberSaveable { mutableStateOf("") }
    var headersRaw by rememberSaveable { mutableStateOf("") }

    val isUrlValid = remember(url) { url.isValidStreamUrl() }
    val isSubtitleValid = remember(subtitleUrl) {
        subtitleUrl.isBlank() || subtitleUrl.isValidStreamUrl()
    }
    val canPlay = isUrlValid && isSubtitleValid

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBarScrollBehavior = scrollBehavior,
        topBar = { behavior ->
            AppBar(
                title = stringResource(TLMR.strings.network_stream),
                navigateUp = navigator::pop,
                scrollBehavior = behavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { contentPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NetworkSectionHeader(title = stringResource(TLMR.strings.network_stream))
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        OutlinedTextField(
                            value = url,
                            onValueChange = { url = it },
                            shape = AppleShapes.Small,
                            label = { Text(stringResource(TLMR.strings.network_stream_url_label)) },
                            placeholder = { Text(stringResource(TLMR.strings.network_stream_url_placeholder)) },
                            isError = url.isNotBlank() && !isUrlValid,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next,
                                keyboardType = KeyboardType.Uri,
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (url.isNotBlank() && !isUrlValid) {
                            Text(
                                text = stringResource(TLMR.strings.network_stream_invalid_url),
                                color = appleColors.destructive,
                                style = AppleTypography.caption1,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }

                    AppleInsetDivider(startIndent = 16.dp)

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        shape = AppleShapes.Small,
                        label = { Text(stringResource(TLMR.strings.network_stream_title_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        OutlinedTextField(
                            value = subtitleUrl,
                            onValueChange = { subtitleUrl = it },
                            shape = AppleShapes.Small,
                            label = { Text(stringResource(TLMR.strings.network_stream_subtitle_label)) },
                            singleLine = true,
                            isError = subtitleUrl.isNotBlank() && !isSubtitleValid,
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Next,
                                keyboardType = KeyboardType.Uri,
                            ),
                            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (subtitleUrl.isNotBlank() && !isSubtitleValid) {
                            Text(
                                text = stringResource(TLMR.strings.network_stream_invalid_subtitle),
                                color = appleColors.destructive,
                                style = AppleTypography.caption1,
                                modifier = Modifier.padding(top = 2.dp),
                            )
                        }
                    }

                    AppleInsetDivider(startIndent = 16.dp)

                    OutlinedTextField(
                        value = subtitleLabel,
                        onValueChange = { subtitleLabel = it },
                        shape = AppleShapes.Small,
                        label = { Text(stringResource(TLMR.strings.network_stream_subtitle_language_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                NetworkSectionHeader(title = stringResource(TLMR.strings.network_stream_headers_label))
                AppleGroupedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = AppleShapes.Medium,
                ) {
                    OutlinedTextField(
                        value = referer,
                        onValueChange = { referer = it },
                        shape = AppleShapes.Small,
                        label = { Text(stringResource(TLMR.strings.network_stream_referer_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next, keyboardType = KeyboardType.Uri),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )

                    AppleInsetDivider(startIndent = 16.dp)

                    OutlinedTextField(
                        value = userAgent,
                        onValueChange = { userAgent = it },
                        shape = AppleShapes.Small,
                        label = { Text(stringResource(TLMR.strings.network_stream_user_agent_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )

                    AppleInsetDivider(startIndent = 16.dp)

                    OutlinedTextField(
                        value = headersRaw,
                        onValueChange = { headersRaw = it },
                        shape = AppleShapes.Small,
                        label = { Text(stringResource(TLMR.strings.network_stream_headers_label)) },
                        placeholder = { Text(stringResource(TLMR.strings.network_stream_headers_hint)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(140.dp),
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Default,
                            keyboardType = KeyboardType.Text,
                        ),
                        textStyle = AppleTypography.footnote.copy(fontFamily = FontFamily.Monospace),
                    )
                }
            }

            ApplePillButton(
                onClick = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    val validationResult = parseHeaderLines(headersRaw)
                    val customHeaders = validationResult.fold(
                        onSuccess = { it.toMutableList() },
                        onFailure = { error ->
                            haptics.reject()
                            val message = if (error is HeaderFormatException) {
                                context.coreStringResource(
                                    TLMR.strings.network_stream_header_error,
                                    error.lineIndex + 1,
                                )
                            } else {
                                error.message ?: context.coreStringResource(MR.strings.internal_error)
                            }
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                            return@ApplePillButton
                        },
                    )

                    referer.trimOrNull()?.let { customHeaders.add(NetworkHeader("Referer", it)) }
                    userAgent.trimOrNull()?.let { customHeaders.add(NetworkHeader("User-Agent", it)) }

                    val trimmedUrl = url.trim()
                    val request = NetworkStreamRequest(
                        url = trimmedUrl,
                        title = title.ifBlank { trimmedUrl },
                        subtitleUrl = subtitleUrl.trimOrNull(),
                        subtitleLabel = subtitleLabel.trimOrNull(),
                        headers = customHeaders,
                    )

                    haptics.confirm()
                    context.startActivity(PlayerActivity.newStreamIntent(context, request))
                    navigator.pop()
                },
                enabled = canPlay,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Text(text = stringResource(TLMR.strings.network_stream_play))
            }

            Text(
                text = stringResource(TLMR.strings.network_stream_summary),
                style = AppleTypography.footnote,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                TextButton(
                    onClick = {
                        haptics.lightImpact()
                        url = ""
                        title = ""
                        subtitleUrl = ""
                        subtitleLabel = ""
                        referer = ""
                        userAgent = ""
                        headersRaw = ""
                    },
                ) {
                    Text(
                        text = stringResource(TLMR.strings.network_stream_reset),
                        style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
                        color = appleColors.destructive,
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = AppleTypography.footnote.copy(
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.04.em,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp),
    )
}

private fun String.isValidStreamUrl(): Boolean {
    if (isBlank()) return false
    val trimmed = trim()
    return runCatching { trimmed.toUri() }
        .mapCatching { uri ->
            val scheme = uri.scheme?.lowercase()
            when (scheme) {
                "http", "https", "rtmp", "rtsp", "ftp", "magnet", "file", "content" -> true
                else -> false
            }
        }
        .getOrDefault(false)
}

data class HeaderFormatException(val lineIndex: Int) : IllegalArgumentException()

private fun parseHeaderLines(raw: String): Result<List<NetworkHeader>> {
    val headers = mutableListOf<NetworkHeader>()
    raw.lineSequence().forEachIndexed { index, line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return@forEachIndexed
        val separatorIndex = trimmed.indexOf(":")
        if (separatorIndex <= 0 || separatorIndex >= trimmed.length - 1) {
            return Result.failure(HeaderFormatException(index))
        }
        val name = trimmed.substring(0, separatorIndex).trim()
        val value = trimmed.substring(separatorIndex + 1).trim()
        if (name.isEmpty() || value.isEmpty()) {
            return Result.failure(HeaderFormatException(index))
        }
        headers.add(NetworkHeader(name, value))
    }
    return Result.success(headers)
}
