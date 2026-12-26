package com.example.ui.screens

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BundledCatalog
import com.example.data.CategoryDraft
import com.example.data.CategoryItem
import com.example.data.ResolutionOptions
import com.example.data.WallpaperDraft
import com.example.ui.components.WallpaperImage
import com.example.ui.theme.BorderGraphite
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.DeepGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NeonPurple
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WallpaperEditorDialog(
    initial: WallpaperDraft,
    categories: List<CategoryItem>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (WallpaperDraft) -> Unit
) {
    val context = LocalContext.current
    var draft by remember(initial) { mutableStateOf(initial) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Zero-permission Android Photo Picker for selecting a real local image file
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val (fileUri, detectedRes) = copyPickedImageToInternal(context, uri)
                draft = draft.copy(
                    imageUrl = fileUri,
                    resolution = detectedRes
                )
                localError = null
            }.onFailure { err ->
                localError = err.localizedMessage ?: "Não foi possível ler a imagem selecionada."
            }
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CardGraphite,
        unfocusedContainerColor = CardGraphite,
        focusedBorderColor = ElectricCyan,
        unfocusedBorderColor = BorderGraphite
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepGraphite,
        title = {
            Text(
                text = if (draft.id.isNullOrBlank()) "Adicionar Wallpaper" else "Editar Wallpaper",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (draft.imageUrl.isNotBlank()) {
                    WallpaperImage(
                        imageUrl = draft.imageUrl,
                        contentDescription = "Pré-visualização",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }

                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("admin_pick_image_button")
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = ElectricCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("Escolher imagem da galeria", color = ElectricCyan)
                }

                Text(
                    text = "Nota: Para partilhar com outros utilizadores na nuvem, use uma URL direta HTTPS (o Firebase Storage não está provisionado neste ambiente).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = draft.imageUrl,
                    onValueChange = { draft = draft.copy(imageUrl = it); localError = null },
                    label = { Text("URL da imagem (HTTPS) ou ficheiro") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_wp_url_input")
                )

                OutlinedTextField(
                    value = draft.title,
                    onValueChange = { draft = draft.copy(title = it); localError = null },
                    label = { Text("Nome do wallpaper *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_wp_title_input")
                )

                OutlinedTextField(
                    value = draft.description,
                    onValueChange = { draft = draft.copy(description = it) },
                    label = { Text("Descrição") },
                    minLines = 2,
                    maxLines = 3,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Categoria",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = draft.categoryId == cat.id,
                            onClick = { draft = draft.copy(categoryId = cat.id, categoryName = cat.name) },
                            label = { Text(cat.name) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                Text(
                    text = "Resolução",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ResolutionOptions.forEach { res ->
                        FilterChip(
                            selected = draft.resolution == res,
                            onClick = { draft = draft.copy(resolution = res) },
                            label = { Text(res) },
                            modifier = Modifier.height(48.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = draft.tagsCsv,
                    onValueChange = { draft = draft.copy(tagsCsv = it) },
                    label = { Text("Etiquetas (separadas por vírgula)") },
                    placeholder = { Text("anime, naruto, 4k, personagem") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Destaque no banner", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Switch(
                        checked = draft.featured,
                        onCheckedChange = { draft = draft.copy(featured = it) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Visível no catálogo", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Switch(
                        checked = draft.active,
                        onCheckedChange = { draft = draft.copy(active = it) }
                    )
                }

                if (localError != null) {
                    Text(
                        text = localError ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ErrorRed
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isBusy,
                onClick = {
                    val url = draft.imageUrl.trim()
                    when {
                        draft.title.trim().length < 2 ->
                            localError = "Informe um nome com pelo menos 2 caracteres."
                        !(url.startsWith("https://") || url.startsWith("bundled:") || url.startsWith("file://")) ->
                            localError = "Informe uma URL HTTPS válida ou escolha uma imagem."
                        else -> onSave(draft)
                    }
                },
                modifier = Modifier.testTag("admin_wp_save_button")
            ) {
                Text("Guardar", color = ElectricCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    initial: CategoryDraft,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (CategoryDraft) -> Unit
) {
    var draft by remember(initial) { mutableStateOf(initial) }
    var orderText by remember(initial) { mutableStateOf(initial.sortOrder.toString()) }
    var localError by remember { mutableStateOf<String?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = CardGraphite,
        unfocusedContainerColor = CardGraphite,
        focusedBorderColor = NeonPurple,
        unfocusedBorderColor = BorderGraphite
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepGraphite,
        title = {
            Text(
                text = if (draft.id.isNullOrBlank()) "Nova Categoria" else "Editar Categoria",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { draft = draft.copy(name = it); localError = null },
                    label = { Text("Nome da categoria *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_cat_name_input")
                )

                OutlinedTextField(
                    value = draft.description,
                    onValueChange = { draft = draft.copy(description = it) },
                    label = { Text("Descrição") },
                    minLines = 2,
                    maxLines = 3,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = orderText,
                    onValueChange = {
                        orderText = it.filter(Char::isDigit).take(3)
                        draft = draft.copy(sortOrder = orderText.toLongOrNull() ?: 0L)
                    },
                    label = { Text("Ordem de exibição") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Ícone", style = MaterialTheme.typography.labelMedium, color = Color.White)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BundledCatalog.availableIconKeys.forEach { (key, label) ->
                        val selected = draft.iconKey == key
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) NeonPurple.copy(alpha = 0.25f) else CardGraphite,
                            border = BorderStroke(1.dp, if (selected) NeonPurple else BorderGraphite),
                            modifier = Modifier
                                .height(48.dp)
                                .clickable { draft = draft.copy(iconKey = key) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = BundledCatalog.resolveCategoryIcon(key),
                                    contentDescription = label,
                                    tint = if (selected) ElectricCyan else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }

                Text("Cor de destaque", style = MaterialTheme.typography.labelMedium, color = Color.White)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BundledCatalog.availableAccentHexes.forEach { hex ->
                        val color = BundledCatalog.parseAccentColor(hex)
                        val selected = draft.accentColorHex.equals(hex, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { draft = draft.copy(accentColorHex = hex) },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) Color.White else BorderGraphite,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selecionado",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (localError != null) {
                    Text(localError ?: "", color = ErrorRed, style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isBusy,
                onClick = {
                    if (draft.name.trim().length < 2) {
                        localError = "O nome deve ter pelo menos 2 caracteres."
                    } else {
                        onSave(draft)
                    }
                },
                modifier = Modifier.testTag("admin_cat_save_button")
            ) {
                Text("Guardar", color = ElectricCyan, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

private fun copyPickedImageToInternal(context: Context, uri: Uri): Pair<String, String> {
    val resolver = context.contentResolver
    val dir = File(context.filesDir, "admin_wallpapers").apply { mkdirs() }
    val mime = resolver.getType(uri).orEmpty()
    val ext = when {
        mime.contains("png") -> "png"
        mime.contains("webp") -> "webp"
        else -> "jpg"
    }
    val dest = File(dir, "wp_${System.currentTimeMillis()}.$ext")
    resolver.openInputStream(uri)?.use { input ->
        FileOutputStream(dest).use { output ->
            input.copyTo(output)
        }
    } ?: throw IllegalStateException("Não foi possível abrir a imagem selecionada.")

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(dest.absolutePath, bounds)
    val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
    val isVertical = bounds.outHeight > bounds.outWidth
    val resolution = when {
        maxDim >= 2160 && isVertical -> "4K Vertical"
        maxDim >= 2160 -> "4K"
        isVertical -> "HD Vertical"
        else -> "HD"
    }
    return "file://${dest.absolutePath}" to resolution
}
