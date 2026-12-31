package eu.kanade.presentation.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.fill.Play
import mihon.icons.phosphor.regular.Book
import mihon.icons.phosphor.regular.FilmSlate
import mihon.icons.phosphor.regular.FilmStrip
import mihon.icons.phosphor.regular.Television
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource

/**
 * Representa los diferentes formatos de contenido soportados en la plataforma.
 */
enum class MediaType(val icon: ImageVector, val color: Color) {
    ALL(Phosphor.Regular.FilmStrip, Color(0xFF6366F1)),
    MOVIES(Phosphor.Regular.FilmSlate, Color(0xFFEAB308)),
    SERIES(Phosphor.Regular.Television, Color(0xFFA855F7)),
    ANIME(Phosphor.Fill.Play, Color(0xFFEF4444)),
    MANGA(Phosphor.Regular.Book, Color(0xFFF97316)),
}

/**
 * Obtener la etiqueta internacionalizada para cada tipo de formato.
 */
@Composable
fun MediaType.getLabel(): String {
    return when (this) {
        MediaType.ALL -> stringResource(MR.strings.label_all_media)
        MediaType.MOVIES -> stringResource(MR.strings.label_movies)
        MediaType.SERIES -> stringResource(MR.strings.label_series)
        MediaType.ANIME -> stringResource(MR.strings.label_anime)
        MediaType.MANGA -> stringResource(MR.strings.label_manga)
    }
}
