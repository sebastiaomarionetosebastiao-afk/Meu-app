package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FavoriteItem
import com.example.data.UiState
import com.example.data.WallpaperItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WallpaperCard
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack

@Composable
fun FavoritesScreen(
    favoritesState: UiState<List<FavoriteItem>>,
    allWallpapers: List<WallpaperItem>,
    onWallpaperClick: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_favorites),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Os seus wallpapers guardados sincronizados na nuvem.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when (favoritesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonPurple)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    EmptyStateView(
                        title = "Erro ao carregar favoritos",
                        description = favoritesState.message,
                        icon = Icons.Rounded.FavoriteBorder
                    )
                }
            }

            is UiState.Success -> {
                val favs = favoritesState.data
                if (favs.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = stringResource(R.string.empty_favorites_title),
                            description = stringResource(R.string.empty_favorites_desc),
                            icon = Icons.Rounded.FavoriteBorder,
                            actionLabel = "Explorar wallpapers",
                            onAction = onExploreClick
                        )
                    }
                } else {
                    val mapById = allWallpapers.associateBy { it.id }
                    val chunked = favs.chunked(2)
                    items(chunked.size) { rowIndex ->
                        val pair = chunked[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { fav ->
                                val model = mapById[fav.wallpaperId] ?: WallpaperItem(
                                    id = fav.wallpaperId,
                                    title = fav.title,
                                    categoryName = fav.categoryName,
                                    imageUrl = fav.imageUrl,
                                    resolution = fav.resolution
                                )
                                WallpaperCard(
                                    wallpaper = model,
                                    isFavorite = true,
                                    onClick = { onWallpaperClick(fav.wallpaperId) },
                                    onToggleFavorite = { onRemoveFavorite(fav.wallpaperId) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
