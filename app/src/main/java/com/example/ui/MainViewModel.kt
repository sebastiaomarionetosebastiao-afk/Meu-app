package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConfig
import com.example.data.BundledCatalog
import com.example.data.CategoryDraft
import com.example.data.CategoryItem
import com.example.data.DEFAULT_AD_MESSAGE
import com.example.data.DEFAULT_AD_URL
import com.example.data.DownloadEvent
import com.example.data.FavoriteItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WallpaperDraft
import com.example.data.WallpaperDownloader
import com.example.data.WallpaperItem
import com.example.data.WallpaperRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: WallpaperRepository,
    val currentUserId: String,
    firebaseUser: FirebaseUser?
) : ViewModel() {

    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val _isDownloading = MutableStateFlow(false)
    val isDownloading: StateFlow<Boolean> = _isDownloading.asStateFlow()

    private val _isAdminBusy = MutableStateFlow(false)
    val isAdminBusy: StateFlow<Boolean> = _isAdminBusy.asStateFlow()

    // Search & filter state
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _selectedResolutionFilter = MutableStateFlow("Todas")
    val selectedResolutionFilter: StateFlow<String> = _selectedResolutionFilter.asStateFlow()

    // Ad gate state keyed by wallpaperId so returning from browser unlocks download for THAT wallpaper only
    private val _adOpenedForWallpaper = MutableStateFlow<Set<String>>(emptySet())
    val adOpenedForWallpaper: StateFlow<Set<String>> = _adOpenedForWallpaper.asStateFlow()

    init {
        viewModelScope.launch {
            if (firebaseUser != null) {
                repository.ensureUserProfile(firebaseUser)
                if (isAdmin) {
                    repository.seedInitialDataIfAdmin()
                }
            }
        }
    }

    val categoriesState: StateFlow<UiState<List<CategoryItem>>> = repository.observeCategories()
        .map<List<CategoryItem>, UiState<List<CategoryItem>>> { list ->
            UiState.Success(list.ifEmpty { BundledCatalog.defaultCategories })
        }
        .catch { error ->
            handleStreamError(error, "categories") { emit(UiState.Success(BundledCatalog.defaultCategories)) }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Success(BundledCatalog.defaultCategories)
        )

    val wallpapersState: StateFlow<UiState<List<WallpaperItem>>> =
        repository.observeWallpapers(includeInactiveForAdmin = isAdmin)
            .map<List<WallpaperItem>, UiState<List<WallpaperItem>>> { list ->
                val resolved = list.ifEmpty { BundledCatalog.defaultWallpapers }
                UiState.Success(resolved)
            }
            .catch { error ->
                handleStreamError(error, "wallpapers") { emit(UiState.Error(it)) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> =
        repository.observeFavorites(currentUserId)
            .map<List<FavoriteItem>, UiState<List<FavoriteItem>>> { UiState.Success(it) }
            .catch { error ->
                handleStreamError(error, "favorites") { emit(UiState.Error(it)) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                handleStreamError(error, "userProfile") { emit(UiState.Error(it)) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val appConfigState: StateFlow<AppConfig> = repository.observeAppConfig()
        .catch { error ->
            handleStreamError(error, "appConfig") {
                emit(AppConfig(adUrl = DEFAULT_AD_URL, adMessage = DEFAULT_AD_MESSAGE))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppConfig(adUrl = DEFAULT_AD_URL, adMessage = DEFAULT_AD_MESSAGE)
        )

    val downloadEventsState: StateFlow<UiState<List<DownloadEvent>>> =
        repository.observeDownloadEvents(isAdminView = isAdmin)
            .map<List<DownloadEvent>, UiState<List<DownloadEvent>>> { UiState.Success(it) }
            .catch { error ->
                handleStreamError(error, "downloadEvents") { emit(UiState.Error(it)) }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategoryFilter(categoryId: String?) {
        _selectedCategoryFilter.value = categoryId
    }

    fun selectResolutionFilter(resolution: String) {
        _selectedResolutionFilter.value = resolution
    }

    fun markAdLinkOpened(wallpaperId: String) {
        _adOpenedForWallpaper.value = _adOpenedForWallpaper.value + wallpaperId
    }

    fun resetAdStateForWallpaper(wallpaperId: String) {
        _adOpenedForWallpaper.value = _adOpenedForWallpaper.value - wallpaperId
    }

    fun emitMessage(message: String) {
        _events.tryEmit(message)
    }

    fun toggleFavorite(wallpaper: WallpaperItem, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(wallpaper, currentlyFavorite)
            result.onSuccess {
                _events.tryEmit(
                    if (currentlyFavorite) "Removido dos favoritos."
                    else "Adicionado aos favoritos!"
                )
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Não foi possível atualizar os favoritos.")
            }
        }
    }

    fun removeFavorite(wallpaperId: String) {
        viewModelScope.launch {
            repository.removeFavoriteById(wallpaperId)
                .onSuccess { _events.tryEmit("Removido dos favoritos.") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Erro ao remover favorito.") }
        }
    }

    fun downloadWallpaper(context: Context, wallpaper: WallpaperItem, onSuccess: () -> Unit = {}) {
        if (_isDownloading.value) return
        viewModelScope.launch {
            _isDownloading.value = true
            _events.tryEmit("Download iniciado! A guardar em Pictures/WallpaperWorld…")
            val result = WallpaperDownloader.saveOriginalToGallery(context, wallpaper)
            result.onSuccess {
                repository.recordDownload(wallpaper)
                resetAdStateForWallpaper(wallpaper.id)
                _events.tryEmit("Wallpaper guardado na galeria em qualidade original!")
                onSuccess()
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Erro ao descarregar a imagem.")
            }
            _isDownloading.value = false
        }
    }

    // --- ADMIN ACTIONS ---

    fun seedCatalogManually() {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.seedInitialDataIfAdmin()
                .onSuccess { seeded ->
                    _events.tryEmit(
                        if (seeded) "Catálogo inicial carregado com sucesso!"
                        else "O catálogo inicial já está preenchido."
                    )
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Erro ao carregar catálogo inicial.")
                }
            _isAdminBusy.value = false
        }
    }

    fun saveWallpaper(draft: WallpaperDraft, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.saveWallpaper(draft)
                .onSuccess {
                    _events.tryEmit(
                        if (draft.id.isNullOrBlank()) "Wallpaper adicionado!"
                        else "Wallpaper atualizado!"
                    )
                    onComplete()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Erro ao guardar wallpaper.")
                }
            _isAdminBusy.value = false
        }
    }

    fun deleteWallpaper(wallpaperId: String) {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.deleteWallpaper(wallpaperId)
                .onSuccess { _events.tryEmit("Wallpaper eliminado.") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Erro ao eliminar wallpaper.") }
            _isAdminBusy.value = false
        }
    }

    fun toggleWallpaperActive(item: WallpaperItem) {
        saveWallpaper(
            WallpaperDraft(
                id = item.id,
                title = item.title,
                description = item.description,
                categoryId = item.categoryId,
                categoryName = item.categoryName,
                imageUrl = item.imageUrl,
                resolution = item.resolution,
                tagsCsv = item.tags.joinToString(", "),
                featured = item.featured,
                active = !item.active
            ),
            onComplete = {}
        )
    }

    fun toggleWallpaperFeatured(item: WallpaperItem) {
        saveWallpaper(
            WallpaperDraft(
                id = item.id,
                title = item.title,
                description = item.description,
                categoryId = item.categoryId,
                categoryName = item.categoryName,
                imageUrl = item.imageUrl,
                resolution = item.resolution,
                tagsCsv = item.tags.joinToString(", "),
                featured = !item.featured,
                active = item.active
            ),
            onComplete = {}
        )
    }

    fun saveCategory(draft: CategoryDraft, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.saveCategory(draft)
                .onSuccess {
                    _events.tryEmit(
                        if (draft.id.isNullOrBlank()) "Categoria criada!"
                        else "Categoria atualizada!"
                    )
                    onComplete()
                }
                .onFailure { err ->
                    _events.tryEmit(err.localizedMessage ?: "Erro ao guardar categoria.")
                }
            _isAdminBusy.value = false
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.deleteCategory(categoryId)
                .onSuccess { _events.tryEmit("Categoria eliminada.") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Erro ao eliminar categoria.") }
            _isAdminBusy.value = false
        }
    }

    fun saveAppConfig(adUrl: String, adMessage: String) {
        viewModelScope.launch {
            _isAdminBusy.value = true
            repository.saveAppConfig(adUrl, adMessage)
                .onSuccess { _events.tryEmit("Configuração de publicidade guardada!") }
                .onFailure { err -> _events.tryEmit(err.localizedMessage ?: "Erro ao guardar configuração.") }
            _isAdminBusy.value = false
        }
    }

    private suspend fun handleStreamError(
        error: Throwable,
        tag: String,
        onError: suspend (String) -> Unit
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w("MainVM", "Error observing $tag", rootError)
        onError(rootError.message ?: "Erro ao carregar dados.")
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
