package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BundledCatalog
import com.example.data.CategoryItem
import com.example.data.UiState
import com.example.data.WallpaperItem
import com.example.ui.components.BrandHeaderLogo
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ResolutionBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.WallpaperCard
import com.example.ui.components.WallpaperImage
import com.example.ui.theme.BorderGraphite
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack

@Composable
fun HomeScreen(
    categories: List<CategoryItem>,
    wallpapersState: UiState<List<WallpaperItem>>,
    favoriteIds: Set<String>,
    onSearchClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onSeeAllCategories: () -> Unit,
    onWallpaperClick: (String) -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeList = remember(wallpapersState) {
        (wallpapersState as? UiState.Success)?.data?.filter { it.active } ?: emptyList()
    }
    val featured = remember(activeList) {
        activeList.filter { it.featured }.ifEmpty { activeList.take(4) }
    }
    val popular = remember(activeList) {
        activeList.sortedByDescending { it.favoriteCount * 2 + it.downloadCount }
    }
    val recent = remember(activeList) {
        activeList.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }
    val mostDownloaded = remember(activeList) {
        activeList.sortedByDescending { it.downloadCount }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Brand Top Header + Search Bar Trigger
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                BrandHeaderLogo()

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("home_search_bar")
                        .clickable(onClick = onSearchClick),
                    shape = RoundedCornerShape(16.dp),
                    color = CardGraphite,
                    border = BorderStroke(1.dp, BorderGraphite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Pesquisar",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.search_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        when (wallpapersState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = NeonPurple)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    EmptyStateView(
                        title = "Erro ao carregar catálogo",
                        description = wallpapersState.message
                    )
                }
            }

            is UiState.Success -> {
                if (activeList.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = stringResource(R.string.empty_catalog_title),
                            description = stringResource(R.string.empty_catalog_desc)
                        )
                    }
                } else {
                    // Featured Banner Pager
                    item {
                        FeaturedBannerPager(
                            wallpapers = featured,
                            onWallpaperClick = onWallpaperClick
                        )
                    }

                    // Categories Strip
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            SectionHeader(
                                title = stringResource(R.string.section_categories),
                                actionText = "Ver todas",
                                onActionClick = onSeeAllCategories
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(categories, key = { it.id }) { cat ->
                                    val accent = BundledCatalog.parseAccentColor(cat.accentColorHex)
                                    val icon = BundledCatalog.resolveCategoryIcon(cat.iconKey)
                                    Surface(
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("home_cat_chip_${cat.id}")
                                            .clickable { onCategoryClick(cat.id) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = CardGraphite,
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = cat.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Popular Carousel
                    item {
                        HorizontalWallpaperSection(
                            title = stringResource(R.string.section_popular),
                            wallpapers = popular.take(8),
                            favoriteIds = favoriteIds,
                            onWallpaperClick = onWallpaperClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }

                    // Most Downloaded Carousel
                    item {
                        HorizontalWallpaperSection(
                            title = stringResource(R.string.section_most_downloaded),
                            wallpapers = mostDownloaded.take(8),
                            favoriteIds = favoriteIds,
                            onWallpaperClick = onWallpaperClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }

                    // Recent 2-column Grid
                    item {
                        SectionHeader(title = stringResource(R.string.section_recent))
                    }
                    val chunked = recent.chunked(2)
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
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBannerPager(
    wallpapers: List<WallpaperItem>,
    onWallpaperClick: (String) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { wallpapers.size })
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = stringResource(R.string.section_featured))
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { page ->
            val item = wallpapers[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9.5f)
                    .clip(RoundedCornerShape(22.dp))
                    .testTag("featured_banner_${item.id}")
                    .clickable { onWallpaperClick(item.id) }
            ) {
                WallpaperImage(
                    imageUrl = item.imageUrl,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.45f to ObsidianBlack.copy(alpha = 0.2f),
                                1.0f to ObsidianBlack.copy(alpha = 0.92f)
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResolutionBadge(resolution = item.resolution)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ObsidianBlack.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = item.categoryName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Surface(
                        shape = CircleShape,
                        color = NeonPurple
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Abrir wallpaper",
                            tint = Color.White,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(20.dp)
                        )
                    }
                }
            }
        }
        if (wallpapers.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(wallpapers.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 22.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) ElectricCyan else BorderGraphite)
                    )
                }
            }
        }
    }
}

@Composable
private fun HorizontalWallpaperSection(
    title: String,
    wallpapers: List<WallpaperItem>,
    favoriteIds: Set<String>,
    onWallpaperClick: (String) -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(title = title)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(wallpapers, key = { "${title}_${it.id}" }) { wp ->
                WallpaperCard(
                    wallpaper = wp,
                    isFavorite = wp.id in favoriteIds,
                    onClick = { onWallpaperClick(wp.id) },
                    onToggleFavorite = { onToggleFavorite(wp, wp.id in favoriteIds) },
                    modifier = Modifier.width(166.dp)
                )
            }
        }
    }
}
