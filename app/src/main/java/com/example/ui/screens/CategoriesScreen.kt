package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryItem
import com.example.data.WallpaperItem
import com.example.ui.components.CategoryTile
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WallpaperCard
import com.example.ui.theme.ObsidianBlack

@Composable
fun CategoriesScreen(
    categories: List<CategoryItem>,
    wallpapers: List<WallpaperItem>,
    onCategoryClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeWallpapers = wallpapers.filter { it.active }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_categories),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Explore coleções organizadas por estilo e resolução.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (categories.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Sem categorias",
                    description = "O administrador pode criar novas categorias no painel.",
                    icon = Icons.Rounded.Category
                )
            }
        } else {
            val chunked = categories.chunked(2)
            items(chunked.size) { index ->
                val pair = chunked[index]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { cat ->
                        val count = if (cat.id == "hd_4k") {
                            activeWallpapers.count {
                                it.categoryId == "hd_4k" ||
                                    it.resolution.contains("4K", ignoreCase = true) ||
                                    it.resolution.contains("HD", ignoreCase = true)
                            }
                        } else {
                            activeWallpapers.count {
                                it.categoryId == cat.id ||
                                    it.categoryName.equals(cat.name, ignoreCase = true)
                            }
                        }
                        CategoryTile(
                            category = cat,
                            count = count,
                            onClick = { onCategoryClick(cat.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryDetailScreen(
    category: CategoryItem?,
    wallpapers: List<WallpaperItem>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onWallpaperClick: (String) -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeList = wallpapers.filter { it.active }
    val filtered = if (category == null) {
        activeList
    } else if (category.id == "hd_4k") {
        activeList.filter {
            it.categoryId == "hd_4k" ||
                it.resolution.contains("4K", ignoreCase = true) ||
                it.resolution.contains("HD", ignoreCase = true)
        }
    } else {
        activeList.filter {
            it.categoryId == category.id ||
                it.categoryName.equals(category.name, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("category_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Voltar",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = category?.name ?: "Categoria",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (!category?.description.isNullOrBlank()) {
                        Text(
                            text = category?.description.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Sem wallpapers nesta categoria",
                    description = "Novos conteúdos HD e 4K serão adicionados em breve pelo administrador.",
                    icon = Icons.Rounded.Category
                )
            }
        } else {
            val chunked = filtered.chunked(2)
            items(chunked.size) { rowIndex ->
                val pair = chunked[rowIndex]
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { wp ->
                        WallpaperCard(
                            wallpaper = wp,
                            isFavorite = wp.id in favoriteIds,
                            onClick = { onWallpaperClick(wp.id) },
                            onToggleFavorite = { onToggleFavorite(wp, wp.id in favoriteIds) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
