package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val ADMIN_EMAIL = "sebastiaomarionetosebastiao@gmail.com"
const val DEFAULT_AD_URL = "https://uplcm.com/4/12573987"
const val DEFAULT_AD_MESSAGE = "Antes de descarregar, apoie a nossa plataforma através da publicidade."

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val totalDownloads: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FavoriteItem(
    @DocumentId val id: String = "",
    val wallpaperId: String = "",
    val title: String = "",
    val imageUrl: String = "",
    val categoryName: String = "",
    val resolution: String = "4K",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CategoryItem(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val iconKey: String = "auto_awesome",
    val accentColorHex: String = "#A855F7",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WallpaperItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val imageUrl: String = "",
    val resolution: String = "4K",
    val tags: List<String> = emptyList(),
    val downloadCount: Long = 0L,
    val favoriteCount: Long = 0L,
    val featured: Boolean = false,
    val active: Boolean = true,
    val uploadedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val adUrl: String = DEFAULT_AD_URL,
    val adMessage: String = DEFAULT_AD_MESSAGE,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DownloadEvent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val wallpaperId: String = "",
    val wallpaperTitle: String = "",
    val categoryName: String = "",
    val resolution: String = "4K",
    @ServerTimestamp val createdAt: Timestamp? = null
)

val ResolutionOptions = listOf("4K", "HD", "4K Vertical", "HD Vertical")

data class WallpaperDraft(
    val id: String? = null,
    val title: String = "",
    val description: String = "",
    val categoryId: String = "anime",
    val categoryName: String = "Anime",
    val imageUrl: String = "",
    val resolution: String = "4K",
    val tagsCsv: String = "",
    val featured: Boolean = false,
    val active: Boolean = true
)

data class CategoryDraft(
    val id: String? = null,
    val name: String = "",
    val description: String = "",
    val iconKey: String = "auto_awesome",
    val accentColorHex: String = "#A855F7",
    val sortOrder: Long = 10L
)
