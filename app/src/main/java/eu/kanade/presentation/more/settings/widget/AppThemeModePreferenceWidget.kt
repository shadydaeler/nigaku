package eu.kanade.presentation.more.settings.widget

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import eu.kanade.domain.ui.model.ThemeMode
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleSegmentedControl
import tachiyomi.presentation.core.i18n.stringResource

private val options = listOf(
    ThemeMode.SYSTEM to MR.strings.theme_system,
    ThemeMode.LIGHT to MR.strings.theme_light,
    ThemeMode.DARK to MR.strings.theme_dark,
)

@Composable
internal fun AppThemeModePreferenceWidget(
    value: ThemeMode,
    onItemClick: (ThemeMode) -> Unit,
) {
    val labels = options.map { (_, labelRes) -> stringResource(labelRes) }
    val selectedIndex = options.indexOfFirst { (mode, _) -> mode == value }.coerceAtLeast(0)

    BasePreferenceWidget(
        subcomponent = {
            AppleSegmentedControl(
                items = labels,
                selectedIndex = selectedIndex,
                onSelect = { index ->
                    onItemClick(options[index].first)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PrefsHorizontalPadding),
            )
        },
    )
}
