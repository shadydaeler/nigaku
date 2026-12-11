package eu.kanade.presentation.more.storage

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import mihon.presentation.core.util.isTabletUi
import tachiyomi.domain.category.model.Category
import tachiyomi.presentation.core.apple.AppleGroupedCard
import tachiyomi.presentation.core.apple.AppleInsetDivider
import tachiyomi.presentation.core.apple.AppleShapes
import tachiyomi.presentation.core.apple.LocalAppleColors
import tachiyomi.presentation.core.screens.LoadingScreen
import tachiyomi.presentation.core.util.plus
import kotlin.random.Random

@Composable
fun StorageScreenContent(
    state: StorageScreenState,
    isManga: Boolean,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    onCategorySelected: (Category) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val appleColors = LocalAppleColors.current

    when (state) {
        is StorageScreenState.Loading -> {
            LoadingScreen(
                modifier = modifier
                    .fillMaxSize()
                    .background(appleColors.groupedBackground),
            )
        }

        is StorageScreenState.Success -> {
            @Composable
            fun Info(modifier: Modifier = Modifier) {
                Column(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppleGroupedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = AppleShapes.Medium,
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SelectStorageCategory(
                                selectedCategory = state.selectedCategory,
                                categories = state.categories,
                                onCategorySelected = onCategorySelected,
                            )
                            AppleInsetDivider(startIndent = 16.dp)
                            CumulativeStorage(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                items = state.items,
                            )
                        }
                    }
                }
            }

            val isTablet = isTabletUi()
            Row(
                modifier = modifier
                    .fillMaxSize()
                    .background(appleColors.groupedBackground)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (isTablet) {
                    Info(
                        modifier = Modifier
                            .weight(2f)
                            .fillMaxHeight()
                            .padding(contentPadding + PaddingValues(vertical = 12.dp)),
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(3f)
                        .fillMaxHeight(),
                    contentPadding = contentPadding + PaddingValues(vertical = 12.dp),
                ) {
                    if (!isTablet) {
                        item(key = "storage-header") {
                            Info(modifier = Modifier.padding(bottom = 16.dp))
                        }
                    }
                    items(
                        count = state.items.size,
                        key = { index -> state.items[index].id },
                    ) { index ->
                        val itemShape = when {
                            state.items.size == 1 -> AppleShapes.Medium

                            index == 0 -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)

                            index == state.items.lastIndex -> RoundedCornerShape(
                                bottomStart = 14.dp,
                                bottomEnd = 14.dp,
                            )

                            else -> RectangleShape
                        }
                        AppleGroupedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = itemShape,
                        ) {
                            StorageItem(
                                item = state.items[index],
                                isManga = isManga,
                                onDelete = onDelete,
                            )
                            if (index < state.items.lastIndex) {
                                AppleInsetDivider(startIndent = 76.dp)
                            }
                        }
                    }
                    item(key = "storage-bottom-spacer") {
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StorageScreenContentPreview() {
    val random = remember { Random(0) }
    val categories = remember {
        List(10) {
            Category(
                id = it.toLong(),
                name = "Category $it",
                0L,
                0L,
                false,
            )
        }
    }
    StorageScreenContent(
        state = StorageScreenState.Success(
            items = List(20) { index ->
                StorageItem(
                    id = index.toLong(),
                    title = "Title $index",
                    size = index * 10000000L,
                    thumbnail = null,
                    entriesCount = 100 * index,
                    color = Color(
                        random.nextInt(255),
                        random.nextInt(255),
                        random.nextInt(255),
                    ),
                )
            },
            categories = categories,
            selectedCategory = categories[0],
        ),
        isManga = true,
        contentPadding = PaddingValues(0.dp),
        onCategorySelected = {},
        onDelete = {},
    )
}

@Preview(showBackground = true, device = Devices.DESKTOP)
@Composable
private fun StorageTabletUiScreenContentPreview() {
    val random = remember { Random(0) }
    val categories = remember {
        List(10) {
            Category(
                id = it.toLong(),
                name = "Category $it",
                0L,
                0L,
                false,
            )
        }
    }
    StorageScreenContent(
        state = StorageScreenState.Success(
            items = List(20) { index ->
                StorageItem(
                    id = index.toLong(),
                    title = "Title $index",
                    size = index * 10000000L,
                    thumbnail = null,
                    entriesCount = 100 * index,
                    color = Color(
                        random.nextInt(255),
                        random.nextInt(255),
                        random.nextInt(255),
                    ),
                )
            },
            categories = categories,
            selectedCategory = categories[0],
        ),
        isManga = true,
        contentPadding = PaddingValues(0.dp),
        onCategorySelected = {},
        onDelete = {},
    )
}
