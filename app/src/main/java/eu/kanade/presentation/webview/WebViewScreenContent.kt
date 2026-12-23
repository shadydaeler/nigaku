package eu.kanade.presentation.webview

import android.content.pm.ApplicationInfo
import android.graphics.Bitmap
import android.os.Message
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults.rememberTooltipPositionProvider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.kevinnzou.web.AccompanistWebChromeClient
import com.kevinnzou.web.AccompanistWebViewClient
import com.kevinnzou.web.LoadingState
import com.kevinnzou.web.WebContent
import com.kevinnzou.web.WebView
import com.kevinnzou.web.WebViewState
import com.kevinnzou.web.rememberWebViewNavigator
import eu.kanade.presentation.components.DropdownMenu
import eu.kanade.presentation.components.WarningBanner
import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.util.system.getHtml
import eu.kanade.tachiyomi.util.system.setDefaultSettings
import eu.kanade.tachiyomi.util.system.setUserAgent
import eu.kanade.tachiyomi.util.system.toast
import kotlinx.coroutines.launch
import logcat.LogPriority
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.automirroredrounded.ArrowBack
import mihon.icons.materialsymbols.automirroredrounded.ArrowForward
import mihon.icons.materialsymbols.automirroredrounded.OpenInNew
import mihon.icons.materialsymbols.rounded.Close
import mihon.icons.materialsymbols.rounded.MoreVert
import mihon.icons.materialsymbols.rounded.Public
import mihon.icons.materialsymbols.rounded.Refresh
import mihon.icons.materialsymbols.rounded.Share
import tachiyomi.core.common.util.system.logcat
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGlassTier
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.AppleTypography.tabular
import tachiyomi.presentation.core.apple.LocalAppleAccessibility
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.appleGlass
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.apple.currentAppleHaptics
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

class WebViewWindow(webContent: WebContent) {
    var state by mutableStateOf(WebViewState(webContent))
    var popupMessage: Message? = null
        private set
    var webView: WebView? = null

    constructor(popupMessage: Message) : this(WebContent.NavigatorOnly) {
        this.popupMessage = popupMessage
    }
}

internal fun shouldForwardSourceHeaders(sourceHost: String?, destinationHost: String?): Boolean =
    sourceHost != null && sourceHost.equals(destinationHost, ignoreCase = true)

@Composable
fun WebViewScreenContent(
    onNavigateUp: () -> Unit,
    initialTitle: String?,
    url: String,
    defaultUserAgentProvider: () -> String,
    onShare: (String) -> Unit,
    onOpenInBrowser: (String) -> Unit,
    onClearCookies: (String) -> Unit,
    headers: Map<String, String> = emptyMap(),
    onUrlChange: (String) -> Unit = {},
) {
    val appleColors = LocalAppleColors.current
    val filteredHeaders = remember(headers) {
        headers.filter { (key, value) ->
            val name = key.lowercase(java.util.Locale.ENGLISH)
            val excludedHeaders = listOf(
                "user-agent",
                "content-length",
                "host",
                "trailer",
                "te",
                "upgrade",
                "cookie2",
                "keep-alive",
                "transfer-encoding",
                "set-cookie",
            )
            if (name in excludedHeaders || name.startsWith("proxy-")) return@filter false
            if (name == "connection" && value.lowercase(java.util.Locale.ENGLISH) == "upgrade") return@filter false
            true
        }.mapKeys { it.key.lowercase(java.util.Locale.ENGLISH) }
    }

    val windowStack = remember {
        mutableStateListOf(
            WebViewWindow(
                WebContent.Url(url = url, additionalHttpHeaders = filteredHeaders),
            ),
        )
    }

    val currentWindow = windowStack.last()

    val popState: (() -> Unit) = remember {
        {
            if (windowStack.size == 1) {
                onNavigateUp()
            } else {
                windowStack.removeAt(windowStack.lastIndex)
            }
        }
    }

    val navigator = rememberWebViewNavigator()
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()

    var currentUrl by remember { mutableStateOf(url) }
    var showCloudflareHelp by remember { mutableStateOf(false) }
    var isActive by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        onDispose { isActive = false }
    }

    val headersHost = remember(url) { url.toUri().host }

    val webClient = remember {
        object : AccompanistWebViewClient() {
            override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                url?.let {
                    currentUrl = it
                    onUrlChange(it)
                }
            }

            override fun onPageFinished(view: WebView, url: String?) {
                super.onPageFinished(view, url)
                scope.launch {
                    val html = view.getHtml()
                    showCloudflareHelp = "window._cf_chl_opt" in html || "Ray ID is" in html
                }
            }

            override fun doUpdateVisitedHistory(
                view: WebView,
                url: String?,
                isReload: Boolean,
            ) {
                super.doUpdateVisitedHistory(view, url, isReload)
                url?.let {
                    currentUrl = it
                    onUrlChange(it)
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
            ): Boolean {
                request?.let {
                    val url = it.url.toString()
                    // Don't attempt to open blobs as webpages
                    if (url.startsWith("blob:http")) {
                        return false
                    }

                    // Ignore intents urls
                    if (url.startsWith("intent://")) {
                        return true
                    }

                    if (!shouldForwardSourceHeaders(headersHost, it.url.host)) {
                        return false
                    }

                    // Continue with request, but with custom headers
                    val requestHeaders = it.requestHeaders ?: emptyMap()
                    val requestHeaderKeys = requestHeaders.keys.map {
                        it.lowercase(java.util.Locale.ENGLISH)
                    }
                    val currentUrl = view?.url
                    if (it.isForMainFrame &&
                        !url.equals(currentUrl, ignoreCase = true) &&
                        !requestHeaderKeys.containsAll(filteredHeaders.keys)
                    ) {
                        view?.loadUrl(url, filteredHeaders)
                        return true
                    }
                }
                return super.shouldOverrideUrlLoading(view, request)
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                // Not handling it kills the app along with the page
                logcat(LogPriority.ERROR) {
                    "WebView renderer gone: crashed=${detail.didCrash()}, " +
                        "priority=${detail.rendererPriorityAtExit()}, url=$currentUrl"
                }
                view.context.toast(MR.strings.information_webview_crashed, Toast.LENGTH_LONG)
                onNavigateUp()
                return true
            }
        }
    }

    val webChromeClient = remember {
        object : AccompanistWebChromeClient() {
            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message,
            ): Boolean {
                // if it wasn't initiated by a user gesture, we should ignore it like a normal browser would
                if (isUserGesture) {
                    windowStack.add(WebViewWindow(resultMsg))
                    return true
                }
                return false
            }

            override fun onJsAlert(view: WebView, url: String?, message: String?, result: JsResult): Boolean {
                if (!isActive) {
                    result.confirm()
                    return true
                }
                return super.onJsAlert(view, url, message, result)
            }

            override fun onJsConfirm(view: WebView, url: String?, message: String?, result: JsResult): Boolean {
                if (!isActive) {
                    result.cancel()
                    return true
                }
                return super.onJsConfirm(view, url, message, result)
            }

            override fun onJsPrompt(
                view: WebView,
                url: String?,
                message: String?,
                defaultValue: String?,
                result: JsPromptResult,
            ): Boolean {
                if (!isActive) {
                    result.cancel()
                    return true
                }
                return super.onJsPrompt(view, url, message, defaultValue, result)
            }
        }
    }

    fun initializePopup(webView: WebView, message: Message): WebView {
        val transport = message.obj as WebView.WebViewTransport
        transport.webView = webView
        message.sendToTarget()
        return webView
    }

    Scaffold(
        containerColor = appleColors.groupedBackground,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            SafariTopGlassHeader(
                pageTitle = currentWindow.state.pageTitle ?: initialTitle,
                currentUrl = currentUrl,
                loadingState = currentWindow.state.loadingState,
                popupCount = windowStack.size,
                showCloudflareHelp = showCloudflareHelp,
                onClose = popState,
                onOpenCloudflareHelp = {
                    uriHandler.openUri("https://aniyomi.org/docs/guides/troubleshooting/#cloudflare")
                },
            )
        },
        bottomBar = {
            SafariBottomGlassBar(
                canGoBack = navigator.canGoBack,
                canGoForward = navigator.canGoForward,
                onBack = {
                    if (navigator.canGoBack) {
                        navigator.navigateBack()
                    }
                },
                onForward = {
                    if (navigator.canGoForward) {
                        navigator.navigateForward()
                    }
                },
                onRefresh = { navigator.reload() },
                onShare = { onShare(currentUrl) },
                onOpenInBrowser = { onOpenInBrowser(currentUrl) },
                onClearCookies = {
                    onClearCookies(currentUrl)
                    navigator.reload()
                },
            )
        },
    ) { contentPadding ->
        // We need to key the WebView composable to the window object since simply updating the WebView composable will
        // not cause it to re-invoke the WebView factory and render the new current window's WebView. This lets us
        // completely reset the WebView composable when the current window switches.
        key(currentWindow) {
            WebView(
                state = currentWindow.state,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                navigator = navigator,
                onCreated = { webView ->
                    webView.setDefaultSettings()

                    // Debug mode (chrome://inspect/#devices)
                    if (BuildConfig.DEBUG &&
                        0 != webView.context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE
                    ) {
                        WebView.setWebContentsDebuggingEnabled(true)
                    }

                    webView.setUserAgent(headers["user-agent"] ?: defaultUserAgentProvider())
                },
                onDispose = { webView ->
                    val window = windowStack.find { it.webView == webView }
                    if (window == null) {
                        // If we couldn't find any window on the stack that owns this WebView, it means that we can
                        // safely dispose of it because the window containing it has been closed.
                        webView.destroy()
                    } else {
                        // The composable is being disposed but the WebView object is not.
                        // When the WebView element is recomposed, we will want the WebView to resume from its state
                        // before it was unmounted, we won't want it to reset back to its original target.
                        window.state = WebViewState(WebContent.NavigatorOnly)
                    }
                },
                client = webClient,
                chromeClient = webChromeClient,
                factory = { context ->
                    currentWindow.webView
                        ?: WebView(context).also { webView ->
                            currentWindow.webView = webView
                            currentWindow.popupMessage?.let {
                                initializePopup(webView, it)
                            }
                        }
                },
            )
        }
    }
}

@Composable
private fun SafariTopGlassHeader(
    pageTitle: String?,
    currentUrl: String,
    loadingState: LoadingState,
    popupCount: Int,
    showCloudflareHelp: Boolean,
    onClose: () -> Unit,
    onOpenCloudflareHelp: () -> Unit,
) {
    val appleColors = LocalAppleColors.current
    val accessibility = LocalAppleAccessibility.current
    val haptics = currentAppleHaptics()
    val closeInteraction = remember { MutableInteractionSource() }

    val parsedUri = remember(currentUrl) { currentUrl.toUri() }
    val isHttps = parsedUri.scheme.equals("https", ignoreCase = true)
    val hostText = parsedUri.host?.takeIf { it.isNotBlank() } ?: currentUrl
    val resolvedTitle = pageTitle?.takeIf { it.isNotBlank() } ?: hostText

    val borderWidth = if (accessibility.increaseContrast) 1.dp else 0.5.dp
    val capsuleFill = appleColors.tertiaryGroupedBackground.copy(
        alpha = if (accessibility.reduceTransparency || accessibility.increaseContrast) 0.96f else 0.84f,
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .appleGlass(
                tier = AppleGlassTier.Bar,
                shape = RectangleShape,
                borderEnabled = false,
            ),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        WindowInsets.statusBars.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(
                            role = Role.Button,
                            interactionSource = closeInteraction,
                            indication = null,
                            onClick = {
                                haptics.lightImpact()
                                onClose()
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .applePressable(
                                pressedScale = 0.90f,
                                interactionSource = closeInteraction,
                            )
                            .clip(AppleShapes.Capsule)
                            .background(color = capsuleFill, shape = AppleShapes.Capsule)
                            .border(width = borderWidth, color = appleColors.separator, shape = AppleShapes.Capsule),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.Close,
                            contentDescription = stringResource(MR.strings.action_bar_up_description),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(AppleShapes.Capsule)
                        .background(color = capsuleFill, shape = AppleShapes.Capsule)
                        .border(width = borderWidth, color = appleColors.separator, shape = AppleShapes.Capsule)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = resolvedTitle,
                        style = AppleTypography.subheadline.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isHttps) Icons.Outlined.Lock else MaterialSymbols.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(11.dp),
                        )
                        Text(
                            text = hostText,
                            style = AppleTypography.caption2,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (popupCount > 1) {
                        Box(
                            modifier = Modifier
                                .clip(AppleShapes.Capsule)
                                .background(
                                    color = appleColors.accent.copy(alpha = if (appleColors.isDark) 0.22f else 0.14f),
                                    shape = AppleShapes.Capsule,
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = popupCount.toString(),
                                style = AppleTypography.caption2.tabular(),
                                color = appleColors.accent,
                                maxLines = 1,
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(36.dp))
                    }
                }
            }

            AppleInsetDivider(
                startIndent = 0.dp,
                modifier = Modifier.align(Alignment.BottomCenter),
            )

            when (loadingState) {
                is LoadingState.Initializing -> LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.BottomCenter),
                    color = appleColors.accent,
                    trackColor = Color.Transparent,
                )

                is LoadingState.Loading -> LinearProgressIndicator(
                    progress = { loadingState.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .align(Alignment.BottomCenter),
                    color = appleColors.accent,
                    trackColor = Color.Transparent,
                )

                else -> {}
            }
        }

        if (showCloudflareHelp) {
            WarningBanner(
                textRes = MR.strings.information_cloudflare_help,
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .clip(AppleShapes.Small)
                    .clickable(onClick = onOpenCloudflareHelp),
            )
        }
    }
}

@Composable
private fun SafariBottomGlassBar(
    canGoBack: Boolean,
    canGoForward: Boolean,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onRefresh: () -> Unit,
    onShare: () -> Unit,
    onOpenInBrowser: () -> Unit,
    onClearCookies: () -> Unit,
) {
    val haptics = currentAppleHaptics()
    var showOverflowMenu by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .appleGlass(
                    tier = AppleGlassTier.Bar,
                    shape = AppleShapes.Capsule,
                )
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SafariBarButton(
                title = stringResource(MR.strings.action_webview_back),
                icon = MaterialSymbols.AutoMirroredRounded.ArrowBack,
                enabled = canGoBack,
                onClick = onBack,
            )
            SafariBarButton(
                title = stringResource(MR.strings.action_webview_forward),
                icon = MaterialSymbols.AutoMirroredRounded.ArrowForward,
                enabled = canGoForward,
                onClick = onForward,
            )
            SafariBarButton(
                title = stringResource(MR.strings.action_webview_refresh),
                icon = MaterialSymbols.Rounded.Refresh,
                onClick = onRefresh,
            )
            SafariBarButton(
                title = stringResource(MR.strings.action_share),
                icon = MaterialSymbols.Rounded.Share,
                onClick = onShare,
            )
            SafariBarButton(
                title = stringResource(MR.strings.action_open_in_browser),
                icon = MaterialSymbols.AutoMirroredRounded.OpenInNew,
                onClick = onOpenInBrowser,
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                val moreTitle = stringResource(MR.strings.label_more)
                val moreInteraction = remember { MutableInteractionSource() }
                TooltipBox(
                    positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
                    tooltip = { PlainTooltip { Text(moreTitle) } },
                    state = rememberTooltipState(),
                    focusable = false,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(AppleShapes.Capsule)
                            .applePressable(
                                pressedScale = 0.90f,
                                interactionSource = moreInteraction,
                            )
                            .clickable(
                                role = Role.Button,
                                interactionSource = moreInteraction,
                                indication = null,
                                onClick = {
                                    haptics.lightImpact()
                                    showOverflowMenu = true
                                },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = MaterialSymbols.Rounded.MoreVert,
                            contentDescription = moreTitle,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }

                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = { showOverflowMenu = false },
                ) {
                    val clearCookiesInteraction = remember { MutableInteractionSource() }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(MR.strings.pref_clear_cookies),
                                style = AppleTypography.callout,
                            )
                        },
                        onClick = {
                            haptics.lightImpact()
                            onClearCookies()
                            showOverflowMenu = false
                        },
                        interactionSource = clearCookiesInteraction,
                        modifier = Modifier.applePressable(
                            pressedScale = 0.97f,
                            interactionSource = clearCookiesInteraction,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.SafariBarButton(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val haptics = currentAppleHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    TooltipBox(
        positionProvider = rememberTooltipPositionProvider(TooltipAnchorPosition.Above),
        tooltip = { PlainTooltip { Text(title) } },
        state = rememberTooltipState(),
        focusable = false,
        modifier = Modifier.weight(1f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .clip(AppleShapes.Capsule)
                .applePressable(
                    pressedScale = 0.90f,
                    enabled = enabled,
                    interactionSource = interactionSource,
                )
                .clickable(
                    enabled = enabled,
                    role = Role.Button,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        haptics.lightImpact()
                        onClick()
                    },
                )
                .alpha(if (enabled) 1f else 0.38f),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(21.dp),
            )
        }
    }
}
