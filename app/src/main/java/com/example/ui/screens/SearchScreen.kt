package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryItem
import com.example.data.WallpaperItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.WallpaperCard
import com.example.ui.theme.BorderGraphite
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack

@Composable
fun SearchScreen(
    query: String,
    selectedCategoryId: String?,
    selectedResolution: String,
    categories: List<CategoryItem>,
    wallpapers: List<WallpaperItem>,
    favoriteIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onResolutionSelected: (String) -> Unit,
    onWallpaperClick: (String) -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeList = remember(wallpapers) { wallpapers.filter { it.active } }
    val filtered = remember(query, selectedCategoryId, selectedResolution, activeList) {
        val q = query.trim().lowercase()
        activeList.filter { item ->
            val matchesQuery = q.isBlank() ||
                item.title.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.categoryName.lowercase().contains(q) ||
                item.resolution.lowercase().contains(q) ||
                item.tags.any { it.lowercase().contains(q) }

            val matchesCat = when (selectedCategoryId) {
                null -> true
                "hd_4k" -> item.categoryId == "hd_4k" ||
                    item.resolution.contains("4K", ignoreCase = true) ||
                    item.resolution.contains("HD", ignoreCase = true)
                else -> item.categoryId == selectedCategoryId
            }

            val matchesRes = when (selectedResolution) {
                "4K" -> item.resolution.contains("4K", ignoreCase = true)
                "HD" -> item.resolution.contains("HD", ignoreCase = true) &&
                    !item.resolution.contains("4K", ignoreCase = true)
                else -> true
            }

            matchesQuery && matchesCat && matchesRes
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.nav_search),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ElectricCyan
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpar pesquisa"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardGraphite,
                        unfocusedContainerColor = CardGraphite,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = BorderGraphite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        // Resolution filters
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val resOptions = listOf("Todas", "4K", "HD")
                items(resOptions) { option ->
                    val selected = selectedResolution == option
                    FilterChip(
                        selected = selected,
                        onClick = { onResolutionSelected(option) },
                        label = { Text(option) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("filter_res_$option"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan
                        )
                    )
                }
            }
        }

        // Category filters
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategoryId == null,
                        onClick = { onCategorySelected(null) },
                        label = { Text("Todas categorias") },
                        modifier = Modifier.height(48.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.24f),
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
                items(categories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategoryId == cat.id,
                        onClick = { onCategorySelected(if (selectedCategoryId == cat.id) null else cat.id) },
                        label = { Text(cat.name) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("filter_cat_${cat.id}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonPurple.copy(alpha = 0.24f),
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateView(
                    title = stringResource(R.string.empty_search_title),
                    description = stringResource(R.string.empty_search_desc),
                    icon = Icons.Rounded.SearchOff
                )
            }
        } else {
            item {
                Text(
                    text = "${filtered.size} resultado(s)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            val chunked = filtered.chunked(2)
            items(chunked.size) { rowIndex ->
                val pair = chunked[rowIndex]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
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
