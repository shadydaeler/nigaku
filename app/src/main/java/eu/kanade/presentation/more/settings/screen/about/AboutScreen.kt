package eu.kanade.presentation.more.settings.screen.about

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.UiPreferences
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.more.LogoHeader
import eu.kanade.presentation.more.settings.widget.TextPreferenceWidget
import eu.kanade.presentation.util.rememberIs24HourSystem
import eu.kanade.tachiyomi.BuildConfig
import eu.kanade.tachiyomi.core.common.Constants
import eu.kanade.tachiyomi.data.updater.RELEASE_URL
import eu.kanade.tachiyomi.util.lang.toDateTimestampString
import eu.kanade.tachiyomi.util.system.copyToClipboard
import eu.kanade.tachiyomi.util.system.isFossBuildType
import eu.kanade.tachiyomi.util.system.isNightlyBuildType
import eu.kanade.tachiyomi.util.system.toast
import eu.kanade.tachiyomi.util.system.updaterEnabled
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import logcat.LogPriority
import mihon.app.di.appGraph
import mihon.core.navigation.LocalBackButtonVisibility
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.NewUpdateRoute
import mihon.core.navigation.OpenSourceLicensesRoute
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Public
import mihon.icons.simpleicons.Discord
import mihon.icons.simpleicons.Github
import mihon.icons.simpleicons.SimpleIcons
import tachiyomi.core.common.util.lang.withIOContext
import tachiyomi.core.common.util.lang.withUIContext
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.release.interactor.GetApplicationRelease
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleActivitySpinner
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.apple.applePressable
import tachiyomi.presentation.core.components.LinkIcon
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.util.plus
import java.util.Locale
import kotlin.time.Instant

@Composable
fun AboutScreen() {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val navigator = LocalNavigator.current
    val backButtonVisible = LocalBackButtonVisibility.current
    var isCheckingUpdates by remember { mutableStateOf(false) }
    val crashLogUtil = remember { context.appGraph.crashLogUtil }
    val uiPreferences = remember { context.appGraph.uiPreferences }
    val is24HourSystem = rememberIs24HourSystem()

    val appleColors = LocalAppleColors.current

    Scaffold(
        containerColor = appleColors.groupedBackground,
        topBar = { scrollBehavior ->
            AppBar(
                title = stringResource(MR.strings.pref_category_about),
                navigateUp = if (backButtonVisible) {
                    { navigator.pop() }
                } else {
                    null
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { contentPadding ->
        ScrollbarLazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = contentPadding + PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "about_header") {
                LogoHeader(
                    iconPadding = PaddingValues(vertical = 28.dp),
                )
            }

            item(key = "about_version_group") {
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = AppleShapes.Medium,
                ) {
                    TextPreferenceWidget(
                        title = stringResource(MR.strings.version),
                        subtitle = remember(is24HourSystem) {
                            getVersionName(context, withBuildDate = true, dateFormat = uiPreferences.dateFormat.get())
                        },
                        showDisclosure = false,
                        onPreferenceClick = {
                            val deviceInfo = crashLogUtil.getDebugInfo()
                            context.copyToClipboard("Debug information", deviceInfo)
                        },
                    )

                    if (updaterEnabled) {
                        AppleInsetDivider(startIndent = 16.dp)
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.check_for_updates),
                            widget = if (isCheckingUpdates) {
                                {
                                    AppleActivitySpinner(
                                        modifier = Modifier.size(20.dp),
                                        color = appleColors.accent,
                                    )
                                }
                            } else {
                                null
                            },
                            onPreferenceClick = {
                                if (!isCheckingUpdates) {
                                    scope.launch {
                                        isCheckingUpdates = true

                                        checkVersion(
                                            context = context,
                                            onAvailableUpdate = { result ->
                                                val updateScreen = NewUpdateRoute(
                                                    versionName = result.release.version,
                                                    changelogInfo = result.release.info,
                                                    releaseLink = result.release.releaseLink,
                                                    downloadLink = result.release.downloadLink,
                                                )
                                                navigator.push(updateScreen)
                                            },
                                            onFinish = {
                                                isCheckingUpdates = false
                                            },
                                        )
                                    }
                                }
                            },
                        )
                    }
                }
            }

            item(key = "about_links_group") {
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = AppleShapes.Medium,
                ) {
                    var hasPrevious = false
                    if (!BuildConfig.DEBUG) {
                        TextPreferenceWidget(
                            title = stringResource(MR.strings.whats_new),
                            onPreferenceClick = { uriHandler.openUri(RELEASE_URL) },
                        )
                        hasPrevious = true
                    }

                    if (hasPrevious) {
                        AppleInsetDivider(startIndent = 16.dp)
                    }
                    TextPreferenceWidget(
                        title = stringResource(MR.strings.help_translate),
                        onPreferenceClick = {
                            uriHandler.openUri(
                                "https://aniyomi.org/docs/contribute#translation",
                            )
                        },
                    )

                    AppleInsetDivider(startIndent = 16.dp)
                    TextPreferenceWidget(
                        title = stringResource(MR.strings.licenses),
                        onPreferenceClick = { navigator.push(OpenSourceLicensesRoute) },
                    )

                    AppleInsetDivider(startIndent = 16.dp)
                    TextPreferenceWidget(
                        title = stringResource(MR.strings.privacy_policy),
                        onPreferenceClick = { uriHandler.openUri("https://aniyomi.org/privacy/") },
                    )
                }
            }

            item(key = "about_social_group") {
                AppleGroupedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = AppleShapes.Medium,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        LinkIcon(
                            label = stringResource(MR.strings.website),
                            icon = MaterialSymbols.Rounded.Public,
                            url = "https://akiled.org",
                            modifier = Modifier.applePressable(pressedScale = 0.92f),
                        )
                        LinkIcon(
                            label = "Discord",
                            icon = SimpleIcons.Discord,
                            url = Constants.URL_DISCORD,
                            modifier = Modifier.applePressable(pressedScale = 0.92f),
                        )
                        LinkIcon(
                            label = "GitHub",
                            icon = SimpleIcons.Github,
                            url = "https://github.com/Animetailapp/Animetail",
                            modifier = Modifier.applePressable(pressedScale = 0.92f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Checks version and shows a user prompt if an update is available.
 */
private suspend fun checkVersion(
    context: Context,
    onAvailableUpdate: (GetApplicationRelease.Result.NewUpdate) -> Unit,
    onFinish: () -> Unit,
) {
    val updateChecker = context.appGraph.updateChecker
    withUIContext {
        try {
            when (val result = withIOContext { updateChecker.checkForUpdate(forceCheck = true) }) {
                is GetApplicationRelease.Result.NewUpdate -> {
                    onAvailableUpdate(result)
                }

                is GetApplicationRelease.Result.NoNewUpdate -> {
                    context.toast(MR.strings.update_check_no_new_updates)
                }

                is GetApplicationRelease.Result.OsTooOld -> {
                    context.toast(MR.strings.update_check_eol)
                }
            }
        } catch (e: Exception) {
            context.toast(e.message)
            logcat(LogPriority.ERROR, e)
        } finally {
            onFinish()
        }
    }
}

fun getVersionName(context: Context, withBuildDate: Boolean, dateFormat: String? = null): String {
    return when {
        BuildConfig.DEBUG -> {
            "Debug ${BuildConfig.COMMIT_SHA}".let {
                if (withBuildDate) {
                    "$it (${getFormattedBuildTime(context, dateFormat)})"
                } else {
                    it
                }
            }
        }

        isNightlyBuildType -> {
            "Nightly r${BuildConfig.COMMIT_COUNT}".let {
                if (withBuildDate) {
                    "$it (${BuildConfig.COMMIT_SHA}, ${getFormattedBuildTime(context, dateFormat)})"
                } else {
                    "$it (${BuildConfig.COMMIT_SHA})"
                }
            }
        }

        else -> {
            val channel = if (isFossBuildType) "FOSS" else "Stable"
            "$channel v${BuildConfig.VERSION_NAME}".let {
                if (withBuildDate) {
                    "$it (${getFormattedBuildTime(context, dateFormat)})"
                } else {
                    it
                }
            }
        }
    }
}

internal fun getFormattedBuildTime(context: Context, dateFormat: String? = null): String {
    return try {
        val uiPreferences = context.appGraph.uiPreferences
        Instant.parse(BuildConfig.BUILD_TIME)
            .toLocalDateTime(TimeZone.currentSystemDefault())
            .toDateTimestampString(
                UiPreferences.dateTimeFormat(
                    dateFormat ?: uiPreferences.dateFormat.get(),
                    uiPreferences.timeFormat.get(),
                    Locale.getDefault(),
                    DateFormat.is24HourFormat(context),
                ),
            )
    } catch (_: Exception) {
        BuildConfig.BUILD_TIME
    }
}
