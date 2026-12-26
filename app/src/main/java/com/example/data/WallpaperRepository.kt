package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class WallpaperRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("É necessário iniciar sessão com Google primeiro.")

    fun isCurrentUserAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun ensureUserProfile(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val docRef = db.collection("users").document(uid)
        return try {
            val snap = docRef.get().await()
            val safeName = (user.displayName ?: user.email?.substringBefore('@') ?: "Utilizador")
                .trim()
                .ifBlank { "Utilizador" }
                .take(100)
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to user.email?.take(200),
                    "photoUrl" to user.photoUrl?.toString()?.take(1000),
                    "totalDownloads" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to safeName,
                    "email" to user.email?.take(200),
                    "photoUrl" to user.photoUrl?.toString()?.take(1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun seedInitialDataIfAdmin(): Result<Boolean> {
        if (!isCurrentUserAdmin()) return Result.success(false)
        val uid = auth.currentUser?.uid ?: return Result.success(false)
        return try {
            var seeded = false

            // 1. Seed /config/app if missing
            val configRef = db.collection("config").document("app")
            if (!configRef.get().await().exists()) {
                configRef.set(
                    mapOf(
                        "adUrl" to DEFAULT_AD_URL,
                        "adMessage" to DEFAULT_AD_MESSAGE,
                        "updatedBy" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                seeded = true
            }

            // 2. Seed official 10 categories if empty
            val existingCats = db.collection("categories").limit(1).get().await()
            if (existingCats.isEmpty) {
                val batch = db.batch()
                BundledCatalog.defaultCategories.forEach { cat ->
                    val ref = db.collection("categories").document(cat.id)
                    batch.set(
                        ref,
                        mapOf(
                            "name" to cat.name,
                            "description" to cat.description,
                            "iconKey" to cat.iconKey,
                            "accentColorHex" to cat.accentColorHex,
                            "sortOrder" to cat.sortOrder,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
                seeded = true
            }

            // 3. Seed 5 real bundled 4K wallpapers if empty
            val existingWalls = db.collection("wallpapers").limit(1).get().await()
            if (existingWalls.isEmpty) {
                val batch = db.batch()
                BundledCatalog.defaultWallpapers.forEach { w ->
                    val ref = db.collection("wallpapers").document(w.id)
                    batch.set(
                        ref,
                        mapOf(
                            "title" to w.title,
                            "description" to w.description,
                            "categoryId" to w.categoryId,
                            "categoryName" to w.categoryName,
                            "imageUrl" to w.imageUrl,
                            "resolution" to w.resolution,
                            "tags" to w.tags,
                            "downloadCount" to 0L,
                            "favoriteCount" to 0L,
                            "featured" to w.featured,
                            "active" to true,
                            "uploadedBy" to uid,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                batch.commit().await()
                seeded = true
            }

            Result.success(seeded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed")
            Result.failure(e)
        }
    }

    fun observeCategories(): Flow<List<CategoryItem>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("categories")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CategoryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    logStreamError(error, uid, OperationType.LIST, "categories")
                    throw error
                }
        )
    }

    fun observeWallpapers(includeInactiveForAdmin: Boolean): Flow<List<WallpaperItem>> = flow {
        val uid = requireUserId()
        val query = if (includeInactiveForAdmin && isCurrentUserAdmin()) {
            db.collection("wallpapers")
        } else {
            db.collection("wallpapers").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        WallpaperItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, uid, OperationType.LIST, "wallpapers")
                    throw error
                }
        )
    }

    fun observeFavorites(userId: String): Flow<List<FavoriteItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessão alterada." }
        val path = "users/$uid/favorites"
        emitAll(
            db.collection("users").document(uid).collection("favorites")
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        FavoriteItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamError(error, uid, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Sessão alterada." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamError(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val uid = requireUserId()
        val path = "config/app"
        emitAll(
            db.collection("config").document("app")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(
                            AppConfig::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: AppConfig(adUrl = DEFAULT_AD_URL, adMessage = DEFAULT_AD_MESSAGE)
                    } else {
                        AppConfig(adUrl = DEFAULT_AD_URL, adMessage = DEFAULT_AD_MESSAGE)
                    }
                }
                .catch { error ->
                    logStreamError(error, uid, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeDownloadEvents(isAdminView: Boolean): Flow<List<DownloadEvent>> = flow {
        val uid = requireUserId()
        val query = if (isAdminView && isCurrentUserAdmin()) {
            db.collection("download_events")
        } else {
            db.collection("download_events").whereEqualTo("userId", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        DownloadEvent::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamError(error, uid, OperationType.LIST, "download_events")
                    throw error
                }
        )
    }

    suspend fun toggleFavorite(wallpaper: WallpaperItem, currentlyFavorite: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid
        val favPath = "users/${uid ?: "anon"}/favorites/${wallpaper.id}"
        return try {
            val verifiedUid = requireUserId()
            require(wallpaper.id.isNotBlank()) { "ID de wallpaper inválido." }
            val favRef = db.collection("users").document(verifiedUid)
                .collection("favorites").document(wallpaper.id)
            val wallRef = db.collection("wallpapers").document(wallpaper.id)

            if (currentlyFavorite) {
                favRef.delete().await()
                if (wallpaper.favoriteCount > 0L) {
                    runCatching {
                        wallRef.update(
                            mapOf(
                                "favoriteCount" to FieldValue.increment(-1L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            } else {
                favRef.set(
                    mapOf(
                        "wallpaperId" to wallpaper.id,
                        "title" to wallpaper.title.take(100).ifBlank { "Wallpaper" },
                        "imageUrl" to wallpaper.imageUrl.take(1500),
                        "categoryName" to wallpaper.categoryName.take(60).ifBlank { "HD e 4K" },
                        "resolution" to wallpaper.resolution.take(40).ifBlank { "4K" },
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                runCatching {
                    wallRef.update(
                        mapOf(
                            "favoriteCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, favPath)
            Result.failure(e)
        }
    }

    suspend fun removeFavoriteById(wallpaperId: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val favPath = "users/${uid ?: "anon"}/favorites/$wallpaperId"
        return try {
            val verifiedUid = requireUserId()
            db.collection("users").document(verifiedUid)
                .collection("favorites").document(wallpaperId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, favPath)
            Result.failure(e)
        }
    }

    suspend fun recordDownload(wallpaper: WallpaperItem): Result<Unit> {
        val uid = auth.currentUser?.uid
        val wallPath = "wallpapers/${wallpaper.id}"
        return try {
            val verifiedUid = requireUserId()
            // 1. Increment wallpaper download count
            runCatching {
                db.collection("wallpapers").document(wallpaper.id).update(
                    mapOf(
                        "downloadCount" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }.onFailure {
                handleFirestoreError(it, OperationType.UPDATE, wallPath)
            }

            // 2. Increment user's total downloads
            runCatching {
                db.collection("users").document(verifiedUid).update(
                    mapOf(
                        "totalDownloads" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }.onFailure {
                handleFirestoreError(it, OperationType.UPDATE, "users/$verifiedUid")
            }

            // 3. Log immutable download event
            val eventId = "dl_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            db.collection("download_events").document(eventId).set(
                mapOf(
                    "userId" to verifiedUid,
                    "wallpaperId" to wallpaper.id,
                    "wallpaperTitle" to wallpaper.title.take(100).ifBlank { "Wallpaper" },
                    "categoryName" to wallpaper.categoryName.take(60).ifBlank { "HD e 4K" },
                    "resolution" to wallpaper.resolution.take(40).ifBlank { "4K" },
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "download_events")
            Result.failure(e)
        }
    }

    // --- ADMIN OPERATIONS ---

    suspend fun saveWallpaper(draft: WallpaperDraft): Result<String> {
        val docId = draft.id?.takeIf { it.isNotBlank() }
            ?: "wp_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val path = "wallpapers/$docId"
        return try {
            val uid = requireUserId()
            check(isCurrentUserAdmin()) { "Acesso negado: apenas administrador." }

            val title = draft.title.trim()
            require(title.length in 2..100) { "O nome deve ter entre 2 e 100 caracteres." }
            val imageUrl = draft.imageUrl.trim()
            require(
                imageUrl.startsWith("https://") ||
                    imageUrl.startsWith("bundled:") ||
                    imageUrl.startsWith("file://")
            ) { "Informe uma URL HTTPS válida ou escolha uma imagem." }

            val tags = draft.tagsCsv
                .split(",")
                .map { it.trim().lowercase().take(40) }
                .filter { it.isNotBlank() }
                .distinct()
                .take(12)

            val docRef = db.collection("wallpapers").document(docId)
            if (draft.id.isNullOrBlank()) {
                docRef.set(
                    mapOf(
                        "title" to title,
                        "description" to draft.description.trim().take(500),
                        "categoryId" to draft.categoryId.trim().take(64),
                        "categoryName" to draft.categoryName.trim().take(60),
                        "imageUrl" to imageUrl.take(1500),
                        "resolution" to draft.resolution.trim().take(40),
                        "tags" to tags,
                        "downloadCount" to 0L,
                        "favoriteCount" to 0L,
                        "featured" to draft.featured,
                        "active" to draft.active,
                        "uploadedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "title" to title,
                        "description" to draft.description.trim().take(500),
                        "categoryId" to draft.categoryId.trim().take(64),
                        "categoryName" to draft.categoryName.trim().take(60),
                        "imageUrl" to imageUrl.take(1500),
                        "resolution" to draft.resolution.trim().take(40),
                        "tags" to tags,
                        "featured" to draft.featured,
                        "active" to draft.active,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWallpaper(wallpaperId: String): Result<Unit> {
        val path = "wallpapers/$wallpaperId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Acesso negado." }
            db.collection("wallpapers").document(wallpaperId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveCategory(draft: CategoryDraft): Result<String> {
        val docId = draft.id?.takeIf { it.isNotBlank() }
            ?: BundledCatalog.slugifyCategoryId(draft.name)
        val path = "categories/$docId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Acesso negado." }
            val name = draft.name.trim()
            require(name.length in 2..40) { "O nome da categoria deve ter entre 2 e 40 caracteres." }
            val hex = if (draft.accentColorHex.matches(Regex("^#[0-9A-Fa-f]{6}$"))) {
                draft.accentColorHex
            } else {
                "#A855F7"
            }

            val docRef = db.collection("categories").document(docId)
            val exists = if (!draft.id.isNullOrBlank()) true else docRef.get().await().exists()
            if (!exists) {
                docRef.set(
                    mapOf(
                        "name" to name,
                        "description" to draft.description.trim().take(200),
                        "iconKey" to draft.iconKey.ifBlank { "auto_awesome" }.take(40),
                        "accentColorHex" to hex,
                        "sortOrder" to draft.sortOrder.coerceIn(0L, 999L),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to name,
                        "description" to draft.description.trim().take(200),
                        "iconKey" to draft.iconKey.ifBlank { "auto_awesome" }.take(40),
                        "accentColorHex" to hex,
                        "sortOrder" to draft.sortOrder.coerceIn(0L, 999L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val path = "categories/$categoryId"
        return try {
            requireUserId()
            check(isCurrentUserAdmin()) { "Acesso negado." }
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAppConfig(adUrl: String, adMessage: String): Result<Unit> {
        val path = "config/app"
        return try {
            val uid = requireUserId()
            check(isCurrentUserAdmin()) { "Acesso negado." }
            val cleanUrl = adUrl.trim()
            require(
                cleanUrl.length in 10..500 &&
                    (cleanUrl.startsWith("https://") || cleanUrl.startsWith("http://"))
            ) { "Informe um link válido começando por https:// ou http://" }
            val cleanMsg = adMessage.trim()
            require(cleanMsg.length in 5..300) { "A mensagem deve ter entre 5 e 300 caracteres." }

            val docRef = db.collection("config").document("app")
            val payload = mapOf(
                "adUrl" to cleanUrl,
                "adMessage" to cleanMsg,
                "updatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (docRef.get().await().exists()) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun logStreamError(
        error: Throwable,
        expectedUid: String,
        op: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: error
        if (auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        } else {
            Log.d("WallpaperRepo", "Ignoring teardown error after sign-out on $path")
        }
    }
}
