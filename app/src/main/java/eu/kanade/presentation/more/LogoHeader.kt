package eu.kanade.presentation.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import eu.kanade.tachiyomi.R
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.AppleTypography
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun LogoHeader(
    iconPadding: PaddingValues = PaddingValues(),
) {
    val appleColors = LocalAppleColors.current

    AppleGroupedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = AppleShapes.Large,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(iconPadding)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(AppleShapes.Medium)
                    .background(appleColors.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_nigaku),
                    contentDescription = null,
                    tint = appleColors.accent,
                    modifier = Modifier.size(44.dp),
                )
            }
            Text(
                text = stringResource(MR.strings.app_name),
                style = AppleTypography.headline,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
