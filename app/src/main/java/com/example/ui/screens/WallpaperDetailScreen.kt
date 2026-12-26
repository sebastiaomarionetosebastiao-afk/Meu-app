package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.WallpaperItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.ResolutionBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.WallpaperCard
import com.example.ui.components.WallpaperImage
import com.example.ui.theme.BorderGraphite
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBlack

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallpaperDetailScreen(
    wallpaper: WallpaperItem?,
    allWallpapers: List<WallpaperItem>,
    favoriteIds: Set<String>,
    onBack: () -> Unit,
    onStartDownloadFlow: (String) -> Unit,
    onToggleFavorite: (WallpaperItem, Boolean) -> Unit,
    onWallpaperClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (wallpaper == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateView(
                title = "Wallpaper não encontrado",
                description = "Este conteúdo pode ter sido removido pelo administrador.",
                actionLabel = "Voltar",
                onAction = onBack
            )
        }
        return
    }

    val isFavorite = wallpaper.id in favoriteIds
    val related = remember(wallpaper, allWallpapers) {
        allWallpapers.filter { it.active && it.id != wallpaper.id }
            .sortedByDescending { if (it.categoryId == wallpaper.categoryId) 1 else 0 }
            .take(8)
    }
    var showFullscreen by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Large Hero Image Preview
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.82f)
                        .clickable { showFullscreen = true }
                ) {
                    WallpaperImage(
                        imageUrl = wallpaper.imageUrl,
                        contentDescription = wallpaper.title,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top bar overlay
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(ObsidianBlack.copy(alpha = 0.72f), Color.Transparent)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBlack.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Voltar",
                                    tint = Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = { showFullscreen = true },
                            modifier = Modifier.testTag("detail_fullscreen_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianBlack.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Ver ecrã inteiro",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    // Bottom gradient merge into obsidian page
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, ObsidianBlack)
                                )
                            )
                    )
                }
            }

            // Metadata & Description
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResolutionBadge(resolution = wallpaper.resolution)
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CardGraphite,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = wallpaper.categoryName,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = wallpaper.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )

                    if (wallpaper.description.isNotBlank()) {
                        Text(
                            text = wallpaper.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Stats Bar
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardGraphite,
                        border = BorderStroke(1.dp, BorderGraphite),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            DetailMetric(Icons.Rounded.HighQuality, wallpaper.resolution, "Qualidade", ElectricCyan)
                            DetailMetric(Icons.Rounded.Download, "${wallpaper.downloadCount}", "Downloads", NeonPurple)
                            DetailMetric(Icons.Rounded.Favorite, "${wallpaper.favoriteCount}", "Favoritos", NeonRose)
                        }
                    }

                    // Tags
                    if (wallpaper.tags.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            wallpaper.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CardGraphite,
                                    border = BorderStroke(1.dp, BorderGraphite)
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Related Wallpapers
            if (related.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionHeader(title = stringResource(R.string.section_related))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(related, key = { it.id }) { item ->
                                WallpaperCard(
                                    wallpaper = item,
                                    isFavorite = item.id in favoriteIds,
                                    onClick = { onWallpaperClick(item.id) },
                                    onToggleFavorite = { onToggleFavorite(item, item.id in favoriteIds) },
                                    modifier = Modifier.width(152.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fixed Bottom Action Bar (Favorite + DOWNLOAD)
        Surface(
            color = ObsidianBlack.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, BorderGraphite),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = { onToggleFavorite(wallpaper, isFavorite) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isFavorite) NeonRose.copy(alpha = 0.16f) else CardGraphite,
                    border = BorderStroke(1.dp, if (isFavorite) NeonRose else BorderGraphite),
                    modifier = Modifier
                        .size(54.dp)
                        .testTag("detail_favorite_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                            tint = if (isFavorite) NeonRose else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                NeonGradientButton(
                    text = stringResource(R.string.action_download),
                    icon = Icons.Rounded.Download,
                    onClick = { onStartDownloadFlow(wallpaper.id) },
                    testTag = "detail_download_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showFullscreen) {
        Dialog(
            onDismissRequest = { showFullscreen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBlack)
                    .clickable { showFullscreen = false }
            ) {
                WallpaperImage(
                    imageUrl = wallpaper.imageUrl,
                    contentDescription = wallpaper.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = { showFullscreen = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(ObsidianBlack.copy(alpha = 0.72f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Fechar",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
