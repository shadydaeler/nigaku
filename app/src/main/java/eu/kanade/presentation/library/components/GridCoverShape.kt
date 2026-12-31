package eu.kanade.presentation.library.components

import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

private object GridCoverCornerSize : CornerSize {
    // The title gradient is shorter than the cover but shares its width.
    override fun toPx(shapeSize: Size, density: Density): Float = with(density) {
        (shapeSize.width * 0.12f).coerceAtMost(14.dp.toPx())
    }
}

internal val GridCoverShape = RoundedCornerShape(GridCoverCornerSize)

internal val GridCoverBottomShape = RoundedCornerShape(
    topStart = CornerSize(0.dp),
    topEnd = CornerSize(0.dp),
    bottomStart = GridCoverCornerSize,
    bottomEnd = GridCoverCornerSize,
)

internal val GridCoverGradient = Brush.verticalGradient(
    0f to Color.Transparent,
    1f to Color(0xBB000000),
)
