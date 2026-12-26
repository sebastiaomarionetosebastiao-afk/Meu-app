package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.util.concurrent.TimeUnit

object WallpaperDownloader {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    /**
     * Downloads the original-quality wallpaper image bytes into MediaStore (Pictures/WallpaperWorld)
     * without recompressing. Works with zero broad storage permissions on Android 10+.
     */
    suspend fun saveOriginalToGallery(
        context: Context,
        wallpaper: WallpaperItem
    ): Result<Uri> = withContext(Dispatchers.IO) {
        val appContext = context.applicationContext
        val safeTitle = wallpaper.title
            .replace(Regex("[^a-zA-Z0-9_\\- ]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .ifBlank { "wallpaper" }
            .take(50)

        var insertedUri: Uri? = null
        try {
            val sourceMimeAndStream = openOriginalStream(appContext, wallpaper.imageUrl)
            val mimeType = sourceMimeAndStream.first
            val ext = when {
                mimeType.contains("png", ignoreCase = true) -> "png"
                mimeType.contains("webp", ignoreCase = true) -> "webp"
                else -> "jpg"
            }
            val fileName = "${safeTitle}_${System.currentTimeMillis()}.$ext"

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, mimeType)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WallpaperWorld")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val resolver = appContext.contentResolver
            val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val uri = resolver.insert(collection, values)
                ?: throw IllegalStateException("Não foi possível criar o ficheiro na galeria.")
            insertedUri = uri

            sourceMimeAndStream.second.use { input ->
                resolver.openOutputStream(uri)?.use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                } ?: throw IllegalStateException("Não foi possível escrever a imagem na galeria.")
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val completeValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, completeValues, null, null)
            }

            Result.success(uri)
        } catch (e: Exception) {
            insertedUri?.let { uri ->
                runCatching { appContext.contentResolver.delete(uri, null, null) }
            }
            Result.failure(e)
        }
    }

    private fun openOriginalStream(context: Context, imageUrl: String): Pair<String, InputStream> {
        val trimmed = imageUrl.trim()
        val bundledRes = BundledCatalog.resolveBundledDrawableRes(trimmed)
        if (bundledRes != null) {
            val stream = context.resources.openRawResource(bundledRes)
            return "image/jpeg" to stream
        }

        if (trimmed.startsWith("file://")) {
            val path = Uri.parse(trimmed).path
                ?: throw IllegalArgumentException("Caminho de ficheiro local inválido.")
            val file = File(path)
            require(file.exists()) { "O ficheiro local já não existe neste dispositivo." }
            val mime = when (file.extension.lowercase()) {
                "png" -> "image/png"
                "webp" -> "image/webp"
                else -> "image/jpeg"
            }
            return mime to FileInputStream(file)
        }

        require(trimmed.startsWith("https://")) {
            "Apenas URLs HTTPS válidas ou imagens incluídas podem ser descarregadas."
        }

        val request = Request.Builder()
            .url(trimmed)
            .header("User-Agent", "WallpaperWorld-Android/1.0")
            .build()

        val response = httpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            response.close()
            throw IllegalStateException("Falha ao transferir imagem (HTTP ${response.code}).")
        }
        val body = response.body ?: run {
            response.close()
            throw IllegalStateException("Resposta de imagem vazia.")
        }
        val contentType = response.header("Content-Type")?.substringBefore(';')?.trim()?.lowercase()
        val mime = when {
            contentType == "image/png" || trimmed.lowercase().endsWith(".png") -> "image/png"
            contentType == "image/webp" || trimmed.lowercase().endsWith(".webp") -> "image/webp"
            else -> "image/jpeg"
        }
        return mime to body.byteStream()
    }
}
