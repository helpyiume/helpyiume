package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.StartupCrashGuard
import com.example.data.AdminRepository
import com.example.data.AppMode
import com.example.data.SocialRepository
import com.example.ui.components.SosEmergencyDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.ColorPickerDialog
import com.example.ui.screens.FriendsBumpScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ParentModeScreen
import com.example.ui.screens.ParentSettingsScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.StoryScreen
import com.example.ui.screens.signOutHelptiume
import com.example.ui.theme.HelpTumeTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

private enum class AppTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    HOME("home", R.string.nav_home, Icons.Rounded.Home, Icons.Outlined.Home),
    CHAT("chat", R.string.nav_chat, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    FRIENDS("friends", R.string.nav_friends, Icons.Rounded.Groups, Icons.Outlined.Groups),
    STORIES("stories", R.string.nav_stories, Icons.Rounded.MenuBook, Icons.Outlined.MenuBook),
    QUIZ("quiz", R.string.nav_quiz, Icons.Rounded.Quiz, Icons.Outlined.Quiz),
}

@Composable
fun HelpTumeApp(viewModel: HelpTumeViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val isPrefsLoaded by viewModel.isPreferencesLoaded.collectAsStateWithLifecycle()
    val isParentMode = settings.hasCompletedOnboarding && settings.appMode == AppMode.PARENT

    val context = LocalContext.current
    var lastCrashSummary by remember { mutableStateOf(StartupCrashGuard.consumeLastCrash(context)) }
    val firebaseAuthResult = remember { runCatching { Firebase.auth } }
    val firebaseAuth = firebaseAuthResult.getOrNull()

    var currentUser by remember(firebaseAuth) { mutableStateOf(firebaseAuth?.currentUser) }
    DisposableEffect(firebaseAuth) {
        if (firebaseAuth == null) return@DisposableEffect onDispose {}
        val listener = FirebaseAuth.AuthStateListener { auth -> currentUser = auth.currentUser }
        firebaseAuth.addAuthStateListener(listener)
        onDispose { firebaseAuth.removeAuthStateListener(listener) }
    }

    HelpTumeTheme(
        selectedColor = settings.selectedColor,
        ageTier = settings.ageTier,
        isParentMode = isParentMode,
    ) {
        if (lastCrashSummary != null) {
            AlertDialog(
                onDismissRequest = { lastCrashSummary = null },
                title = { Text("Raport eroare anterioară") },
                text = {
                    Text(
                        text = lastCrashSummary.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                    )
                },
                confirmButton = {
                    TextButton(onClick = { lastCrashSummary = null }) {
                        Text("OK")
                    }
                },
            )
        }

        if (firebaseAuth == null) {
            val reason = firebaseAuthResult.exceptionOrNull()?.localizedMessage
                ?: "Configurația Firebase (google-services.json) lipsește sau nu este validă."
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "Helptiume nu a putut porni Firebase",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = reason,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            return@HelpTumeTheme
        }

        if (!isPrefsLoaded) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@HelpTumeTheme
        }

        val user = currentUser
        if (user == null || user.uid.isBlank()) {
            AuthScreen(
                onAuthSuccess = { currentUser = firebaseAuth.currentUser },
            )
            return@HelpTumeTheme
        }

        val uid = user.uid
        key(uid) {
            AuthenticatedHelpTumeContent(
                uid = uid,
                viewModel = viewModel,
            )
        }
    }
}

@Composable
private fun AuthenticatedHelpTumeContent(
    uid: String,
    viewModel: HelpTumeViewModel,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val socialRepository = remember(context) { SocialRepository(context) }
    val socialViewModel: SocialViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer { SocialViewModel(currentUserId = uid, repository = socialRepository) }
        },
    )

    val adminRepository = remember(context) { AdminRepository(context) }
    val adminViewModel: AdminViewModel = viewModel(
        key = "admin_$uid",
        factory = viewModelFactory {
            initializer { AdminViewModel(currentUserId = uid, repository = adminRepository) }
        },
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()
    val chatError by viewModel.chatError.collectAsStateWithLifecycle()
    val parentChatMessages by viewModel.parentChatMessages.collectAsStateWithLifecycle()
    val isParentChatLoading by viewModel.isParentChatLoading.collectAsStateWithLifecycle()
    val parentChatError by viewModel.parentChatError.collectAsStateWithLifecycle()
    val speakingId by viewModel.speakingId.collectAsStateWithLifecycle()
    val storyState by viewModel.storyState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()

    val myProfileState by socialViewModel.myProfileState.collectAsStateWithLifecycle()
    val friendshipsState by socialViewModel.friendshipsState.collectAsStateWithLifecycle()
    val messagesState by socialViewModel.messagesState.collectAsStateWithLifecycle()
    val activeFriendshipId by socialViewModel.activeFriendshipId.collectAsStateWithLifecycle()
    val searchResults by socialViewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by socialViewModel.isSearching.collectAsStateWithLifecycle()
    val isSavingProfile by socialViewModel.isSavingProfile.collectAsStateWithLifecycle()
    val isSendingMessage by socialViewModel.isSendingMessage.collectAsStateWithLifecycle()
    val socialFeedback by socialViewModel.feedbackMessage.collectAsStateWithLifecycle()

    val isAdmin by adminViewModel.isAdmin.collectAsStateWithLifecycle()
    val announcement by adminViewModel.announcement.collectAsStateWithLifecycle()
    val accessConfig by adminViewModel.accessConfig.collectAsStateWithLifecycle()
    val adminsList by adminViewModel.adminsList.collectAsStateWithLifecycle()
    val moderationProfiles by adminViewModel.moderationProfiles.collectAsStateWithLifecycle()
    val isClaimingAdmin by adminViewModel.isClaiming.collectAsStateWithLifecycle()
    val adminClaimError by adminViewModel.claimError.collectAsStateWithLifecycle()
    val adminClaimSuccess by adminViewModel.claimSuccess.collectAsStateWithLifecycle()
    val isAdminBusy by adminViewModel.isBusy.collectAsStateWithLifecycle()
    val adminFeedback by adminViewModel.panelFeedback.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.HOME) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var showAdminPanel by rememberSaveable { mutableStateOf(false) }
    var showColorPicker by rememberSaveable { mutableStateOf(false) }
    var showSosDialog by rememberSaveable { mutableStateOf(false) }

    val handleSignOut: () -> Unit = {
        viewModel.stopSpeaking()
        signOutHelptiume(
            credentialManager = credentialManager,
            scope = scope,
        )
    }

    if (!settings.hasCompletedOnboarding) {
        OnboardingScreen(
            onPreviewColor = { color -> viewModel.updateColor(color) },
            onComplete = { profile, color, ageYears, languageCode, countyCode ->
                viewModel.completeOnboarding(profile, color, ageYears, languageCode, countyCode)
            },
        )
        return
    }

    if (settings.appMode == AppMode.PARENT) {
        ParentModeScreen(
            settings = settings,
            messages = parentChatMessages,
            isLoading = isParentChatLoading,
            errorMessage = parentChatError,
            speakingId = speakingId,
            onSwitchMode = { mode -> viewModel.setAppMode(mode) },
            onSendMessage = viewModel::sendParentMessage,
            onRetry = viewModel::retryLastParentChat,
            onClearParentChat = viewModel::clearParentChat,
            onToggleSpeak = viewModel::toggleSpeak,
            onUpdateAgeYears = viewModel::updateAgeYears,
            onUpdateNickname = viewModel::updateNickname,
            onUpdateShortAnswers = viewModel::updateShortAnswers,
            onUpdatePrivacyGuard = viewModel::updatePrivacyGuard,
            onUpdateProfileAndColor = viewModel::updateProfileAndColor,
            onUpdateColor = viewModel::updateColor,
            onClearChildChat = viewModel::clearChat,
            onSaveEmergencyContact = viewModel::saveEmergencyContact,
            onOpenSosDialog = { showSosDialog = true },
        )
        if (showSosDialog) {
            SosEmergencyDialog(
                settings = settings,
                onDismiss = { showSosDialog = false },
            )
        }
        return
    }

    if (showAdminPanel && isAdmin) {
        AdminPanelScreen(
            currentUserId = uid,
            isOwner = adminViewModel.isOwner,
            accessConfig = accessConfig,
            announcement = announcement,
            adminsList = adminsList,
            profiles = moderationProfiles,
            isBusy = isAdminBusy,
            feedbackMessage = adminFeedback,
            onClearFeedback = adminViewModel::clearFeedback,
            onSaveAdminCode = adminViewModel::saveAdminCode,
            onToggleCodeEnabled = adminViewModel::toggleCodeEnabled,
            onSaveAnnouncement = adminViewModel::saveAnnouncement,
            onDeleteProfile = adminViewModel::deleteProfile,
            onRevokeAdmin = adminViewModel::revokeAdmin,
            onBack = { showAdminPanel = false },
        )
        return
    }

    if (showSettings) {
        ParentSettingsScreen(
            settings = settings,
            onBack = { showSettings = false },
            onUpdateAgeYears = viewModel::updateAgeYears,
            onUpdateNickname = viewModel::updateNickname,
            onUpdateShortAnswers = viewModel::updateShortAnswers,
            onUpdatePrivacyGuard = viewModel::updatePrivacyGuard,
            onUpdateProfileAndColor = viewModel::updateProfileAndColor,
            onUpdateColor = viewModel::updateColor,
            onClearChat = viewModel::clearChat,
            onUpdateLanguage = viewModel::updateLanguage,
            onUpdateRomaniaCounty = viewModel::updateRomaniaCounty,
            onSignOut = handleSignOut,
            isAdmin = isAdmin,
            isOwner = adminViewModel.isOwner,
            isClaimingAdmin = isClaimingAdmin,
            adminClaimError = adminClaimError,
            adminClaimSuccess = adminClaimSuccess,
            onClaimAdminCode = { code ->
                adminViewModel.claimAdminWithCode(code, settings.nickname)
            },
            onOpenAdminPanel = { showAdminPanel = true },
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    viewModel.stopSpeaking()
                                    currentTab = tab
                                },
                                modifier = Modifier.testTag("nav_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    viewModel.stopSpeaking()
                                    currentTab = tab
                                },
                                modifier = Modifier.testTag("rail_${tab.route}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (currentTab) {
                        AppTab.HOME -> HomeScreen(
                            settings = settings,
                            announcement = announcement,
                            onOpenChat = { prompt ->
                                currentTab = AppTab.CHAT
                                if (!prompt.isNullOrBlank()) {
                                    viewModel.sendMessage(prompt)
                                }
                            },
                            onOpenFriends = { currentTab = AppTab.FRIENDS },
                            onOpenStories = { currentTab = AppTab.STORIES },
                            onOpenQuiz = { currentTab = AppTab.QUIZ },
                            onOpenColorPicker = { showColorPicker = true },
                            onOpenSettings = { showSettings = true },
                            onOpenSos = { showSosDialog = true },
                            onSwitchMode = { mode -> viewModel.setAppMode(mode) },
                        )

                        AppTab.CHAT -> ChatScreen(
                            activeFriend = settings.activeFriend,
                            ageYears = settings.ageYears,
                            languageCode = settings.languageCode,
                            messages = chatMessages,
                            isLoading = isChatLoading,
                            errorMessage = chatError,
                            speakingId = speakingId,
                            onSendMessage = { viewModel.sendMessage(it, speakReply = false) },
                            onSendVoiceMessage = { viewModel.sendMessage(it, speakReply = true) },
                            onTriggerSos = { showSosDialog = true },
                            onRetry = viewModel::retryLastChat,
                            onClearChat = viewModel::clearChat,
                            onOpenFriends = { currentTab = AppTab.FRIENDS },
                            onSwitchMode = { mode -> viewModel.setAppMode(mode) },
                            onToggleSpeak = viewModel::toggleSpeak,
                        )

                        AppTab.FRIENDS -> FriendsBumpScreen(
                            settings = settings,
                            currentUserId = uid,
                            myProfileState = myProfileState,
                            friendshipsState = friendshipsState,
                            messagesState = messagesState,
                            activeFriendshipId = activeFriendshipId,
                            searchResults = searchResults,
                            isSearching = isSearching,
                            isSavingProfile = isSavingProfile,
                            isSendingMessage = isSendingMessage,
                            feedbackMessage = socialFeedback,
                            onClearFeedback = socialViewModel::clearFeedback,
                            onSaveProfile = { displayName, username, status ->
                                viewModel.updateNickname(displayName)
                                socialViewModel.saveProfile(
                                    displayName = displayName,
                                    username = username,
                                    ageTier = settings.ageTier,
                                    colorOption = settings.selectedColor,
                                    mood = settings.mood,
                                    statusText = status,
                                )
                            },
                            onSearchFriends = socialViewModel::searchFriends,
                            onClearSearch = socialViewModel::clearSearch,
                            onSendFriendRequest = socialViewModel::sendFriendRequest,
                            onAcceptRequest = socialViewModel::acceptRequest,
                            onRemoveFriendship = socialViewModel::removeFriendship,
                            onBumpRealFriend = socialViewModel::sendBump,
                            onOpenFriendChat = socialViewModel::openFriendChat,
                            onCloseFriendChat = socialViewModel::closeFriendChat,
                            onSendFriendMessage = socialViewModel::sendMessage,
                            onSelectMood = viewModel::updateMood,
                        )

                        AppTab.STORIES -> StoryScreen(
                            storyState = storyState,
                            speakingId = speakingId,
                            onGenerateStory = viewModel::generateStory,
                            onResetStory = viewModel::resetStory,
                            onToggleSpeak = viewModel::toggleSpeak,
                        )

                        AppTab.QUIZ -> QuizScreen(
                            ageTier = settings.ageTier,
                            quizState = quizState,
                            onStartQuiz = viewModel::startQuiz,
                            onSelectOption = viewModel::selectQuizOption,
                            onNextStep = viewModel::nextQuizStep,
                            onResetQuiz = viewModel::resetQuiz,
                        )
                    }
                }
            }
        }

        if (showColorPicker) {
            ColorPickerDialog(
                currentProfile = settings.kidProfile,
                currentColor = settings.selectedColor,
                onSelectProfile = viewModel::updateProfileAndColor,
                onSelectColor = viewModel::updateColor,
                onDismiss = { showColorPicker = false },
            )
        }

        if (showSosDialog) {
            SosEmergencyDialog(
                settings = settings,
                onOpenParentSetup = { viewModel.setAppMode(AppMode.PARENT) },
                onDismiss = { showSosDialog = false },
            )
        }
    }
}
