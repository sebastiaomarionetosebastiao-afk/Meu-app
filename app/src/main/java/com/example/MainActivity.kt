package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.auth.signOutUser
import com.example.data.BundledCatalog
import com.example.data.UiState
import com.example.data.WallpaperRepository
import com.example.ui.MainViewModel
import com.example.ui.screens.AdGateScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.WallpaperDetailScreen
import com.example.ui.theme.CardGraphite
import com.example.ui.theme.DeepGraphite
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.WallpaperWorldTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val TopLevelDestinations = listOf(
    NavDestination("home", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination("categories", R.string.nav_categories, Icons.Rounded.Category, Icons.Outlined.Category, "nav_categories"),
    NavDestination("search", R.string.nav_search, Icons.Rounded.Search, Icons.Outlined.Search, "nav_search"),
    NavDestination("favorites", R.string.nav_favorites, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_favorites"),
    NavDestination("profile", R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
)

private const val ROUTE_CATEGORY_DETAIL = "category/{categoryId}"
private const val ROUTE_DETAIL = "detail/{wallpaperId}"
private const val ROUTE_AD_GATE = "ad_gate/{wallpaperId}"
private const val ROUTE_ADMIN = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WallpaperWorldTheme {
                AppContent()
            }
        }
    }
}

@Composable
private fun AppContent() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        val uid = user.uid
        key(uid) {
            WallpaperWorldApp(currentUser = user, currentUserId = uid)
        }
    }
}

@Composable
private fun WallpaperWorldApp(
    currentUser: FirebaseUser,
    currentUserId: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY em falta em CreationExtras"
                }
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                MainViewModel(
                    repository = WallpaperRepository(db),
                    currentUserId = currentUserId,
                    firebaseUser = currentUser
                )
            }
        }
    )

    val categoriesState by vm.categoriesState.collectAsStateWithLifecycle()
    val wallpapersState by vm.wallpapersState.collectAsStateWithLifecycle()
    val favoritesState by vm.favoritesState.collectAsStateWithLifecycle()
    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val appConfig by vm.appConfigState.collectAsStateWithLifecycle()
    val downloadEventsState by vm.downloadEventsState.collectAsStateWithLifecycle()
    val searchQuery by vm.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryFilter by vm.selectedCategoryFilter.collectAsStateWithLifecycle()
    val selectedResolutionFilter by vm.selectedResolutionFilter.collectAsStateWithLifecycle()
    val adOpenedSet by vm.adOpenedForWallpaper.collectAsStateWithLifecycle()
    val isDownloading by vm.isDownloading.collectAsStateWithLifecycle()
    val isAdminBusy by vm.isAdminBusy.collectAsStateWithLifecycle()

    LaunchedEffect(vm) {
        vm.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val categories = (categoriesState as? UiState.Success)?.data ?: BundledCatalog.defaultCategories
    val allWallpapers = (wallpapersState as? UiState.Success)?.data ?: emptyList()
    val favoritesList = (favoritesState as? UiState.Success)?.data ?: emptyList()
    val favoriteIds = remember(favoritesList) { favoritesList.map { it.wallpaperId }.toSet() }
    val userProfile = (profileState as? UiState.Success)?.data
    val downloadEvents = (downloadEventsState as? UiState.Success)?.data ?: emptyList()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomNav = currentRoute in TopLevelDestinations.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(ObsidianBlack)) {
        val useRail = maxWidth >= 600.dp && showBottomNav

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = DeepGraphite,
                    contentColor = ElectricCyan,
                    modifier = Modifier.statusBarsPadding()
                ) {
                    TopLevelDestinations.forEach { dest ->
                        val selected = currentRoute == dest.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(dest.route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = ElectricCyan,
                                indicatorColor = NeonPurple.copy(alpha = 0.28f),
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            modifier = Modifier.testTag(dest.testTag)
                        )
                    }
                }
            }

            Scaffold(
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets.navigationBars,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomNav && !useRail) {
                        NavigationBar(
                            containerColor = DeepGraphite,
                            tonalElevation = 8.dp
                        ) {
                            TopLevelDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo("home") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ElectricCyan,
                                        selectedTextColor = Color.White,
                                        indicatorColor = CardGraphite.copy(alpha = 0.95f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                val tabModifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(bottom = if (showBottomNav && !useRail) innerPadding.calculateBottomPadding() else 0.dp)

                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable("home") {
                        HomeScreen(
                            categories = categories,
                            wallpapersState = wallpapersState,
                            favoriteIds = favoriteIds,
                            onSearchClick = {
                                navController.navigate("search") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onCategoryClick = { catId ->
                                navController.navigate("category/$catId")
                            },
                            onSeeAllCategories = {
                                navController.navigate("categories") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onWallpaperClick = { wpId ->
                                navController.navigate("detail/$wpId")
                            },
                            onToggleFavorite = { wp, isFav -> vm.toggleFavorite(wp, isFav) },
                            modifier = tabModifier
                        )
                    }

                    composable("categories") {
                        CategoriesScreen(
                            categories = categories,
                            wallpapers = allWallpapers,
                            onCategoryClick = { catId ->
                                navController.navigate("category/$catId")
                            },
                            modifier = tabModifier
                        )
                    }

                    composable("search") {
                        SearchScreen(
                            query = searchQuery,
                            selectedCategoryId = selectedCategoryFilter,
                            selectedResolution = selectedResolutionFilter,
                            categories = categories,
                            wallpapers = allWallpapers,
                            favoriteIds = favoriteIds,
                            onQueryChange = vm::updateSearchQuery,
                            onCategorySelected = vm::selectCategoryFilter,
                            onResolutionSelected = vm::selectResolutionFilter,
                            onWallpaperClick = { wpId ->
                                navController.navigate("detail/$wpId")
                            },
                            onToggleFavorite = { wp, isFav -> vm.toggleFavorite(wp, isFav) },
                            modifier = tabModifier
                        )
                    }

                    composable("favorites") {
                        FavoritesScreen(
                            favoritesState = favoritesState,
                            allWallpapers = allWallpapers,
                            onWallpaperClick = { wpId ->
                                navController.navigate("detail/$wpId")
                            },
                            onRemoveFavorite = vm::removeFavorite,
                            onExploreClick = {
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                            },
                            modifier = tabModifier
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            displayName = userProfile?.displayName
                                ?: currentUser.displayName
                                ?: currentUser.email?.substringBefore('@')
                                ?: "Utilizador",
                            email = currentUser.email,
                            photoUrl = currentUser.photoUrl?.toString() ?: userProfile?.photoUrl,
                            profile = userProfile,
                            favoritesCount = favoritesList.size,
                            isAdmin = vm.isAdmin,
                            onOpenAdminPanel = { navController.navigate(ROUTE_ADMIN) },
                            onOpenFavorites = {
                                navController.navigate("favorites") {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onSignOut = {
                                signOutUser(
                                    credentialManager = credentialManager,
                                    scope = scope
                                )
                            },
                            modifier = tabModifier
                        )
                    }

                    composable(
                        route = ROUTE_CATEGORY_DETAIL,
                        arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                    ) { entry ->
                        val catId = entry.arguments?.getString("categoryId").orEmpty()
                        val category = categories.firstOrNull { it.id == catId }
                        CategoryDetailScreen(
                            category = category,
                            wallpapers = allWallpapers,
                            favoriteIds = favoriteIds,
                            onBack = { navController.popBackStack() },
                            onWallpaperClick = { wpId -> navController.navigate("detail/$wpId") },
                            onToggleFavorite = { wp, isFav -> vm.toggleFavorite(wp, isFav) },
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .padding(bottom = innerPadding.calculateBottomPadding())
                        )
                    }

                    composable(
                        route = ROUTE_DETAIL,
                        arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType })
                    ) { entry ->
                        val wpId = entry.arguments?.getString("wallpaperId").orEmpty()
                        val wp = allWallpapers.firstOrNull { it.id == wpId }
                            ?: BundledCatalog.defaultWallpapers.firstOrNull { it.id == wpId }
                        WallpaperDetailScreen(
                            wallpaper = wp,
                            allWallpapers = allWallpapers,
                            favoriteIds = favoriteIds,
                            onBack = { navController.popBackStack() },
                            onStartDownloadFlow = { id ->
                                navController.navigate("ad_gate/$id")
                            },
                            onToggleFavorite = { item, isFav -> vm.toggleFavorite(item, isFav) },
                            onWallpaperClick = { id -> navController.navigate("detail/$id") }
                        )
                    }

                    composable(
                        route = ROUTE_AD_GATE,
                        arguments = listOf(navArgument("wallpaperId") { type = NavType.StringType })
                    ) { entry ->
                        val wpId = entry.arguments?.getString("wallpaperId").orEmpty()
                        val wp = allWallpapers.firstOrNull { it.id == wpId }
                            ?: BundledCatalog.defaultWallpapers.firstOrNull { it.id == wpId }
                        AdGateScreen(
                            wallpaper = wp,
                            appConfig = appConfig,
                            hasOpenedAdLink = wpId in adOpenedSet,
                            isDownloading = isDownloading,
                            onMarkAdOpened = vm::markAdLinkOpened,
                            onDownloadOriginal = { item ->
                                vm.downloadWallpaper(context, item) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(ROUTE_ADMIN) {
                        AdminPanelScreen(
                            isAdmin = vm.isAdmin,
                            isBusy = isAdminBusy,
                            wallpapers = allWallpapers,
                            categories = categories,
                            downloadEvents = downloadEvents,
                            appConfig = appConfig,
                            onBack = { navController.popBackStack() },
                            onSaveWallpaper = vm::saveWallpaper,
                            onDeleteWallpaper = vm::deleteWallpaper,
                            onToggleWallpaperActive = vm::toggleWallpaperActive,
                            onToggleWallpaperFeatured = vm::toggleWallpaperFeatured,
                            onSaveCategory = vm::saveCategory,
                            onDeleteCategory = vm::deleteCategory,
                            onSaveAppConfig = vm::saveAppConfig,
                            onSeedCatalog = vm::seedCatalogManually
                        )
                    }
                }
            }
        }
    }
}
