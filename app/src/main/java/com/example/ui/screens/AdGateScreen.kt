package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppConfig
import com.example.data.DEFAULT_AD_MESSAGE
import com.example.data.DEFAULT_AD_URL
import com.example.data.WallpaperItem
import com.example.ui.components.EmptyStateView
import com.example.ui.components.NeonGradientButton
import com.example.ui.components.ResolutionBadge
import com.example.ui.components.WallpaperImage
import com.example.ui.theme.BorderGraphite
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack

@Composable
fun AdGateScreen(
    wallpaper: WallpaperItem?,
    appConfig: AppConfig,
    hasOpenedAdLink: Boolean,
    isDownloading: Boolean,
    onMarkAdOpened: (String) -> Unit,
    onDownloadOriginal: (WallpaperItem) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var launchError by remember { mutableStateOf<String?>(null) }

    if (wallpaper == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ObsidianBlack),
            contentAlignment = Alignment.Center
        ) {
            EmptyStateView(
                title = "Wallpaper indisponível",
                description = "Não foi possível carregar este wallpaper.",
                actionLabel = "Voltar",
                onAction = onBack
            )
        }
        return
    }

    val adUrl = appConfig.adUrl.ifBlank { DEFAULT_AD_URL }
    val adMessage = appConfig.adMessage.ifBlank { DEFAULT_AD_MESSAGE }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("ad_gate_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Voltar",
                    tint = Color.White
                )
            }
            Text(
                text = "Preparar Download",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Preview thumbnail of selected wallpaper
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardGraphite,
                border = BorderStroke(1.dp, BorderGraphite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    WallpaperImage(
                        imageUrl = wallpaper.imageUrl,
                        contentDescription = wallpaper.title,
                        modifier = Modifier
                            .width(74.dp)
                            .aspectRatio(0.75f)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = wallpaper.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ResolutionBadge(resolution = wallpaper.resolution)
                            Text(
                                text = wallpaper.categoryName,
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }
                        Text(
                            text = "Ficheiro original preservado",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Monetization Gate Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = CardGraphite,
                border = BorderStroke(
                    1.dp,
                    Brush.linearGradient(
                        if (hasOpenedAdLink) listOf(EmeraldGlow, ElectricCyan)
                        else listOf(NeonPurple, ElectricCyan)
                    )
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    (if (hasOpenedAdLink) EmeraldGlow else NeonPurple).copy(alpha = 0.14f),
                                    Color.Transparent
                                )
                            )
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                (if (hasOpenedAdLink) EmeraldGlow else NeonPurple).copy(alpha = 0.2f)
                            )
                            .border(
                                1.5.dp,
                                if (hasOpenedAdLink) EmeraldGlow else ElectricCyan,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasOpenedAdLink) Icons.Rounded.CheckCircle else Icons.Rounded.VolunteerActivism,
                            contentDescription = null,
                            tint = if (hasOpenedAdLink) EmeraldGlow else ElectricCyan,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = if (hasOpenedAdLink) "Download Liberado" else stringResource(R.string.ad_gate_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = adMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.92f),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (hasOpenedAdLink) {
                            stringResource(R.string.ad_returned_hint)
                        } else {
                            stringResource(R.string.ad_gate_hint)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (launchError != null) {
                        Text(
                            text = launchError ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorRed,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Step Indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepDot("1", "Publicidade", active = !hasOpenedAdLink, done = hasOpenedAdLink)
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 12.dp)
                                .width(32.dp)
                                .height(2.dp)
                                .background(if (hasOpenedAdLink) EmeraldGlow else BorderGraphite)
                        )
                        StepDot("2", "Download", active = hasOpenedAdLink, done = false)
                    }

                    Spacer(Modifier.height(4.dp))

                    if (!hasOpenedAdLink) {
                        NeonGradientButton(
                            text = stringResource(R.string.action_continue),
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            onClick = {
                                launchError = null
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(adUrl))
                                    context.startActivity(intent)
                                }.onSuccess {
                                    // Mark ad link as opened by user action so when returning, the download CTA is ready.
                                    // We never claim the ad was watched or verified.
                                    onMarkAdOpened(wallpaper.id)
                                }.onFailure {
                                    launchError = "Não foi possível abrir o link de publicidade no navegador."
                                    onMarkAdOpened(wallpaper.id)
                                }
                            },
                            testTag = "ad_continue_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        if (isDownloading) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CardGraphite,
                                border = BorderStroke(1.dp, ElectricCyan),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(22.dp),
                                        color = ElectricCyan,
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = "A guardar na galeria…",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            NeonGradientButton(
                                text = stringResource(R.string.action_download_wallpaper),
                                icon = Icons.Rounded.Download,
                                onClick = { onDownloadOriginal(wallpaper) },
                                testTag = "final_download_wallpaper_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderGraphite),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ad_return_button")
                        ) {
                            Text(stringResource(R.string.action_return_to_app))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepDot(number: String, label: String, active: Boolean, done: Boolean) {
    val color = when {
        done -> EmeraldGlow
        active -> ElectricCyan
        else -> BorderGraphite
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = if (done || active) 0.25f else 0.35f))
                .border(1.dp, color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (done) "✓" else number,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (done || active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active || done) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
