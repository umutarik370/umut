package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AppThemeMode
import com.example.model.MemoryPhoto
import com.example.ui.components.CelebrationDialog
import com.example.ui.screens.AddOrEditMemoryDialog
import com.example.ui.screens.AlbumScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LevelsScreen
import com.example.ui.screens.MemoryViewerDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.BizimHikayeTheme
import com.example.ui.theme.HeartCrimson

enum class AppRoute(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    HOME(R.string.nav_home, Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "nav_home"),
    LEVELS(R.string.nav_levels, Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_levels"),
    ALBUM(R.string.nav_album, Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary, "nav_album"),
}

@Composable
fun BizimHikayeApp(
    viewModel: BizimHikayeViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val celebrationLevel by viewModel.celebrationLevel.collectAsStateWithLifecycle()

    val isDark = when (uiState.settings.themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    var currentRoute by remember { mutableStateOf(AppRoute.HOME) }
    var showSettings by remember { mutableStateOf(false) }

    // Memory dialog & Photo Picker state
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingLevelId by remember { mutableStateOf<String?>(null) }
    var viewingMemory by remember { mutableStateOf<MemoryPhoto?>(null) }
    var editingMemory by remember { mutableStateOf<MemoryPhoto?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Keep viewingMemory in sync when favorite/edit changes
    LaunchedEffect(uiState.memories) {
        val current = viewingMemory
        if (current != null) {
            val updated = uiState.memories.firstOrNull { it.id == current.id }
            viewingMemory = updated
        }
    }

    // Zero-permission Android Photo Picker for memories
    val memoryPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pendingPhotoUri = uri
        }
    }

    // Zero-permission Android Photo Picker for hero cover photo
    val coverPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.updateCoverPhoto(uri)
        }
    }

    fun launchMemoryPicker(levelId: String? = null) {
        pendingLevelId = levelId
        memoryPhotoPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    BizimHikayeTheme(darkTheme = isDark) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp && !showSettings

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useNavRail && !showSettings) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp,
                        ) {
                            AppRoute.entries.forEach { route ->
                                val selected = currentRoute == route
                                val readyCount = if (route == AppRoute.LEVELS) {
                                    uiState.readyToClaimLevels.size
                                } else {
                                    0
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentRoute = route },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (readyCount > 0) {
                                                    Badge(containerColor = HeartCrimson) {
                                                        Text(readyCount.toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                                                contentDescription = stringResource(route.labelRes),
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(route.labelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    ),
                                    modifier = Modifier.testTag(route.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(top = innerPadding.calculateTopPadding()),
                        ) {
                            AppRoute.entries.forEach { route ->
                                val selected = currentRoute == route
                                val readyCount = if (route == AppRoute.LEVELS) {
                                    uiState.readyToClaimLevels.size
                                } else {
                                    0
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentRoute = route },
                                    icon = {
                                        BadgedBox(
                                            badge = {
                                                if (readyCount > 0) {
                                                    Badge(containerColor = HeartCrimson) {
                                                        Text(readyCount.toString())
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) route.selectedIcon else route.unselectedIcon,
                                                contentDescription = stringResource(route.labelRes),
                                            )
                                        }
                                    },
                                    label = { Text(stringResource(route.labelRes)) },
                                    modifier = Modifier.testTag(route.testTag),
                                )
                            }
                        }
                    }

                    val screenPadding = if (useNavRail) {
                        PaddingValues(
                            top = innerPadding.calculateTopPadding(),
                            bottom = innerPadding.calculateBottomPadding(),
                        )
                    } else {
                        innerPadding
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        if (showSettings) {
                            SettingsScreen(
                                uiState = uiState,
                                onBack = { showSettings = false },
                                onSaveProfile = { p1, p2, motto, startEpoch ->
                                    viewModel.saveProfile(p1, p2, motto, startEpoch)
                                    showSettings = false
                                },
                                onPickCoverPhoto = {
                                    coverPhotoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onResetCoverPhoto = { viewModel.updateCoverPhoto(null) },
                                onSelectThemeMode = { viewModel.updateThemeMode(it) },
                                contentPadding = screenPadding,
                            )
                        } else {
                            when (currentRoute) {
                                AppRoute.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onOpenSettings = { showSettings = true },
                                    onOpenLevels = { currentRoute = AppRoute.LEVELS },
                                    onOpenAlbum = { currentRoute = AppRoute.ALBUM },
                                    onClaimLevel = { viewModel.claimLevel(it) },
                                    onAddPhoto = { launchMemoryPicker(uiState.currentLevel?.level?.id) },
                                    onSelectMemory = { viewingMemory = it },
                                    onToggleFavorite = { viewModel.toggleMemoryFavorite(it) },
                                    contentPadding = screenPadding,
                                )
                                AppRoute.LEVELS -> LevelsScreen(
                                    uiState = uiState,
                                    onClaimLevel = { viewModel.claimLevel(it) },
                                    onSaveLevelNote = { id, note -> viewModel.updateLevelCustomNote(id, note) },
                                    onAddCustomLevel = { t, d, s, l, icon ->
                                        viewModel.addCustomLevel(t, d, s, l, icon)
                                    },
                                    onDeleteCustomLevel = { viewModel.deleteCustomLevel(it) },
                                    onAddPhotoForLevel = { levelId -> launchMemoryPicker(levelId) },
                                    onSelectMemory = { viewingMemory = it },
                                    contentPadding = screenPadding,
                                )
                                AppRoute.ALBUM -> AlbumScreen(
                                    uiState = uiState,
                                    onAddPhoto = { launchMemoryPicker(null) },
                                    onSelectMemory = { viewingMemory = it },
                                    onToggleFavorite = { viewModel.toggleMemoryFavorite(it) },
                                    contentPadding = screenPadding,
                                )
                            }
                        }
                    }
                }
            }

            // Celebration overlay when a level is unlocked & claimed!
            val celebrating = celebrationLevel
            if (celebrating != null) {
                CelebrationDialog(
                    levelUi = celebrating,
                    onAddPhotoClick = {
                        viewModel.dismissCelebration()
                        launchMemoryPicker(celebrating.level.id)
                    },
                    onDismiss = { viewModel.dismissCelebration() },
                )
            }

            // Add new picked memory dialog
            val picked = pendingPhotoUri
            if (picked != null) {
                AddOrEditMemoryDialog(
                    photoUri = picked,
                    existingMemory = null,
                    levels = uiState.levels,
                    initialLevelId = pendingLevelId,
                    onDismiss = {
                        pendingPhotoUri = null
                        pendingLevelId = null
                    },
                    onSave = { caption, location, dateMillis, levelId, isFavorite ->
                        viewModel.addMemory(
                            photoUri = picked,
                            caption = caption,
                            location = location,
                            dateEpochMillis = dateMillis,
                            levelId = levelId,
                            isFavorite = isFavorite,
                        )
                        pendingPhotoUri = null
                        pendingLevelId = null
                    },
                )
            }

            // Edit existing memory dialog
            val editing = editingMemory
            if (editing != null) {
                AddOrEditMemoryDialog(
                    photoUri = null,
                    existingMemory = editing,
                    levels = uiState.levels,
                    initialLevelId = editing.levelId,
                    onDismiss = { editingMemory = null },
                    onSave = { caption, location, dateMillis, levelId, isFavorite ->
                        viewModel.updateMemory(
                            id = editing.id,
                            caption = caption,
                            location = location,
                            levelId = levelId,
                            dateEpochMillis = dateMillis,
                            isFavorite = isFavorite,
                        )
                        editingMemory = null
                    },
                )
            }

            // Full-screen memory viewer
            val viewing = viewingMemory
            if (viewing != null && editingMemory == null) {
                val lvlLabel = viewing.levelId?.let { id ->
                    uiState.levels.firstOrNull { it.level.id == id }?.let {
                        "Seviye ${it.level.levelNumber} · ${it.level.title}"
                    }
                }
                MemoryViewerDialog(
                    memory = viewing,
                    levelLabel = lvlLabel,
                    onDismiss = { viewingMemory = null },
                    onToggleFavorite = { viewModel.toggleMemoryFavorite(viewing) },
                    onEdit = { editingMemory = viewing },
                    onDelete = {
                        viewModel.deleteMemory(viewing.id)
                        viewingMemory = null
                    },
                )
            }
        }
    }
}
