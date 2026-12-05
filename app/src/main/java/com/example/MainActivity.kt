package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.data.local.PreferencesStore
import com.example.data.local.SeedDataLoader
import com.example.data.remote.FirebaseHubRepository
import com.example.ui.navigation.AppRoute
import com.example.ui.screens.AppUpdateModalDialog
import com.example.ui.screens.AcademicHubScreen
import com.example.ui.screens.BoardScreen
import com.example.ui.screens.BusScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CoverMakerScreen
import com.example.ui.screens.DnaCardScreen
import com.example.ui.screens.FundsScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.GenesisAppScaffold
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TeachersScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.GenesisTheme
import com.example.util.AppUpdateChecker
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val widthSizeClass = calculateWindowSizeClass(this).widthSizeClass
            val context = LocalContext.current
            val prefsStore = remember(context) { PreferencesStore(context) }
            val prefs by prefsStore.prefsFlow.collectAsStateWithLifecycle(
                initialValue = com.example.data.local.LocalPrefsSnapshot()
            )
            val currentUser by remember { Firebase.auth.authStateFlow() }
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            GenesisTheme(darkTheme = prefs.isDark) {
                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = { })
                } else {
                    key(user.uid) {
                        AuthenticatedAppRoot(
                            userId = user.uid,
                            userEmail = user.email.orEmpty(),
                            userDisplayName = user.displayName.orEmpty(),
                            userPhotoUrl = user.photoUrl?.toString().orEmpty(),
                            widthSizeClass = widthSizeClass,
                            prefsStore = prefsStore
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedAppRoot(
    userId: String,
    userEmail: String,
    userDisplayName: String,
    userPhotoUrl: String,
    widthSizeClass: androidx.compose.material3.windowsizeclass.WindowWidthSizeClass,
    prefsStore: PreferencesStore
) {
    val context = LocalContext.current
    val seedData = remember(context) { SeedDataLoader.load(context) }
    val repository = remember(context) { FirebaseHubRepository(context.applicationContext) }
    val installedVersion = remember(context) { AppUpdateChecker.getInstalledVersion(context.applicationContext) }

    val viewModel: MainViewModel = viewModel(
        key = userId,
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MainViewModel(
                    currentUserId = userId,
                    userEmail = userEmail,
                    userDisplayName = userDisplayName,
                    userPhotoUrl = userPhotoUrl,
                    installedVersionCode = installedVersion.versionCode,
                    installedVersionName = installedVersion.versionName,
                    seedData = seedData,
                    prefsStore = prefsStore,
                    repository = repository
                ) as T
            }
        }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRouteName = backStackEntry?.destination?.route.orEmpty()

    val navigateTo: (AppRoute) -> Unit = { route ->
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    GenesisAppScaffold(
        uiState = uiState,
        currentRouteName = currentRouteName,
        widthSizeClass = widthSizeClass,
        onNavigate = navigateTo,
        onToggleTheme = viewModel::toggleTheme,
        onSetLang = viewModel::setLanguage,
        onMarkAllNoticesRead = viewModel::markAllNoticesRead,
        onClearSyncToast = viewModel::clearSyncToast
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Home,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable<AppRoute.Home> {
                HomeScreen(
                    uiState = uiState,
                    onNavigate = navigateTo,
                    onOpenUpdateDialog = viewModel::openUpdateDialogAgain
                )
            }
            composable<AppRoute.Schedule> {
                ScheduleScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.Bus> {
                BusScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.Academic> { entry ->
                val args = entry.toRoute<AppRoute.Academic>()
                AcademicHubScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    initialTabKey = args.initialTab,
                    onNavigate = navigateTo
                )
            }
            composable<AppRoute.Board> {
                BoardScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.Library> {
                LibraryScreen(uiState = uiState)
            }
            composable<AppRoute.CoverMaker> {
                CoverMakerScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.DnaCard> {
                DnaCardScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.Funds> {
                FundsScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.Teachers> {
                TeachersScreen(uiState = uiState)
            }
            composable<AppRoute.Community> {
                CommunityScreen(uiState = uiState, viewModel = viewModel)
            }
            composable<AppRoute.Gallery> {
                GalleryScreen(uiState = uiState)
            }
            composable<AppRoute.Profile> {
                ProfileScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onNavigate = navigateTo
                )
            }
            composable<AppRoute.Settings> {
                SettingsScreen(
                    uiState = uiState,
                    viewModel = viewModel,
                    onOpenProfile = { navigateTo(AppRoute.Profile) }
                )
            }
        }
    }

    if (uiState.appUpdate.updateAvailable && !uiState.appUpdate.dialogDismissed) {
        AppUpdateModalDialog(
            uiState = uiState,
            onDismiss = viewModel::dismissUpdateDialog
        )
    }
}
