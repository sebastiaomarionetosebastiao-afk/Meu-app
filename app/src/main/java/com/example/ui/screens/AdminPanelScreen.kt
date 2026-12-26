package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.BundledCatalog
import com.example.data.CategoryDraft
import com.example.data.CategoryItem
import com.example.data.DEFAULT_AD_MESSAGE
import com.example.data.DEFAULT_AD_URL
import com.example.data.DownloadEvent
import com.example.data.WallpaperDraft
import com.example.data.WallpaperItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.ResolutionBadge
import com.example.ui.components.WallpaperImage
import com.example.ui.theme.AmberGlow
import com.example.ui.theme.BorderGraphite
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.DeepGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianBlack

@Composable
fun AdminPanelScreen(
    isAdmin: Boolean,
    isBusy: Boolean,
    wallpapers: List<WallpaperItem>,
    categories: List<CategoryItem>,
    downloadEvents: List<DownloadEvent>,
    appConfig: AppConfig,
    onBack: () -> Unit,
    onSaveWallpaper: (WallpaperDraft, () -> Unit) -> Unit,
    onDeleteWallpaper: (String) -> Unit,
    onToggleWallpaperActive: (WallpaperItem) -> Unit,
    onToggleWallpaperFeatured: (WallpaperItem) -> Unit,
    onSaveCategory: (CategoryDraft, () -> Unit) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveAppConfig: (String, String) -> Unit,
    onSeedCatalog: () -> Unit
) {
    if (!isAdmin) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateView(
                title = "Acesso restrito",
                description = stringResource(R.string.admin_access_denied),
                icon = Icons.Rounded.Lock,
                actionLabel = "Voltar",
                onAction = onBack
            )
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingWallpaper by remember { mutableStateOf<WallpaperDraft?>(null) }
    var deletingWallpaper by remember { mutableStateOf<WallpaperItem?>(null) }
    var editingCategory by remember { mutableStateOf<CategoryDraft?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryItem?>(null) }

    val tabs = listOf(
        Triple(stringResource(R.string.admin_tab_wallpapers), Icons.Rounded.Image, "admin_tab_wallpapers"),
        Triple(stringResource(R.string.admin_tab_categories), Icons.Rounded.Category, "admin_tab_categories"),
        Triple(stringResource(R.string.admin_tab_stats), Icons.Rounded.BarChart, "admin_tab_stats"),
        Triple(stringResource(R.string.admin_tab_config), Icons.Rounded.Campaign, "admin_tab_config")
    )

    Scaffold(
        containerColor = ObsidianBlack,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DeepGraphite)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("admin_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Voltar",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.admin_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Gestão de conteúdos e publicidade",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                    }
                }
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DeepGraphite,
                    contentColor = ElectricCyan,
                    edgePadding = 12.dp
                ) {
                    tabs.forEachIndexed { index, (label, icon, tag) ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            modifier = Modifier.testTag(tag),
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text(label, maxLines = 1)
                                }
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) {
                            val defaultCat = categories.firstOrNull()
                            editingWallpaper = WallpaperDraft(
                                categoryId = defaultCat?.id ?: "anime",
                                categoryName = defaultCat?.name ?: "Anime"
                            )
                        } else {
                            editingCategory = CategoryDraft(
                                sortOrder = (categories.maxOfOrNull { it.sortOrder } ?: 0L) + 1L
                            )
                        }
                    },
                    containerColor = NeonPurple,
                    contentColor = Color.White,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .testTag(if (selectedTab == 0) "admin_add_wallpaper_fab" else "admin_add_category_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Adicionar")
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> AdminWallpapersTab(
                wallpapers = wallpapers,
                contentPadding = padding,
                onEdit = { item ->
                    editingWallpaper = WallpaperDraft(
                        id = item.id,
                        title = item.title,
                        description = item.description,
                        categoryId = item.categoryId,
                        categoryName = item.categoryName,
                        imageUrl = item.imageUrl,
                        resolution = item.resolution,
                        tagsCsv = item.tags.joinToString(", "),
                        featured = item.featured,
                        active = item.active
                    )
                },
                onDelete = { deletingWallpaper = it },
                onToggleActive = onToggleWallpaperActive,
                onToggleFeatured = onToggleWallpaperFeatured
            )

            1 -> AdminCategoriesTab(
                categories = categories,
                contentPadding = padding,
                onEdit = { cat ->
                    editingCategory = CategoryDraft(
                        id = cat.id,
                        name = cat.name,
                        description = cat.description,
                        iconKey = cat.iconKey,
                        accentColorHex = cat.accentColorHex,
                        sortOrder = cat.sortOrder
                    )
                },
                onDelete = { deletingCategory = it }
            )

            2 -> AdminStatsTab(
                wallpapers = wallpapers,
                categories = categories,
                downloadEvents = downloadEvents,
                contentPadding = padding
            )

            3 -> AdminConfigTab(
                appConfig = appConfig,
                isBusy = isBusy,
                contentPadding = padding,
                onSaveConfig = onSaveAppConfig,
                onSeedCatalog = onSeedCatalog
            )
        }
    }

    editingWallpaper?.let { draft ->
        WallpaperEditorDialog(
            initial = draft,
            categories = categories.ifEmpty { BundledCatalog.defaultCategories },
            isBusy = isBusy,
            onDismiss = { editingWallpaper = null },
            onSave = { updated -> onSaveWallpaper(updated) { editingWallpaper = null } }
        )
    }

    deletingWallpaper?.let { wp ->
        AlertDialog(
            onDismissRequest = { deletingWallpaper = null },
            containerColor = DeepGraphite,
            title = { Text("Eliminar wallpaper?", color = Color.White) },
            text = { Text("Esta ação remove \"${wp.title}\" do catálogo permanentemente.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteWallpaper(wp.id)
                        deletingWallpaper = null
                    }
                ) {
                    Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingWallpaper = null }) { Text("Cancelar") }
            }
        )
    }

    editingCategory?.let { draft ->
        CategoryEditorDialog(
            initial = draft,
            isBusy = isBusy,
            onDismiss = { editingCategory = null },
            onSave = { updated -> onSaveCategory(updated) { editingCategory = null } }
        )
    }

    deletingCategory?.let { cat ->
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            containerColor = DeepGraphite,
            title = { Text("Eliminar categoria?", color = Color.White) },
            text = { Text("Remover \"${cat.name}\" da lista de categorias?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteCategory(cat.id)
                        deletingCategory = null
                    }
                ) {
                    Text("Eliminar", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AdminWallpapersTab(
    wallpapers: List<WallpaperItem>,
    contentPadding: PaddingValues,
    onEdit: (WallpaperItem) -> Unit,
    onDelete: (WallpaperItem) -> Unit,
    onToggleActive: (WallpaperItem) -> Unit,
    onToggleFeatured: (WallpaperItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 92.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (wallpapers.isEmpty()) {
            item {
                EmptyStateView(
                    title = "Sem wallpapers",
                    description = "Toque no botão + para adicionar o primeiro wallpaper HD ou 4K.",
                    icon = Icons.Rounded.Image
                )
            }
        } else {
            items(wallpapers, key = { it.id }) { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardGraphite,
                    border = BorderStroke(
                        1.dp,
                        if (item.active) BorderGraphite else ErrorRed.copy(alpha = 0.4f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WallpaperImage(
                            imageUrl = item.imageUrl,
                            contentDescription = item.title,
                            modifier = Modifier
                                .width(66.dp)
                                .aspectRatio(0.75f)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ResolutionBadge(resolution = item.resolution)
                                Text(
                                    text = item.categoryName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = "${item.downloadCount} downloads • ${item.favoriteCount} favoritos",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                                IconButton(onClick = { onToggleFeatured(item) }) {
                                    Icon(
                                        imageVector = if (item.featured) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        contentDescription = "Destaque",
                                        tint = if (item.featured) AmberGlow else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { onToggleActive(item) }) {
                                    Icon(
                                        imageVector = if (item.active) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                        contentDescription = "Visibilidade",
                                        tint = if (item.active) EmeraldGlow else ErrorRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { onEdit(item) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Editar",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(onClick = { onDelete(item) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Eliminar",
                                        tint = ErrorRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCategoriesTab(
    categories: List<CategoryItem>,
    contentPadding: PaddingValues,
    onEdit: (CategoryItem) -> Unit,
    onDelete: (CategoryItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 92.dp
        ),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories, key = { it.id }) { cat ->
            val accent = BundledCatalog.parseAccentColor(cat.accentColorHex)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardGraphite,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = BundledCatalog.resolveCategoryIcon(cat.iconKey),
                            contentDescription = cat.name,
                            tint = accent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cat.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            cat.description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { onEdit(cat) }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar", tint = ElectricCyan)
                    }
                    IconButton(onClick = { onDelete(cat) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Eliminar", tint = ErrorRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminStatsTab(
    wallpapers: List<WallpaperItem>,
    categories: List<CategoryItem>,
    downloadEvents: List<DownloadEvent>,
    contentPadding: PaddingValues
) {
    val totalDownloads = wallpapers.sumOf { it.downloadCount }
    val totalFavorites = wallpapers.sumOf { it.favoriteCount }
    val popularTop = remember(wallpapers) {
        wallpapers.sortedByDescending { it.downloadCount * 2 + it.favoriteCount }.take(8)
    }
    val maxScore = (popularTop.maxOfOrNull { it.downloadCount * 2 + it.favoriteCount } ?: 1L).coerceAtLeast(1L)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 36.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard("Wallpapers", "${wallpapers.size}", Icons.Rounded.Image, NeonPurple, Modifier.weight(1f))
                AdminKpiCard("Downloads", "$totalDownloads", Icons.Rounded.Download, ElectricCyan, Modifier.weight(1f))
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AdminKpiCard("Favoritos", "$totalFavorites", Icons.Rounded.Favorite, NeonRose, Modifier.weight(1f))
                AdminKpiCard("Categorias", "${categories.size}", Icons.Rounded.Category, EmeraldGlow, Modifier.weight(1f))
            }
        }
        item {
            Text(
                text = "Wallpapers mais populares",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        items(popularTop, key = { "stat_${it.id}" }) { wp ->
            val score = wp.downloadCount * 2 + wp.favoriteCount
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CardGraphite,
                border = BorderStroke(1.dp, BorderGraphite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            wp.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${wp.downloadCount} ↓  ${wp.favoriteCount} ♥",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (score.toFloat() / maxScore.toFloat()).coerceIn(0.04f, 1f) },
                        color = NeonPurple,
                        trackColor = ObsidianBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        if (downloadEvents.isNotEmpty()) {
            item {
                Text(
                    text = "Downloads recentes (${downloadEvents.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            items(downloadEvents.take(15), key = { it.id }) { ev ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CardGraphite,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.wallpaperTitle, style = MaterialTheme.typography.bodyLarge, color = Color.White)
                            Text(
                                "${ev.categoryName} • ${ev.resolution}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminConfigTab(
    appConfig: AppConfig,
    isBusy: Boolean,
    contentPadding: PaddingValues,
    onSaveConfig: (String, String) -> Unit,
    onSeedCatalog: () -> Unit
) {
    var adUrl by remember(appConfig.adUrl) { mutableStateOf(appConfig.adUrl.ifBlank { DEFAULT_AD_URL }) }
    var adMessage by remember(appConfig.adMessage) { mutableStateOf(appConfig.adMessage.ifBlank { DEFAULT_AD_MESSAGE }) }

    LaunchedEffect(appConfig.adUrl, appConfig.adMessage) {
        if (appConfig.adUrl.isNotBlank()) adUrl = appConfig.adUrl
        if (appConfig.adMessage.isNotBlank()) adMessage = appConfig.adMessage
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CardGraphite,
        unfocusedContainerColor = CardGraphite,
        focusedBorderColor = ElectricCyan,
        unfocusedBorderColor = BorderGraphite
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 14.dp,
            bottom = contentPadding.calculateBottomPadding() + 36.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardGraphite,
                border = BorderStroke(1.dp, BorderGraphite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Monetização por Publicidade",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Este link é aberto no navegador quando o utilizador toca em CONTINUAR antes de descarregar qualquer wallpaper.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = adUrl,
                        onValueChange = { adUrl = it },
                        label = { Text("Link de publicidade (URL)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_url_input")
                    )
                    OutlinedTextField(
                        value = adMessage,
                        onValueChange = { adMessage = it },
                        label = { Text("Mensagem antes do download") },
                        minLines = 2,
                        maxLines = 4,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_message_input")
                    )
                    NeonGradientButton(
                        text = "Guardar configuração",
                        icon = Icons.Rounded.Save,
                        enabled = !isBusy,
                        onClick = { onSaveConfig(adUrl, adMessage) },
                        testTag = "admin_save_ad_config_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardGraphite,
                border = BorderStroke(1.dp, NeonPurple.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Catálogo Inicial",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = "Garante que as 10 categorias oficiais e os wallpapers iniciais incluídos estejam guardados no Firestore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = onSeedCatalog,
                        enabled = !isBusy,
                        border = BorderStroke(1.dp, ElectricCyan),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_seed_catalog_button")
                    ) {
                        Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(8.dp))
                        Text("Carregar Catálogo Inicial", color = ElectricCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardGraphite,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Text(
                value,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
