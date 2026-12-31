package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.PhotoStorageMode
import com.example.data.SongScriptMode
import com.example.data.ThemeMode
import com.example.data.TncfContent
import com.example.data.TncfUserPreferences
import com.example.firebase.launchGoogleSignIn
import com.example.firebase.signOutGoogle
import com.example.notifications.TncfNotificationHelper
import com.example.ui.theme.LuminousGold
import com.example.ui.theme.PlayfairDisplayFamily
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private const val SETUP_TOTAL_STEPS = 5

@Composable
fun AndroidSetupScreen(
    preferences: TncfUserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLargeReadingTextChange: (Boolean) -> Unit,
    onSongScriptModeChange: (SongScriptMode) -> Unit,
    onPicturesBibleEnabledChange: (Boolean) -> Unit,
    onPhotoStorageModeChange: (PhotoStorageMode) -> Unit,
    onFinishSetup: (String) -> Unit,
    onSkipSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var currentStep by remember { mutableIntStateOf(0) }
    var usernameInput by remember(preferences.username) { mutableStateOf(preferences.username) }
    var notificationsEnabled by remember {
        mutableStateOf(TncfNotificationHelper.hasNotificationPermission(context))
    }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isSigningIn by remember { mutableStateOf(false) }
    var signInError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notificationsEnabled = granted
        if (granted) {
            TncfNotificationHelper.createNotificationChannel(context)
            TncfNotificationHelper.scheduleCottageMeetingReminders(context)
        }
    }

    BackHandler(enabled = currentStep > 0) {
        currentStep -= 1
    }

    val stepProgress by animateFloatAsState(
        targetValue = (currentStep + 1) / SETUP_TOTAL_STEPS.toFloat(),
        animationSpec = tween(durationMillis = 280),
        label = "android_setup_progress"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        val isWideTablet = maxWidth >= 640.dp
        val maxContentWidth = if (isWideTablet) 580.dp else 480.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Android Setup progress bar
            Column(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${TncfContent.SHORT_NAME} Setup",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Step ${currentStep + 1} of $SETUP_TOTAL_STEPS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { stepProgress },
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .testTag("setup_progress_indicator")
                )
            }

            // Middle Setup Step Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = currentStep,
                    transitionSpec = {
                        val forward = targetState >= initialState
                        (slideInHorizontally(tween(260)) { if (forward) it / 4 else -it / 4 } +
                            fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(200)) { if (forward) -it / 5 else it / 5 } +
                                fadeOut(tween(180)))
                    },
                    label = "android_setup_steps"
                ) { step ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 12.dp)
                    ) {
                        when (step) {
                            0 -> SetupWelcomeStep()
                            1 -> SetupProfileStep(
                                usernameInput = usernameInput,
                                onUsernameChange = { usernameInput = it },
                                onDone = { currentStep = 2 }
                            )
                            2 -> SetupAppearanceStep(
                                preferences = preferences,
                                onThemeModeChange = onThemeModeChange,
                                onLargeReadingTextChange = onLargeReadingTextChange,
                                onPicturesBibleEnabledChange = onPicturesBibleEnabledChange,
                                onSongScriptModeChange = onSongScriptModeChange
                            )
                            3 -> SetupPhotosModeStep(
                                selectedMode = preferences.photoStorageMode,
                                signedInUserName = currentUser?.displayName,
                                isSignedIn = currentUser != null,
                                isSigningIn = isSigningIn,
                                signInError = signInError,
                                onSelectMode = { mode ->
                                    signInError = null
                                    onPhotoStorageModeChange(mode)
                                },
                                onSignInWithGoogle = {
                                    isSigningIn = true
                                    signInError = null
                                    onPhotoStorageModeChange(PhotoStorageMode.GOOGLE)
                                    launchGoogleSignIn(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isSigningIn = false
                                            signInError = null
                                        },
                                        onAuthError = { message ->
                                            isSigningIn = false
                                            signInError = message
                                        },
                                        onAuthCancelled = {
                                            isSigningIn = false
                                        }
                                    )
                                },
                                onSignOutGoogle = {
                                    signOutGoogle(credentialManager, scope)
                                }
                            )
                            else -> SetupAlertsFinishStep(
                                username = usernameInput.trim(),
                                themeLabel = preferences.themeMode.label,
                                photosModeSummary = when {
                                    preferences.photoStorageMode == PhotoStorageMode.LOCAL -> "Local (No Account)"
                                    currentUser != null -> "Google Shared (Connected)"
                                    else -> "Google Shared (Sign in later)"
                                },
                                bibleModeSummary = if (preferences.picturesBibleEnabled) {
                                    "Pictures Bible (Illustrated)"
                                } else {
                                    "Standard Text Bible (BSB)"
                                },
                                notificationsEnabled = notificationsEnabled,
                                onEnableNotifications = {
                                    if (TncfNotificationHelper.hasNotificationPermission(context)) {
                                        TncfNotificationHelper.createNotificationChannel(context)
                                        TncfNotificationHelper.scheduleCottageMeetingReminders(context)
                                        notificationsEnabled = true
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        TncfNotificationHelper.markPromptedPermission(context)
                                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        notificationsEnabled = true
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Pinned Android OOBE Bottom Bar (Skip / Back on left, Next / Finish pill on right)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier
                    .widthIn(max = maxContentWidth)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep == 0) {
                    TextButton(
                        onClick = onSkipSetup,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_skip_button")
                    ) {
                        Text("Skip setup")
                    }
                } else {
                    TextButton(
                        onClick = { currentStep -= 1 },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_back_button")
                    ) {
                        Text("Back")
                    }
                }

                Button(
                    onClick = {
                        if (currentStep < SETUP_TOTAL_STEPS - 1) {
                            currentStep += 1
                        } else {
                            onFinishSetup(usernameInput)
                        }
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag(if (currentStep == SETUP_TOTAL_STEPS - 1) "setup_finish_button" else "setup_next_button")
                ) {
                    Text(
                        text = when (currentStep) {
                            0 -> "Get started"
                            SETUP_TOTAL_STEPS - 1 -> "Finish"
                            else -> "Next"
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AndroidSetupHeader(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = CircleShape,
        modifier = Modifier.size(54.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(28.dp)
            )
        }
    }
    Spacer(modifier = Modifier.height(18.dp))
    Text(
        text = title,
        style = MaterialTheme.typography.headlineLarge.copy(
            fontFamily = PlayfairDisplayFamily,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onBackground
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SetupWelcomeStep() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = CircleShape,
            border = BorderStroke(1.5.dp, LuminousGold),
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                Image(
                    painter = painterResource(id = R.drawable.img_official_tncf_logo),
                    contentDescription = "TNCF Official Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Welcome to\n${TncfContent.FULL_NAME}",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = PlayfairDisplayFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Let’s set up your fellowship app in a few quick steps—personalizing your greeting, reading comfort, and church event alerts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, LuminousGold.copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "OUR MOTTO · ${TncfContent.MOTTO_REFERENCE.uppercase()}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "“${TncfContent.MOTTO}”",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlayfairDisplayFamily,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SetupInfoBullet(
            icon = Icons.Outlined.AutoStories,
            title = "Complete Offline Bible & Bilingual Songbook",
            detail = "66-book Berean Standard Bible and English/Malayalam hymns ready even without Wi-Fi."
        )
        Spacer(modifier = Modifier.height(10.dp))
        SetupInfoBullet(
            icon = Icons.Outlined.Lock,
            title = "Local or Optional Google",
            detail = "Use everything on your device with no account, or sign in with Google only if you want shared community photos."
        )
    }
}

@Composable
private fun SetupProfileStep(
    usernameInput: String,
    onUsernameChange: (String) -> Unit,
    onDone: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AndroidSetupHeader(
            icon = Icons.Outlined.Person,
            title = "What should we call you?",
            subtitle = "Add your own username or first name. It personalizes your Main Menu welcome and pre-fills prayer requests."
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = usernameInput,
            onValueChange = onUsernameChange,
            label = { Text("Your Name or Username") },
            placeholder = { Text("e.g. Samuel, Grace24") },
            leadingIcon = {
                Icon(imageVector = Icons.Outlined.Person, contentDescription = null)
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("setup_username_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Saved locally on this Android device only. You can update or clear it anytime in About.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupAppearanceStep(
    preferences: TncfUserPreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onLargeReadingTextChange: (Boolean) -> Unit,
    onPicturesBibleEnabledChange: (Boolean) -> Unit,
    onSongScriptModeChange: (SongScriptMode) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AndroidSetupHeader(
            icon = Icons.Outlined.Palette,
            title = "Display & worship reading",
            subtitle = "Choose the theme, font size, and songbook script that feels most comfortable during service."
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "App Theme",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = preferences.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("setup_theme_${mode.name.lowercase()}")
                        ) {
                            Text(mode.label, maxLines = 1)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Larger Reading Text",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Easier scripture & lyrics reading in church",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = preferences.largeReadingText,
                        onCheckedChange = onLargeReadingTextChange,
                        modifier = Modifier.testTag("setup_large_text_switch")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Use a Pictures Bible?",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Show illustrated artwork with Bible chapters",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = preferences.picturesBibleEnabled,
                        onCheckedChange = onPicturesBibleEnabledChange,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("setup_pictures_bible_switch")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Songbook Script Display",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SongScriptMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = preferences.songScriptMode == mode,
                            onClick = { onSongScriptModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = SongScriptMode.entries.size
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("setup_script_${mode.name.lowercase()}")
                        ) {
                            Text(
                                text = when (mode) {
                                    SongScriptMode.BOTH -> "Both"
                                    SongScriptMode.MALAYALAM -> "Malayalam"
                                    SongScriptMode.MANGLISH -> "Manglish"
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupPhotosModeStep(
    selectedMode: PhotoStorageMode,
    signedInUserName: String?,
    isSignedIn: Boolean,
    isSigningIn: Boolean,
    signInError: String?,
    onSelectMode: (PhotoStorageMode) -> Unit,
    onSignInWithGoogle: () -> Unit,
    onSignOutGoogle: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        AndroidSetupHeader(
            icon = Icons.Outlined.PhotoLibrary,
            title = "Choose how photos work",
            subtitle = "Pick whether photos you add stay only on this device or sync with everyone using Google. You can switch anytime in Photos or About."
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Option 1: Local Only (No Account)
        val localSelected = selectedMode == PhotoStorageMode.LOCAL
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = if (localSelected) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = BorderStroke(
                width = if (localSelected) 2.dp else 1.dp,
                color = if (localSelected) LuminousGold else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { onSelectMode(PhotoStorageMode.LOCAL) }
                .testTag("setup_photos_local_card")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Local Only (No Account)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (localSelected) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = "Selected",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add photos instantly with the + button right on this device. No sign-in required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Option 2: Google Shared Gallery
        val googleSelected = selectedMode == PhotoStorageMode.GOOGLE
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = if (googleSelected) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
                } else {
                    MaterialTheme.colorScheme.surface
                }
            ),
            border = BorderStroke(
                width = if (googleSelected) 2.dp else 1.dp,
                color = if (googleSelected) LuminousGold else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.large)
                .clickable { onSelectMode(PhotoStorageMode.GOOGLE) }
                .testTag("setup_photos_google_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.CloudUpload,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Google (Shared Gallery)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (googleSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sign in with Google so photos you add with + are shared live with everyone in the app.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (googleSelected) {
                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (isSignedIn) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Signed in as ${signedInUserName?.takeIf { it.isNotBlank() } ?: "Google Account"}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(
                                onClick = onSignOutGoogle,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("setup_google_sign_out_button")
                            ) {
                                Text("Sign out")
                            }
                        }
                    } else {
                        Button(
                            onClick = onSignInWithGoogle,
                            enabled = !isSigningIn,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("setup_google_sign_in_button")
                        ) {
                            if (isSigningIn) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Signing in…")
                            } else {
                                Text("Sign in with Google")
                            }
                        }
                        if (!signInError.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = signInError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(
                                onClick = { onSelectMode(PhotoStorageMode.LOCAL) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("setup_use_local_instead_button")
                            ) {
                                Text("Use local instead")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupAlertsFinishStep(
    username: String,
    themeLabel: String,
    photosModeSummary: String,
    bibleModeSummary: String,
    notificationsEnabled: Boolean,
    onEnableNotifications: () -> Unit
) {
    val featuredNotice = TncfContent.featuredNotice

    Column(modifier = Modifier.fillMaxWidth()) {
        AndroidSetupHeader(
            icon = Icons.Outlined.TaskAlt,
            title = "Stay connected & all set",
            subtitle = "Turn on church event alerts so you never miss gatherings like this week’s ${featuredNotice.title}."
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                1.5.dp,
                if (notificationsEnabled) LuminousGold else MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (notificationsEnabled) Icons.Outlined.CheckCircle else Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (notificationsEnabled) "Church Event Alerts Active" else "Church Event Reminders",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${featuredNotice.title} · ${featuredNotice.dateLabel} at ${featuredNotice.timeLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onEnableNotifications,
                    enabled = !notificationsEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("setup_enable_notifications_button")
                ) {
                    Text(
                        text = if (notificationsEnabled) "Notifications Enabled ✓" else "Allow Church Notifications"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Your TNCF Setup Summary",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                SetupSummaryRow("Profile", username.ifBlank { "Fellowship Guest" })
                SetupSummaryRow("Theme", themeLabel)
                SetupSummaryRow("Photos", photosModeSummary)
                SetupSummaryRow("Offline Bible", bibleModeSummary)
                SetupSummaryRow("Main Menu", "Events, Sermon Audio & Video, Songs")
            }
        }
    }
}

@Composable
private fun SetupInfoBullet(
    icon: ImageVector,
    title: String,
    detail: String
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SetupSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
