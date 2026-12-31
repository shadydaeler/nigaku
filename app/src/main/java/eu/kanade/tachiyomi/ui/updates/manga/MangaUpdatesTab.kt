package eu.kanade.tachiyomi.ui.updates.manga

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.LocalResultEventBus
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.components.AppBar
import eu.kanade.presentation.components.TabContent
import eu.kanade.presentation.updates.UpdatesDeleteConfirmationDialog
import eu.kanade.presentation.updates.UpdatesFilterDialog
import eu.kanade.presentation.updates.UpdatesGlassActionOrb
import eu.kanade.presentation.updates.manga.MangaUpdateScreen
import eu.kanade.tachiyomi.data.connections.discord.DiscordRPCService
import eu.kanade.tachiyomi.data.connections.discord.DiscordScreen
import eu.kanade.tachiyomi.ui.home.ShowBottomNavEvent
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import eu.kanade.tachiyomi.ui.updates.UpdatesSettingsViewModel
import kotlinx.collections.immutable.persistentListOf
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute
import mihon.core.navigation.UpcomingMangaRoute
import mihon.icons.phosphor.Phosphor
import mihon.icons.phosphor.regular.ArrowClockwise
import mihon.icons.phosphor.regular.Calendar
import mihon.icons.phosphor.regular.Funnel
import mihon.icons.phosphor.regular.SelectionAll
import mihon.icons.phosphor.regular.SelectionBackground
import tachiyomi.core.common.i18n.stringResource
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun mangaUpdatesTab(
    context: Context,
    fromMore: Boolean,
): TabContent {
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val viewModel = metroViewModel<MangaUpdatesViewModel>()
    val settingsViewModel = metroViewModel<UpdatesSettingsViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val refreshFailed by viewModel.refreshFailed.collectAsStateWithLifecycle()

    val navigateUp: (() -> Unit)? = if (fromMore) {
        { navigator.pop() }
    } else {
        null
    }

    val selectAllTitle = stringResource(MR.strings.action_select_all)
    val invertSelectionTitle = stringResource(MR.strings.action_select_inverse)
    val filterTitle = stringResource(MR.strings.action_filter)
    val viewUpcomingTitle = stringResource(MR.strings.action_view_upcoming)
    val updateLibraryTitle = stringResource(MR.strings.action_update_library)
    val activeFilterTint = if (state.hasActiveFilters) LocalAppleColors.current.accent else null

    return TabContent(
        titleRes = AYMR.strings.label_updates,
        searchEnabled = false,
        content = { contentPadding, _ ->
            MangaUpdateScreen(
                state = state,
                refreshFailed = refreshFailed,
                lastUpdated = viewModel.lastUpdated,
                onClickCover = { item -> navigator.push(MangaRoute(item.update.mangaId)) },
                onSelectAll = viewModel::toggleAllSelection,
                onInvertSelection = viewModel::invertSelection,
                onUpdateLibrary = viewModel::updateLibrary,
                onDownloadChapter = viewModel::downloadChapters,
                onMultiBookmarkClicked = viewModel::bookmarkUpdates,
                onMultiMarkAsReadClicked = viewModel::markUpdatesRead,
                onMultiDeleteClicked = viewModel::showConfirmDeleteChapters,
                onUpdateSelected = viewModel::toggleSelection,
                onOpenChapter = {
                    val intent =
                        ReaderActivity.newIntent(context, it.update.mangaId, it.update.chapterId)
                    context.startActivity(intent)
                },
            )

            val onDismissDialog = { viewModel.setDialog(null) }
            when (val dialog = state.dialog) {
                is MangaUpdatesViewModel.Dialog.DeleteConfirmation -> {
                    UpdatesDeleteConfirmationDialog(
                        onDismissRequest = onDismissDialog,
                        onConfirm = { viewModel.deleteChapters(dialog.toDelete) },
                        isManga = true,
                    )
                }

                is MangaUpdatesViewModel.Dialog.FilterSheet -> {
                    UpdatesFilterDialog(
                        onDismissRequest = onDismissDialog,
                        viewModel = settingsViewModel,
                    )
                }

                null -> {}
            }

            LaunchedEffect(Unit) {
                // AM (DISCORD) -->
                DiscordRPCService.setMangaScreen(context, DiscordScreen.UPDATES)
                // <-- AM (DISCORD)
            }

            LaunchedEffect(state.selectionMode) {
                resultEventBus.sendResult(result = ShowBottomNavEvent(!state.selectionMode))
            }

            LaunchedEffect(state.isLoading) {
                if (!state.isLoading) {
                    (context as? MainActivity)?.ready = true
                }
            }
            DisposableEffect(Unit) {
                viewModel.resetNewUpdatesCount()

                onDispose {
                    viewModel.resetNewUpdatesCount()
                }
            }
        },
        actions =
        if (state.selected.isNotEmpty()) {
            persistentListOf(
                AppBar.ActionCompose(title = selectAllTitle) {
                    UpdatesGlassActionOrb(
                        title = selectAllTitle,
                        icon = Phosphor.Regular.SelectionAll,
                        onClick = { viewModel.toggleAllSelection(true) },
                    )
                },
                AppBar.ActionCompose(title = invertSelectionTitle) {
                    UpdatesGlassActionOrb(
                        title = invertSelectionTitle,
                        icon = Phosphor.Regular.SelectionBackground,
                        onClick = { viewModel.invertSelection() },
                    )
                },
            )
        } else {
            persistentListOf(
                AppBar.ActionCompose(title = filterTitle) {
                    UpdatesGlassActionOrb(
                        title = filterTitle,
                        icon = Phosphor.Regular.Funnel,
                        iconTint = activeFilterTint,
                        showActiveDot = state.hasActiveFilters,
                        onClick = { viewModel.showFilterDialog() },
                    )
                },
                AppBar.ActionCompose(title = viewUpcomingTitle) {
                    UpdatesGlassActionOrb(
                        title = viewUpcomingTitle,
                        icon = Phosphor.Regular.Calendar,
                        onClick = { navigator.push(UpcomingMangaRoute) },
                    )
                },
                AppBar.ActionCompose(title = updateLibraryTitle) {
                    UpdatesGlassActionOrb(
                        title = updateLibraryTitle,
                        icon = Phosphor.Regular.ArrowClockwise,
                        onClick = { viewModel.updateLibrary() },
                    )
                },
            )
        },
        navigateUp = navigateUp,
    )
}
