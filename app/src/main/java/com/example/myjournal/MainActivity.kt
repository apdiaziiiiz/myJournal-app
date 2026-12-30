package com.example.myjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.myjournal.domain.model.AppThemeMode
import com.example.myjournal.security.AppLockSessionManager
import com.example.myjournal.ui.components.BottomNavigationBar
import com.example.myjournal.ui.navigation.Screen
import com.example.myjournal.ui.screens.*
import com.example.myjournal.ui.screens.home.HomeScreen
import com.example.myjournal.ui.screens.home.HomeViewModel
import com.example.myjournal.ui.screens.insights.InsightsScreen
import com.example.myjournal.ui.screens.insights.InsightsViewModel
import com.example.myjournal.ui.screens.special.SpecialMemoriesScreen
import com.example.myjournal.ui.screens.special.SpecialMemoriesViewModel
import com.example.myjournal.ui.screens.special.SpecialMemoryEditorScreen
import com.example.myjournal.ui.screens.special.SpecialMemoryEditorViewModel
import com.example.myjournal.ui.screens.special.SpecialMemoryStoryScreen
import com.example.myjournal.ui.screens.special.SpecialMemoryStoryViewModel
import com.example.myjournal.ui.theme.MyJournalTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var appLockSessionManager: AppLockSessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val homeViewModel: HomeViewModel = hiltViewModel()
            val homeUiState by homeViewModel.uiState.collectAsState()
            val profile = homeUiState.userProfile
            val isUnlocked by appLockSessionManager.isUnlocked.collectAsState()

            MyJournalTheme(themeMode = profile.themeMode) {
                when {
                    !profile.isSetupCompleted -> {
                        val setupViewModel: FirstLaunchSetupViewModel = hiltViewModel()
                        FirstLaunchSetupScreen(
                            onCompleteSetup = { username, pin, pinLength, profilePictureUri ->
                                setupViewModel.completeSetup(username, pin, pinLength, profilePictureUri) {
                                    appLockSessionManager.unlock()
                                }
                            }
                        )
                    }
                    profile.isJournalLocked && !isUnlocked -> {
                        PinUnlockScreen(
                            correctPin = profile.pinCode,
                            pinLength = profile.pinLength,
                            onUnlockSuccess = {
                                appLockSessionManager.unlock()
                            }
                        )
                    }
                    else -> {
                        val navController = rememberNavController()
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = navBackStackEntry?.destination?.route

                        val showBottomNav = currentRoute in Screen.bottomNavItems.map { it.route } ||
                            currentRoute == Screen.SpecialMemories.route

                        Scaffold(
                            bottomBar = {
                                if (showBottomNav) {
                                    BottomNavigationBar(
                                        currentRoute = currentRoute,
                                        onItemClick = { screen ->
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        ) { paddingVals ->
                            NavHost(
                                navController = navController,
                                startDestination = Screen.Home.route,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(paddingVals)
                            ) {
                                composable(Screen.Home.route) {
                                    HomeScreen(
                                        uiState = homeUiState,
                                        onNewEntryClick = {
                                            navController.navigate(Screen.Editor.createRoute())
                                        },
                                        onEntryClick = { entryId ->
                                            navController.navigate(Screen.Editor.createRoute(entryId))
                                        },
                                        onDeleteEntry = { entry ->
                                            homeViewModel.deleteEntry(entry)
                                        },
                                        onToggleFavorite = { entry ->
                                            homeViewModel.toggleFavorite(entry)
                                        },
                                        onToggleLock = {
                                            homeViewModel.toggleJournalLock()
                                        },
                                        onArchiveClick = {
                                            navController.navigate(Screen.History.route)
                                        },
                                        onSpecialMemoriesClick = {
                                            navController.navigate(Screen.SpecialMemories.route) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }
                                composable(Screen.Calendar.route) {
                                    val calendarViewModel: com.example.myjournal.ui.screens.calendar.CalendarViewModel = hiltViewModel()
                                    val calendarUiState by calendarViewModel.uiState.collectAsState()

                                    CalendarScreen(
                                        uiState = calendarUiState,
                                        onPrevMonth = { calendarViewModel.prevMonth() },
                                        onNextMonth = { calendarViewModel.nextMonth() },
                                        onDayClick = { day -> calendarViewModel.selectDay(day) },
                                        onEntryClick = { entryId ->
                                            navController.navigate(Screen.Editor.createRoute(entryId))
                                        },
                                        onDeleteEntry = { entry -> calendarViewModel.deleteEntry(entry) },
                                        onToggleFavorite = { entry -> calendarViewModel.toggleFavorite(entry) }
                                    )
                                }
                                composable(Screen.History.route) {
                                    val historyViewModel: com.example.myjournal.ui.screens.history.HistoryViewModel = hiltViewModel()
                                    val historyUiState by historyViewModel.uiState.collectAsState()

                                    HistoryScreen(
                                        uiState = historyUiState,
                                        onSearchChange = { q -> historyViewModel.setSearchQuery(q) },
                                        onSortChange = { s -> historyViewModel.setSortOrder(s) },
                                        onMoodSelect = { m -> historyViewModel.setSelectedMood(m) },
                                        onFavoritesToggle = { historyViewModel.toggleFavoritesOnly() },
                                        onEntryClick = { entryId ->
                                            navController.navigate(Screen.Editor.createRoute(entryId))
                                        },
                                        onDeleteEntry = { entry -> historyViewModel.deleteEntry(entry) },
                                        onToggleFavorite = { entry -> historyViewModel.toggleFavorite(entry) }
                                    )
                                }
                                composable(Screen.Insights.route) {
                                    val viewModel: InsightsViewModel = hiltViewModel()
                                    val uiState by viewModel.uiState.collectAsState()
                                    InsightsScreen(
                                        uiState = uiState,
                                        onPeriodSelected = { period -> viewModel.setPeriod(period) },
                                        onNavigateToEditor = {
                                            navController.navigate(Screen.Editor.createRoute())
                                        },
                                        onPrevMonth = { viewModel.prevMonth() },
                                        onNextMonth = { viewModel.nextMonth() },
                                        onEntryClick = { entryId ->
                                            navController.navigate(Screen.Editor.createRoute(entryId))
                                        }
                                    )
                                }
                                composable(Screen.Settings.route) {
                                    val settingsViewModel: com.example.myjournal.ui.screens.settings.SettingsViewModel = hiltViewModel()
                                    val settingsUiState by settingsViewModel.uiState.collectAsState()

                                    SettingsScreen(
                                        uiState = settingsUiState,
                                        onNavigateToProfile = { navController.navigate(Screen.ProfileSettings.route) },
                                        onNavigateToSecurity = { navController.navigate(Screen.SecuritySettings.route) },
                                        onNavigateToThemes = { navController.navigate(Screen.Themes.route) },
                                        onNavigateToDataManagement = { navController.navigate(Screen.DataManagementSettings.route) },
                                        onNavigateToAbout = { navController.navigate(Screen.AboutSettings.route) }
                                    )
                                }
                                composable(Screen.ProfileSettings.route) {
                                    val settingsViewModel: com.example.myjournal.ui.screens.settings.SettingsViewModel = hiltViewModel()
                                    val settingsUiState by settingsViewModel.uiState.collectAsState()

                                    com.example.myjournal.ui.screens.settings.ProfileSettingsScreen(
                                        userProfile = settingsUiState.userProfile,
                                        onUpdateUsername = { name -> settingsViewModel.updateUsername(name) },
                                        onUpdateProfilePicture = { uri -> settingsViewModel.updateProfilePicture(uri) },
                                        onDeleteAllData = { settingsViewModel.deleteAllData() },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable(Screen.SecuritySettings.route) {
                                    val settingsViewModel: com.example.myjournal.ui.screens.settings.SettingsViewModel = hiltViewModel()
                                    val settingsUiState by settingsViewModel.uiState.collectAsState()

                                    com.example.myjournal.ui.screens.settings.SecuritySettingsScreen(
                                        userProfile = settingsUiState.userProfile,
                                        onToggleLock = { locked -> settingsViewModel.setJournalLocked(locked) },
                                        onToggleBiometric = { enabled -> settingsViewModel.setBiometric(enabled) },
                                        onSelectLockBehavior = { behavior -> settingsViewModel.setLockBehavior(behavior) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable(Screen.DataManagementSettings.route) {
                                    val settingsViewModel: com.example.myjournal.ui.screens.settings.SettingsViewModel = hiltViewModel()

                                    com.example.myjournal.ui.screens.settings.DataManagementSettingsScreen(
                                        onExportJsonToUri = { uri, cb -> settingsViewModel.exportJsonBackup(uri, cb) },
                                        onExportTextToUri = { uri, cb -> settingsViewModel.exportTextBackup(uri, cb) },
                                        onImportJsonFromUri = { uri, cb -> settingsViewModel.importJsonBackup(uri, cb) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable(Screen.AboutSettings.route) {
                                    val settingsViewModel: com.example.myjournal.ui.screens.settings.SettingsViewModel = hiltViewModel()
                                    val settingsUiState by settingsViewModel.uiState.collectAsState()

                                    com.example.myjournal.ui.screens.settings.AboutSettingsScreen(
                                        appVersion = settingsUiState.appVersion,
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable(Screen.Themes.route) {
                                    val settingsViewModel: com.example.myjournal.ui.screens.settings.SettingsViewModel = hiltViewModel()
                                    val settingsUiState by settingsViewModel.uiState.collectAsState()

                                    ThemesScreen(
                                        currentTheme = settingsUiState.userProfile.themeMode,
                                        onThemeSelected = { mode -> settingsViewModel.setThemeMode(mode) },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                                composable(Screen.Editor.route) { backStackEntry ->
                                    val entryId = backStackEntry.arguments?.getString("entryId")?.toLongOrNull() ?: -1L
                                    val editorViewModel: JournalEditorViewModel = hiltViewModel()

                                    LaunchedEffect(entryId) {
                                        editorViewModel.loadEntry(entryId)
                                    }

                                    val currentEntry by editorViewModel.currentEntry.collectAsState()

                                    JournalEditorScreen(
                                        entry = currentEntry,
                                        onSave = { title, content, mood, isFavorite, mediaAttachments ->
                                            editorViewModel.saveEntry(title, content, mood, isFavorite, mediaAttachments) {
                                                navController.popBackStack()
                                            }
                                        },
                                        onBack = { navController.popBackStack() },
                                        onToggleFavoriteDirect = { fav ->
                                            editorViewModel.toggleFavorite(fav)
                                        },
                                        onUpdateContentDirect = { encoded ->
                                            editorViewModel.updateContentDirect(encoded)
                                        }
                                    )
                                }
                                composable(Screen.SpecialMemories.route) {
                                    val specialViewModel: SpecialMemoriesViewModel = hiltViewModel()
                                    val specialUiState by specialViewModel.uiState.collectAsState()

                                    SpecialMemoriesScreen(
                                        uiState = specialUiState,
                                        onBackToDaily = {
                                            navController.navigate(Screen.Home.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        onCreateStory = {
                                            navController.navigate(Screen.SpecialMemoryEditor.createRoute())
                                        },
                                        onOpenStory = { memoryId ->
                                            navController.navigate(Screen.SpecialMemoryStory.createRoute(memoryId))
                                        },
                                        onToggleFavorite = { memory ->
                                            specialViewModel.toggleFavorite(memory)
                                        },
                                        onSearchChange = { query ->
                                            specialViewModel.setSearchQuery(query)
                                        },
                                        onSelectCategory = { category ->
                                            specialViewModel.selectCategory(category)
                                        },
                                        onToggleFavoritesOnly = {
                                            specialViewModel.toggleFavoritesOnly()
                                        },
                                        onSortChange = { sort ->
                                            specialViewModel.setSortOrder(sort)
                                        },
                                        onAddCustomCategory = { name ->
                                            specialViewModel.addCustomCategory(name)
                                        }
                                    )
                                }
                                composable(Screen.SpecialMemoryStory.route) { backStackEntry ->
                                    val memoryId = backStackEntry.arguments?.getString("memoryId")?.toLongOrNull() ?: -1L
                                    val storyViewModel: SpecialMemoryStoryViewModel = hiltViewModel()

                                    LaunchedEffect(memoryId) {
                                        storyViewModel.loadMemory(memoryId)
                                    }

                                    val memory by storyViewModel.memory.collectAsState()
                                    val isLoading by storyViewModel.isLoading.collectAsState()

                                    SpecialMemoryStoryScreen(
                                        memory = memory,
                                        isLoading = isLoading,
                                        onBack = { navController.popBackStack() },
                                        onEdit = { id ->
                                            navController.navigate(Screen.SpecialMemoryEditor.createRoute(id))
                                        },
                                        onToggleFavorite = { storyViewModel.toggleFavorite() },
                                        onUpdateContentDirect = { encoded ->
                                            storyViewModel.updateContentDirect(encoded)
                                        },
                                        onDeleteConfirm = {
                                            storyViewModel.deleteMemory {
                                                navController.popBackStack()
                                            }
                                        }
                                    )
                                }
                                composable(Screen.SpecialMemoryEditor.route) { backStackEntry ->
                                    val memoryId = backStackEntry.arguments?.getString("memoryId")?.toLongOrNull() ?: -1L
                                    val editorViewModel: SpecialMemoryEditorViewModel = hiltViewModel()

                                    LaunchedEffect(memoryId) {
                                        editorViewModel.loadMemory(memoryId)
                                    }

                                    val currentMemory by editorViewModel.currentMemory.collectAsState()
                                    val categories by editorViewModel.categories.collectAsState()

                                    SpecialMemoryEditorScreen(
                                        memory = currentMemory,
                                        categories = categories,
                                        onAddCustomCategory = { name ->
                                            editorViewModel.addCustomCategory(name)
                                        },
                                        onSave = { title, content, coverUri, category, isFav, dateMode, startDate, endDate, media ->
                                            editorViewModel.saveMemory(
                                                title = title,
                                                content = content,
                                                coverImageUri = coverUri,
                                                category = category,
                                                isFavorite = isFav,
                                                dateMode = dateMode,
                                                startDateText = startDate,
                                                endDateText = endDate,
                                                mediaAttachments = media
                                            ) {
                                                navController.popBackStack()
                                            }
                                        },
                                        onBack = { navController.popBackStack() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing && !isChangingConfigurations) {
            appLockSessionManager.onAppExplicitlyClosed()
        }
    }
}
