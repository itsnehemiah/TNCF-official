package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ActiveDevFlags
import com.example.data.LocalDevFlags
import com.example.data.StartupIntroStyle
import com.example.data.ThemeMode
import com.example.data.resolveActiveCustomModEffect
import com.example.firebase.SharedPhotosRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.refreshAppCheckDebugToken
import com.example.notifications.TncfNotificationHelper
import com.example.ui.ItsAiViewModel
import com.example.ui.SharedPhotosViewModel
import com.example.ui.TncfUiState
import com.example.ui.TncfViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.example.ui.components.AndroidSetupScreen
import com.example.ui.components.LoadingScreen
import com.example.ui.components.ParentalGateHost
import com.example.ui.components.SkyAtmosphereBackground
import com.example.ui.components.StartupVideoSplashScreen
import com.example.ui.components.WebsiteShutdownNoticeDialog
import com.example.ui.components.VideoPlayerSheet
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.BibleChallengeScreen
import com.example.ui.screens.BibleQuestionsScreen
import com.example.ui.screens.BibleScreen
import com.example.ui.screens.DevotionalScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ItsAiScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.PhotosScreen
import com.example.ui.screens.PrayerTimerScreen
import com.example.ui.screens.PrayerVideosScreen
import com.example.ui.screens.PrayerWallScreen
import com.example.ui.screens.ReadingPlanScreen
import com.example.ui.screens.SermonNotesScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.ThemeStudioScreen
import com.example.ui.screens.WebsiteScreen
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.TncfTheme

private object TncfRoutes {
    const val MAIN_MENU = "main_menu"
    const val HOME = "home"
    const val EVENTS = "events"
    const val BIBLE = "bible"
    const val CHALLENGE = "challenge"
    const val QUESTIONS = "questions"
    const val DEVOTIONAL = "devotional"
    const val PLANS = "plans"
    const val PRAYER = "prayer"
    const val NOTES = "notes"
    const val TIMER = "timer"
    const val SONGS = "songs"
    const val VIDEOS = "videos"
    const val PHOTOS = "photos?photoId={photoId}"
    const val PHOTOS_BASE = "photos"
    const val WEBSITE = "website"
    const val ABOUT = "about"
    const val ITS_AI = "its_ai"
    const val THEMES = "themes"

    fun photosRoute(photoId: String? = null): String {
        return if (photoId.isNullOrBlank()) PHOTOS_BASE else "$PHOTOS_BASE?photoId=$photoId"
    }
}

private val developerOnlyBarRoutes = setOf(
    TncfRoutes.DEVOTIONAL,
    TncfRoutes.PLANS,
    TncfRoutes.PRAYER,
    TncfRoutes.NOTES,
    TncfRoutes.TIMER,
    TncfRoutes.EVENTS
)

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val phoneDestinations = listOf(
    NavDestinationItem(
        route = TncfRoutes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_home"
    ),
    NavDestinationItem(
        route = TncfRoutes.BIBLE,
        labelRes = R.string.nav_bible,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_bible"
    ),
    NavDestinationItem(
        route = TncfRoutes.CHALLENGE,
        labelRes = R.string.nav_challenge,
        selectedIcon = Icons.Filled.EmojiEvents,
        unselectedIcon = Icons.Outlined.EmojiEvents,
        testTag = "nav_challenge"
    ),
    NavDestinationItem(
        route = TncfRoutes.QUESTIONS,
        labelRes = R.string.nav_questions,
        selectedIcon = Icons.Filled.Quiz,
        unselectedIcon = Icons.Outlined.Quiz,
        testTag = "nav_questions"
    ),
    NavDestinationItem(
        route = TncfRoutes.DEVOTIONAL,
        labelRes = R.string.nav_devotional,
        selectedIcon = Icons.Filled.AutoStories,
        unselectedIcon = Icons.Outlined.AutoStories,
        testTag = "nav_devotional"
    ),
    NavDestinationItem(
        route = TncfRoutes.PLANS,
        labelRes = R.string.nav_plans,
        selectedIcon = Icons.Filled.Checklist,
        unselectedIcon = Icons.Outlined.Checklist,
        testTag = "nav_plans"
    ),
    NavDestinationItem(
        route = TncfRoutes.SONGS,
        labelRes = R.string.nav_songs,
        selectedIcon = Icons.Filled.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic,
        testTag = "nav_songs"
    ),
    NavDestinationItem(
        route = TncfRoutes.PRAYER,
        labelRes = R.string.nav_prayer,
        selectedIcon = Icons.Filled.VolunteerActivism,
        unselectedIcon = Icons.Outlined.VolunteerActivism,
        testTag = "nav_prayer"
    ),
    NavDestinationItem(
        route = TncfRoutes.NOTES,
        labelRes = R.string.nav_notes,
        selectedIcon = Icons.Filled.EditNote,
        unselectedIcon = Icons.Outlined.EditNote,
        testTag = "nav_notes"
    ),
    NavDestinationItem(
        route = TncfRoutes.TIMER,
        labelRes = R.string.nav_timer,
        selectedIcon = Icons.Filled.Timer,
        unselectedIcon = Icons.Outlined.Timer,
        testTag = "nav_timer"
    ),
    NavDestinationItem(
        route = TncfRoutes.EVENTS,
        labelRes = R.string.nav_events,
        selectedIcon = Icons.Filled.CalendarMonth,
        unselectedIcon = Icons.Outlined.CalendarMonth,
        testTag = "nav_events"
    ),
    NavDestinationItem(
        route = TncfRoutes.VIDEOS,
        labelRes = R.string.nav_videos,
        selectedIcon = Icons.Filled.OndemandVideo,
        unselectedIcon = Icons.Outlined.OndemandVideo,
        testTag = "nav_videos"
    ),
    NavDestinationItem(
        route = TncfRoutes.PHOTOS_BASE,
        labelRes = R.string.nav_photos,
        selectedIcon = Icons.Filled.PhotoLibrary,
        unselectedIcon = Icons.Outlined.PhotoLibrary,
        testTag = "nav_photos"
    ),
    NavDestinationItem(
        route = TncfRoutes.ITS_AI,
        labelRes = R.string.nav_its_ai,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_its_ai"
    ),
    NavDestinationItem(
        route = TncfRoutes.ABOUT,
        labelRes = R.string.nav_about,
        selectedIcon = Icons.Filled.Info,
        unselectedIcon = Icons.Outlined.Info,
        testTag = "nav_about"
    ),
    NavDestinationItem(
        route = TncfRoutes.THEMES,
        labelRes = R.string.nav_themes,
        selectedIcon = Icons.Filled.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_themes"
    )
)

private val tabletDestinations = phoneDestinations + listOf(
    NavDestinationItem(
        route = TncfRoutes.WEBSITE,
        labelRes = R.string.nav_website,
        selectedIcon = Icons.Filled.Language,
        unselectedIcon = Icons.Outlined.Language,
        testTag = "nav_website"
    )
)

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        refreshAppCheckDebugToken(this, intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // App Check MUST run before setContent, ViewModels, or any Firebase call
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: TncfViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = when (uiState.preferences.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            SideEffect {
                val barStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
            }

            val activeDevFlags = remember(uiState.preferences.devFeatureFlags) {
                ActiveDevFlags(uiState.preferences.devFeatureFlags)
            }

            val themeConfig = uiState.preferences.themeConfig
            val customModEffect = remember(uiState.preferences.devCustomMods) {
                resolveActiveCustomModEffect(uiState.preferences.devCustomMods)
            }
            val effectiveDreamsUi = remember(
                uiState.preferences.developerOptionsEnabled,
                uiState.preferences.dreamsUiConfig
            ) {
                if (uiState.preferences.developerOptionsEnabled) {
                    uiState.preferences.dreamsUiConfig
                } else {
                    com.example.data.DreamsUiConfig()
                }
            }
            CompositionLocalProvider(LocalDevFlags provides activeDevFlags) {
                TncfTheme(
                    darkTheme = useDarkTheme,
                    largeReadingText = uiState.preferences.largeReadingText || activeDevFlags.isOn("a11y_extra_large_text"),
                    customPalette = if (uiState.preferences.themesEnabled) {
                        uiState.preferences.customThemePalette
                    } else {
                        null
                    },
                    themeConfig = themeConfig,
                    modLoaderProfile = uiState.preferences.devModLoader,
                    customModEffect = customModEffect,
                    dreamsUiConfig = effectiveDreamsUi
                ) {
                    ParentalGateHost {
                        Box(modifier = Modifier.fillMaxSize()) {
                            SkyAtmosphereBackground(
                                isDark = useDarkTheme,
                                skyPreset = themeConfig.skyPreset,
                                motionEnabled = themeConfig.motionEnabled,
                                ambientGlowIntensity = themeConfig.ambientGlowIntensity,
                                amoledTrueBlack = themeConfig.amoledTrueBlack,
                                modifier = Modifier.fillMaxSize()
                            )
                            TncfAppShell(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                            if (effectiveDreamsUi.enabled &&
                                effectiveDreamsUi.showHudPill &&
                                !uiState.isLoadingSplash &&
                                !uiState.needsUsernameSetup
                            ) {
                                com.example.ui.components.DreamsUiHudOverlay(
                                    config = effectiveDreamsUi,
                                    fallbackPlayerName = uiState.preferences.username,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TncfAppShell(
    uiState: TncfUiState,
    viewModel: TncfViewModel
) {
    val shellStage = when {
        uiState.isLoadingSplash -> 0
        uiState.needsUsernameSetup -> 1
        else -> 2
    }

    AnimatedContent(
        targetState = shellStage,
        transitionSpec = {
            fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(320))
        },
        label = "splash_to_main"
    ) { stage ->
        when (stage) {
            0 -> {
                val activeId = if (uiState.preferences.devShowStartupIdOnSplash) uiState.activeStartupId else null
                val playSound = uiState.preferences.devStartupSoundEnabled
                if (uiState.activeSplashStyle == StartupIntroStyle.CUSTOM_VIDEO) {
                    StartupVideoSplashScreen(
                        onFinished = viewModel::dismissSplashEarly,
                        startupId = activeId,
                        playIntroSound = playSound
                    )
                } else {
                    LoadingScreen(
                        progress = uiState.splashProgress,
                        onContinueClick = viewModel::dismissSplashEarly,
                        startupId = activeId,
                        playIntroSound = playSound
                    )
                }
            }
            1 -> AndroidSetupScreen(
                preferences = uiState.preferences,
                onThemeModeChange = viewModel::setThemeMode,
                onLargeReadingTextChange = viewModel::setLargeReadingText,
                onSongScriptModeChange = viewModel::setSongScriptMode,
                onPicturesBibleEnabledChange = viewModel::setPicturesBibleEnabled,
                onPhotoStorageModeChange = viewModel::setPhotoStorageMode,
                onFinishSetup = viewModel::completeAndroidSetup,
                onSkipSetup = viewModel::skipStartupUsername
            )
            else -> TncfMainNavigation(
                uiState = uiState,
                viewModel = viewModel
            )
        }
    }

    val activeVideo = uiState.activePlayerVideo
    if (activeVideo != null) {
        VideoPlayerSheet(
            video = activeVideo,
            onDismiss = viewModel::closeVideoPlayer
        )
    }

    if (!uiState.isLoadingSplash && !uiState.needsUsernameSetup && uiState.showWebsiteShutdownNotice) {
        WebsiteShutdownNoticeDialog(
            onDismiss = viewModel::dismissWebsiteShutdownNotice
        )
    }
}

@Composable
private fun TncfMainNavigation(
    uiState: TncfUiState,
    viewModel: TncfViewModel
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val itsAiViewModel: ItsAiViewModel = viewModel()
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            TncfNotificationHelper.showNoticeNotification(context)
            TncfNotificationHelper.scheduleCottageMeetingReminders(context)
            Toast.makeText(
                context,
                "Notification sent & reminders scheduled for ${com.example.data.TncfContent.featuredNotice.dateLabel}",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            Toast.makeText(
                context,
                "Enable notifications in Android Settings to receive church alerts",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        TncfNotificationHelper.createNotificationChannel(context)
        if (TncfNotificationHelper.hasNotificationPermission(context)) {
            TncfNotificationHelper.notifyFeaturedNoticeOnStartupIfNeeded(context)
        } else if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !TncfNotificationHelper.hasPromptedPermission(context)
        ) {
            TncfNotificationHelper.markPromptedPermission(context)
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun triggerNoticeNotification() {
        if (TncfNotificationHelper.hasNotificationPermission(context)) {
            TncfNotificationHelper.showNoticeNotification(context)
            TncfNotificationHelper.scheduleCottageMeetingReminders(context)
            Toast.makeText(
                context,
                "${com.example.data.TncfContent.featuredNotice.title} notice & reminders active",
                Toast.LENGTH_SHORT
            ).show()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun navigateToTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val visiblePhoneDestinations = remember(
        uiState.preferences.itsAiEnabled,
        uiState.preferences.themesEnabled,
        uiState.preferences.developerOptionsEnabled
    ) {
        phoneDestinations.filter { destination ->
            when {
                destination.route == TncfRoutes.ITS_AI -> uiState.preferences.itsAiEnabled
                destination.route == TncfRoutes.THEMES -> uiState.preferences.themesEnabled
                destination.route in developerOnlyBarRoutes -> uiState.preferences.developerOptionsEnabled
                else -> true
            }
        }
    }
    val visibleTabletDestinations = remember(
        uiState.preferences.itsAiEnabled,
        uiState.preferences.themesEnabled,
        uiState.preferences.developerOptionsEnabled
    ) {
        tabletDestinations.filter { destination ->
            when {
                destination.route == TncfRoutes.ITS_AI -> uiState.preferences.itsAiEnabled
                destination.route == TncfRoutes.THEMES -> uiState.preferences.themesEnabled
                destination.route in developerOnlyBarRoutes -> uiState.preferences.developerOptionsEnabled
                else -> true
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        val isDarkMode = when (uiState.preferences.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
        Scaffold(
            contentWindowInsets = ScaffoldDefaults.contentWindowInsets,
            containerColor = Color.Transparent,
            bottomBar = {
                if (!useNavigationRail) {
                    val navAlpha = (uiState.preferences.themeConfig.effectiveSurfaceAlpha(isDarkMode) + 0.04f).coerceAtMost(1f)
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = navAlpha),
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                            val scrollNeeded = visiblePhoneDestinations.size > 6
                            val barRowModifier = if (scrollNeeded) {
                                Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            }
                            Row(
                                modifier = barRowModifier,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                visiblePhoneDestinations.forEach { destination ->
                                    val selected = currentDestination?.hierarchy?.any {
                                        val r = it.route ?: ""
                                        r == destination.route || (destination.route == TncfRoutes.PHOTOS_BASE && r.startsWith(TncfRoutes.PHOTOS_BASE))
                                    } == true
                                    val label = stringResource(destination.labelRes)
                                    val contentColor = if (selected) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                    val itemModifier = (if (scrollNeeded) {
                                        Modifier.widthIn(min = 64.dp)
                                    } else {
                                        Modifier.weight(1f)
                                    })
                                        .height(64.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { navigateToTopLevel(destination.route) }
                                        .padding(horizontal = 2.dp)
                                        .testTag(destination.testTag)
                                    val devFlags = LocalDevFlags.current
                                    val hideNavLabels = devFlags.isOn("nav_hide_labels")
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                        modifier = itemModifier
                                    ) {
                                        Surface(
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.secondaryContainer
                                            } else {
                                                Color.Transparent
                                            },
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier
                                                .width(if (scrollNeeded) 52.dp else 48.dp)
                                                .height(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                                    contentDescription = label,
                                                    tint = contentColor,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        if (!hideNavLabels) {
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    val railAlpha = (uiState.preferences.themeConfig.effectiveSurfaceAlpha(isDarkMode) + 0.02f).coerceAtMost(1f)
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = railAlpha),
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_official_tncf_logo),
                                    contentDescription = "TNCF Logo",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "TNCF",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = PlayfairDisplayFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        visibleTabletDestinations.forEach { destination ->
                            val selected = currentDestination?.hierarchy?.any {
                                val r = it.route ?: ""
                                r == destination.route || (destination.route == TncfRoutes.PHOTOS_BASE && r.startsWith(TncfRoutes.PHOTOS_BASE))
                            } == true
                            val label = stringResource(destination.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(destination.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(destination.testTag)
                            )
                        }
                    }

                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                fun returnToMainMenu() {
                    navController.navigate(TncfRoutes.MAIN_MENU) {
                        popUpTo(TncfRoutes.MAIN_MENU) { inclusive = false }
                        launchSingleTop = true
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = TncfRoutes.MAIN_MENU,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(TncfRoutes.MAIN_MENU) {
                        MainMenuScreen(
                            username = uiState.preferences.username,
                            totalSongs = uiState.songsState.totalCount,
                            onOpenEvents = { navController.navigate(TncfRoutes.EVENTS) },
                            onOpenSermons = { navigateToTopLevel(TncfRoutes.VIDEOS) },
                            onOpenHome = { navigateToTopLevel(TncfRoutes.HOME) },
                            onOpenBible = { navigateToTopLevel(TncfRoutes.BIBLE) },
                            onOpenChallenge = { navigateToTopLevel(TncfRoutes.CHALLENGE) },
                            onOpenSongs = { navigateToTopLevel(TncfRoutes.SONGS) },
                            onOpenPhotos = { navigateToTopLevel(TncfRoutes.PHOTOS_BASE) },
                            onOpenAbout = { navigateToTopLevel(TncfRoutes.ABOUT) },
                            onOpenWebsite = { navController.navigate(TncfRoutes.WEBSITE) },
                            onOpenItsAi = { navigateToTopLevel(TncfRoutes.ITS_AI) },
                            onOpenThemes = { navigateToTopLevel(TncfRoutes.THEMES) },
                            onReplaySplash = viewModel::replaySplash,
                            itsAiEnabled = uiState.preferences.itsAiEnabled,
                            themesEnabled = uiState.preferences.themesEnabled,
                            devCustomGreeting = uiState.preferences.devCustomGreeting,
                            devBannerText = uiState.preferences.devBannerText,
                            devShowDebugBadge = uiState.preferences.devShowDebugBadge || LocalDevFlags.current.isOn("ui_dev_mode_badge")
                        )
                    }
                    composable(TncfRoutes.CHALLENGE) {
                        BibleChallengeScreen()
                    }
                    composable(TncfRoutes.QUESTIONS) {
                        BibleQuestionsScreen(
                            onOpenBibleChapter = { bookId, chapter ->
                                val book = com.example.data.NivBibleCatalog.findBookById(bookId)
                                viewModel.loadBibleChapter(book, chapter)
                                navigateToTopLevel(TncfRoutes.BIBLE)
                            }
                        )
                    }
                    composable(TncfRoutes.ITS_AI) {
                        if (uiState.preferences.itsAiEnabled) {
                            ItsAiScreen(
                                username = uiState.preferences.username,
                                activeCustomTheme = if (uiState.preferences.themesEnabled) {
                                    uiState.preferences.customThemePalette
                                } else {
                                    null
                                },
                                onApplyCustomTheme = viewModel::applyCustomTheme,
                                onNavigateBack = {
                                    if (!navController.popBackStack()) returnToMainMenu()
                                },
                                itsAiViewModel = itsAiViewModel
                            )
                        } else {
                            FeatureDisabledScreen(
                                title = "its.ai is turned off",
                                description = "its.ai is turned off by default. You can enable it anytime in About.",
                                onOpenAbout = { navigateToTopLevel(TncfRoutes.ABOUT) }
                            )
                        }
                    }
                    composable(TncfRoutes.THEMES) {
                        if (uiState.preferences.themesEnabled) {
                            ThemeStudioScreen(
                                activeCustomTheme = uiState.preferences.customThemePalette,
                                themeMode = uiState.preferences.themeMode,
                                themeConfig = uiState.preferences.themeConfig,
                                savedPalettes = uiState.preferences.savedCustomPalettes,
                                onApplyCustomTheme = viewModel::applyCustomTheme,
                                onResetCustomTheme = viewModel::resetCustomTheme,
                                onThemeModeChange = viewModel::setThemeMode,
                                onUpdateThemeConfig = viewModel::updateThemeConfig,
                                onResetThemeConfig = viewModel::resetThemeConfig,
                                onSaveCustomPalette = viewModel::saveCustomPalette,
                                onDeleteSavedPalette = viewModel::deleteSavedPalette,
                                onNavigateBack = {
                                    if (!navController.popBackStack()) returnToMainMenu()
                                },
                                itsAiViewModel = itsAiViewModel
                            )
                        } else {
                            FeatureDisabledScreen(
                                title = "Themes is turned off",
                                description = "Themes is turned off by default. You can enable it anytime in About.",
                                onOpenAbout = { navigateToTopLevel(TncfRoutes.ABOUT) }
                            )
                        }
                    }
                    composable(TncfRoutes.HOME) {
                        HomeScreen(
                            uiState = uiState,
                            onPreviousScripture = viewModel::previousScripture,
                            onNextScripture = viewModel::nextScripture,
                            onOpenBible = { navigateToTopLevel(TncfRoutes.BIBLE) },
                            onOpenSongs = { navigateToTopLevel(TncfRoutes.SONGS) },
                            onOpenVideos = { navigateToTopLevel(TncfRoutes.VIDEOS) },
                            onOpenPhotos = { photoId -> navController.navigate(TncfRoutes.photosRoute(photoId)) },
                            onOpenWebsite = { navController.navigate(TncfRoutes.WEBSITE) },
                            onOpenMainMenu = ::returnToMainMenu,
                            onReplaySplash = viewModel::replaySplash,
                            onTriggerNoticeNotification = ::triggerNoticeNotification
                        )
                    }
                    composable(TncfRoutes.EVENTS) {
                        EventsScreen(
                            onOpenMainMenu = ::returnToMainMenu,
                            onTriggerNoticeNotification = ::triggerNoticeNotification
                        )
                    }
                    composable(TncfRoutes.DEVOTIONAL) {
                        DevotionalScreen(
                            onOpenBibleChapter = { bookId, chapter ->
                                val book = com.example.data.NivBibleCatalog.findBookById(bookId)
                                viewModel.loadBibleChapter(book, chapter)
                                navigateToTopLevel(TncfRoutes.BIBLE)
                            }
                        )
                    }
                    composable(TncfRoutes.PLANS) {
                        ReadingPlanScreen(
                            completedDays = uiState.preferences.completedReadingDays,
                            onToggleDay = viewModel::toggleReadingPlanDay,
                            onOpenBibleChapter = { bookId, chapter ->
                                val book = com.example.data.NivBibleCatalog.findBookById(bookId)
                                viewModel.loadBibleChapter(book, chapter)
                                navigateToTopLevel(TncfRoutes.BIBLE)
                            }
                        )
                    }
                    composable(TncfRoutes.PRAYER) {
                        PrayerWallScreen(
                            prayerRequests = uiState.preferences.prayerRequests,
                            defaultAuthorName = uiState.preferences.username,
                            onAddPrayerRequest = viewModel::addPrayerRequest,
                            onPrayForRequest = viewModel::incrementPrayerSupport,
                            onToggleAnswered = viewModel::togglePrayerAnswered,
                            onDeleteRequest = viewModel::deletePrayerRequest
                        )
                    }
                    composable(TncfRoutes.NOTES) {
                        SermonNotesScreen(
                            notes = uiState.preferences.sermonNotes,
                            onSaveNote = viewModel::saveSermonNote,
                            onDeleteNote = viewModel::deleteSermonNote
                        )
                    }
                    composable(TncfRoutes.TIMER) {
                        PrayerTimerScreen(
                            completedSessions = uiState.preferences.prayerTimerSessions,
                            onSessionCompleted = viewModel::incrementPrayerTimerSessions
                        )
                    }
                    composable(TncfRoutes.BIBLE) {
                        BibleScreen(
                            uiState = uiState,
                            onSelectTestament = viewModel::selectBibleTestament,
                            onBookSearchChange = viewModel::updateBibleBookSearch,
                            onLoadChapter = viewModel::loadBibleChapter,
                            onPreviousChapter = viewModel::previousBibleChapter,
                            onNextChapter = viewModel::nextBibleChapter,
                            onToggleLargeReadingText = viewModel::setLargeReadingText,
                            onSelectTranslation = viewModel::selectBibleTranslation,
                            onOpenVersePictureBook = viewModel::openVersePictureBook,
                            onSelectPictureBookVerse = viewModel::selectPictureBookVerse,
                            onCloseVersePictureBook = viewModel::closeVersePictureBook,
                            onGenerateVersePicture = viewModel::generateActiveVersePicture,
                            onDeleteVersePicture = viewModel::deleteActiveVersePicture,
                            onPreviousPictureVerse = viewModel::previousVerseInPictureBook,
                            onNextPictureVerse = viewModel::nextVerseInPictureBook,
                            versePictureKeyFor = viewModel::versePictureKey
                        )
                    }
                    composable(TncfRoutes.SONGS) {
                        SongsScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSongSearch,
                            onSelectLanguage = viewModel::selectSongLanguage,
                            onSelectFilter = viewModel::selectSongFilter,
                            onSelectScriptMode = viewModel::setSongScriptMode,
                            onOpenSong = viewModel::openSong,
                            onCloseMobileReader = viewModel::closeMobileSongReader,
                            onStepSong = viewModel::stepSong,
                            onToggleFavorite = viewModel::toggleFavoriteSong,
                            onToggleLargeReadingText = viewModel::setLargeReadingText
                        )
                    }
                    composable(TncfRoutes.VIDEOS) {
                        PrayerVideosScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateVideoSearch,
                            onSelectCategory = viewModel::selectVideoCategory,
                            onRefresh = viewModel::refreshPrayerVideos,
                            onPlayVideo = viewModel::openVideoPlayer,
                            onSelectTabletVideo = viewModel::selectTabletVideo,
                            onOpenPhotos = { navigateToTopLevel(TncfRoutes.PHOTOS_BASE) }
                        )
                    }
                    composable(
                        route = TncfRoutes.PHOTOS,
                        arguments = listOf(
                            navArgument("photoId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val initialPhotoId = backStackEntry.arguments?.getString("photoId")
                        val signedInUid = currentUser?.uid?.takeIf { it.isNotBlank() }
                        val defaultUploader = uiState.preferences.username.ifBlank {
                            currentUser?.displayName.orEmpty().ifBlank { "TNCF Member" }
                        }
                        if (signedInUid != null) {
                            key(signedInUid) {
                                val sharedPhotosViewModel: SharedPhotosViewModel = viewModel(
                                    key = "shared_photos_$signedInUid",
                                    factory = viewModelFactory {
                                        initializer {
                                            SharedPhotosViewModel(
                                                SharedPhotosRepository(context.applicationContext)
                                            )
                                        }
                                    }
                                )
                                val sharedPhotosState by sharedPhotosViewModel.feedState.collectAsStateWithLifecycle()
                                val uploadState by sharedPhotosViewModel.uploadState.collectAsStateWithLifecycle()
                                PhotosScreen(
                                    initialPhotoId = initialPhotoId,
                                    onOpenVideos = { navigateToTopLevel(TncfRoutes.VIDEOS) },
                                    onNavigateBack = if (initialPhotoId != null) {
                                        { navController.popBackStack() }
                                    } else {
                                        null
                                    },
                                    currentUserId = signedInUid,
                                    defaultUploaderName = defaultUploader,
                                    localPhotos = uiState.preferences.localPhotos,
                                    photoStorageMode = uiState.preferences.photoStorageMode,
                                    onPhotoStorageModeChange = viewModel::setPhotoStorageMode,
                                    sharedPhotosState = sharedPhotosState,
                                    uploadState = uploadState,
                                    onAddLocalPhoto = viewModel::addLocalPhoto,
                                    onDeleteLocalPhoto = viewModel::deleteLocalPhoto,
                                    onUploadPhoto = { uri, title, caption, category, uploaderName ->
                                        sharedPhotosViewModel.uploadPhoto(
                                            context = context,
                                            uri = uri,
                                            title = title,
                                            caption = caption,
                                            category = category,
                                            uploaderName = uploaderName
                                        )
                                    },
                                    onResetUploadState = sharedPhotosViewModel::resetUploadState,
                                    onDeleteSharedPhoto = sharedPhotosViewModel::deletePhoto
                                )
                            }
                        } else {
                            PhotosScreen(
                                initialPhotoId = initialPhotoId,
                                onOpenVideos = { navigateToTopLevel(TncfRoutes.VIDEOS) },
                                onNavigateBack = if (initialPhotoId != null) {
                                    { navController.popBackStack() }
                                } else {
                                    null
                                },
                                currentUserId = null,
                                defaultUploaderName = defaultUploader,
                                localPhotos = uiState.preferences.localPhotos,
                                photoStorageMode = uiState.preferences.photoStorageMode,
                                onPhotoStorageModeChange = viewModel::setPhotoStorageMode,
                                onAddLocalPhoto = viewModel::addLocalPhoto,
                                onDeleteLocalPhoto = viewModel::deleteLocalPhoto
                            )
                        }
                    }
                    composable(TncfRoutes.WEBSITE) {
                        WebsiteScreen()
                    }
                    composable(TncfRoutes.ABOUT) {
                        AboutScreen(
                            uiState = uiState,
                            onOpenPhotos = { navController.navigate(TncfRoutes.photosRoute(null)) },
                            onThemeModeChange = viewModel::setThemeMode,
                            onLargeReadingTextChange = viewModel::setLargeReadingText,
                            onReplaySplash = viewModel::replaySplash,
                            onReplayAndroidSetup = viewModel::replayAndroidSetup,
                            onTriggerNoticeNotification = ::triggerNoticeNotification,
                            onUpdateUsername = viewModel::updateUsername,
                            onAddPrayerRequest = viewModel::addPrayerRequest,
                            onPrayForRequest = viewModel::incrementPrayerSupport,
                            onTogglePrayerAnswered = viewModel::togglePrayerAnswered,
                            onDeletePrayerRequest = viewModel::deletePrayerRequest,
                            onItsAiEnabledChange = viewModel::setItsAiEnabled,
                            onThemesEnabledChange = viewModel::setThemesEnabled,
                            onPicturesBibleEnabledChange = viewModel::setPicturesBibleEnabled,
                            onOpenItsAi = { navigateToTopLevel(TncfRoutes.ITS_AI) },
                            onOpenThemes = { navigateToTopLevel(TncfRoutes.THEMES) },
                            onOpenBible = { navigateToTopLevel(TncfRoutes.BIBLE) },
                            onSetDeveloperOptionsEnabled = viewModel::setDeveloperOptionsEnabled,
                            onSaveDeveloperOverrides = viewModel::saveDeveloperOverrides,
                            onResetDeveloperOverrides = viewModel::resetDeveloperOverrides,
                            onToggleDevFeatureFlag = viewModel::setDevFeatureFlag,
                            onResetAllDevFlags = viewModel::resetAllDevFlags,
                            onSelectDevModLoader = viewModel::setDevModLoader,
                            onToggleDevMod = viewModel::setDevModEnabled,
                            onEnableFabricLiteModPack = viewModel::enableFabricLiteModPack,
                            onDisableAllDevMods = viewModel::disableAllDevMods,
                            onResetAllDevMods = viewModel::resetAllDevMods,
                            onSaveCustomMod = viewModel::saveCustomMod,
                            onToggleCustomMod = viewModel::toggleCustomMod,
                            onDeleteCustomMod = viewModel::deleteCustomMod,
                            onSaveDreamsUiConfig = viewModel::saveDreamsUiConfig,
                            onSaveDevStartupId = viewModel::saveDevStartupId,
                            onSetDevShowStartupIdOnSplash = viewModel::setDevShowStartupIdOnSplash,
                            onSetDevStartupIntroStyle = viewModel::setDevStartupIntroStyle,
                            onSetDevStartupSoundEnabled = viewModel::setDevStartupSoundEnabled,
                            onPreviewIntroVideo = viewModel::previewSplashVideo
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeatureDisabledScreen(
    title: String,
    description: String,
    onOpenAbout: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onOpenAbout,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("feature_disabled_open_about_button")
                ) {
                    Text("Open About")
                }
            }
        }
    }
}
