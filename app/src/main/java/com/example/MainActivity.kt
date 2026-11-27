package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ai.FitSphereAiRepository
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.signOut
import com.example.data.export.FitSphereCsvExporter
import com.example.data.firebase.configureAppCheck
import com.example.data.model.AiGeneratedVideoRecord
import com.example.data.model.UiState
import com.example.data.model.WorkoutProgram
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.repository.FitSphereRepository
import java.io.File
import com.example.data.repository.FitSphereStoreRepository
import com.example.ui.components.WorkoutHowToVideoDialog
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.FitnessQuestScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.ProteinKitchenScreen
import com.example.ui.screens.RecoveryScreen
import com.example.ui.screens.VideoHubScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.screens.store.FitSphereStoreScreen
import com.example.ui.theme.FitSphereTheme
import com.example.ui.theme.GlassCard
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.FitSphereStoreViewModel
import com.example.ui.viewmodel.FitSphereViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {

    private var activeStoreViewModel: FitSphereStoreViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureAppCheck(this, intent)

        val themeRepo = ThemePreferencesRepository(applicationContext)

        setContent {
            val scope = rememberCoroutineScope()
            val themeMode by themeRepo.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.DARK)
            val favoriteVideoIds by themeRepo.favoriteVideoIds.collectAsStateWithLifecycle(initialValue = emptySet())
            val offlineVideoPackIds by themeRepo.offlineVideoPackIds.collectAsStateWithLifecycle(initialValue = emptySet())
            val customVideoUris by themeRepo.customVideoUris.collectAsStateWithLifecycle(initialValue = emptyMap())
            val generatedAiVideos by themeRepo.generatedAiVideos.collectAsStateWithLifecycle(initialValue = emptyList())

            FitSphereTheme(themeMode = themeMode) {
                FitSphereAppRoot(
                    themeMode = themeMode,
                    favoriteVideoIds = favoriteVideoIds,
                    offlineVideoPackIds = offlineVideoPackIds,
                    customVideoUris = customVideoUris,
                    generatedAiVideos = generatedAiVideos,
                    onSaveGeneratedAiVideo = { rec -> scope.launch { themeRepo.saveGeneratedAiVideo(rec) } },
                    onDeleteGeneratedAiVideo = { id -> scope.launch { themeRepo.deleteGeneratedAiVideo(id) } },
                    onToggleFavoriteVideo = { id -> scope.launch { themeRepo.toggleFavoriteVideo(id) } },
                    onToggleOfflineVideo = { id -> scope.launch { themeRepo.toggleOfflinePack(id) } },
                    onSaveCustomVideoUri = { id, uri -> scope.launch { themeRepo.saveCustomVideoUri(id, uri) } },
                    onSelectThemeMode = { mode ->
                        scope.launch { themeRepo.setThemeMode(mode) }
                    },
                    onBindStoreViewModel = { storeVm ->
                        activeStoreViewModel = storeVm
                    }
                )
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        activeStoreViewModel?.onRazorpaySuccess(razorpayPaymentId)
    }

    override fun onPaymentError(code: Int, description: String?, paymentData: PaymentData?) {
        activeStoreViewModel?.onRazorpayError(code, description)
    }
}

@Composable
private fun FitSphereAppRoot(
    themeMode: ThemeMode,
    favoriteVideoIds: Set<String>,
    offlineVideoPackIds: Set<String>,
    customVideoUris: Map<String, String>,
    generatedAiVideos: List<AiGeneratedVideoRecord>,
    onSaveGeneratedAiVideo: (AiGeneratedVideoRecord) -> Unit,
    onDeleteGeneratedAiVideo: (String) -> Unit,
    onToggleFavoriteVideo: (String) -> Unit,
    onToggleOfflineVideo: (String) -> Unit,
    onSaveCustomVideoUri: (String, String?) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onBindStoreViewModel: (FitSphereStoreViewModel) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            val vm: FitSphereViewModel = viewModel(
                key = user.uid,
                factory = viewModelFactory {
                    initializer {
                        val app = this[APPLICATION_KEY] as Application
                        FitSphereViewModel(
                            repository = FitSphereRepository(app),
                            aiRepository = FitSphereAiRepository(),
                            currentUserId = user.uid
                        )
                    }
                }
            )
            val storeVm: FitSphereStoreViewModel = viewModel(
                key = "store_${user.uid}",
                factory = viewModelFactory {
                    initializer {
                        val app = this[APPLICATION_KEY] as Application
                        FitSphereStoreViewModel(
                            storeRepository = FitSphereStoreRepository(app),
                            aiRepository = FitSphereAiRepository(),
                            currentUserId = user.uid,
                            userEmail = user.email,
                            isEmailVerified = user.isEmailVerified
                        )
                    }
                }
            )
            LaunchedEffect(storeVm) {
                onBindStoreViewModel(storeVm)
            }
            AuthenticatedFitSphereShell(
                viewModel = vm,
                storeViewModel = storeVm,
                userName = user.displayName ?: "Athlete",
                userEmail = user.email,
                userPhotoUrl = user.photoUrl?.toString(),
                themeMode = themeMode,
                favoriteVideoIds = favoriteVideoIds,
                offlineVideoPackIds = offlineVideoPackIds,
                customVideoUris = customVideoUris,
                generatedAiVideos = generatedAiVideos,
                onSaveGeneratedAiVideo = onSaveGeneratedAiVideo,
                onDeleteGeneratedAiVideo = onDeleteGeneratedAiVideo,
                onToggleFavoriteVideo = onToggleFavoriteVideo,
                onToggleOfflineVideo = onToggleOfflineVideo,
                onSaveCustomVideoUri = onSaveCustomVideoUri,
                onSelectThemeMode = onSelectThemeMode,
                onSignOut = {
                    signOut(credentialManager = credentialManager, scope = scope)
                }
            )
        }
    }
}

private data class NavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

private val PrimaryMobileTabs = listOf(
    NavDestination("home", "Home", Icons.Rounded.Home, "nav_home"),
    NavDestination("workouts", "Workouts", Icons.Rounded.FitnessCenter, "nav_workouts"),
    NavDestination("nutrition", "Nutrition", Icons.Rounded.Restaurant, "nav_nutrition"),
    NavDestination("store", "Store", Icons.Rounded.Storefront, "nav_store")
)

private val AllDestinations = listOf(
    NavDestination("home", "Home Dashboard", Icons.Rounded.Home, "hub_home"),
    NavDestination("workouts", "Workouts", Icons.Rounded.FitnessCenter, "hub_workouts"),
    NavDestination("videos", "Learn & Watch", Icons.Rounded.VideoLibrary, "hub_videos"),
    NavDestination("ai_video_studio", "AI Video Studio", Icons.Rounded.MovieCreation, "hub_ai_video_studio"),
    NavDestination("nutrition", "Nutrition & Fuel", Icons.Rounded.Restaurant, "hub_nutrition"),
    NavDestination("store", "FitSphere Store", Icons.Rounded.Storefront, "hub_store"),
    NavDestination("kitchen", "AI Protein Kitchen", Icons.Rounded.SoupKitchen, "hub_kitchen"),
    NavDestination("coach", "AI Fitness Coach", Icons.Rounded.AutoAwesome, "hub_coach"),
    NavDestination("blueprint", "My Blueprint", Icons.Rounded.Bolt, "hub_blueprint"),
    NavDestination("recovery", "Smart Recovery Hub", Icons.Rounded.SelfImprovement, "hub_recovery"),
    NavDestination("progress", "Progress Intelligence", Icons.Rounded.Insights, "hub_progress"),
    NavDestination("quest", "Fitness Quest & Arena", Icons.Rounded.EmojiEvents, "hub_quest"),
    NavDestination("settings", "Profile & Settings", Icons.Rounded.Settings, "hub_settings"),
    NavDestination("privacy", "Privacy Policy", Icons.Rounded.PrivacyTip, "hub_privacy")
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AuthenticatedFitSphereShell(
    viewModel: FitSphereViewModel,
    storeViewModel: FitSphereStoreViewModel,
    userName: String,
    userEmail: String?,
    userPhotoUrl: String?,
    themeMode: ThemeMode,
    favoriteVideoIds: Set<String>,
    offlineVideoPackIds: Set<String>,
    customVideoUris: Map<String, String>,
    generatedAiVideos: List<AiGeneratedVideoRecord>,
    onSaveGeneratedAiVideo: (AiGeneratedVideoRecord) -> Unit,
    onDeleteGeneratedAiVideo: (String) -> Unit,
    onToggleFavoriteVideo: (String) -> Unit,
    onToggleOfflineVideo: (String) -> Unit,
    onSaveCustomVideoUri: (String, String?) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSignOut: () -> Unit
) {
    val shellContext = LocalContext.current
    val aiVideosDir = remember(shellContext) { File(shellContext.filesDir, "ai_videos") }
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val mealsState by viewModel.mealsState.collectAsStateWithLifecycle()
    val dailyLogsState by viewModel.dailyLogsState.collectAsStateWithLifecycle()
    val habitsState by viewModel.habitsState.collectAsStateWithLifecycle()
    val personalRecordsState by viewModel.personalRecordsState.collectAsStateWithLifecycle()
    val savedRecipesState by viewModel.savedRecipesState.collectAsStateWithLifecycle()
    val arenaLeaderboardState by viewModel.arenaLeaderboardState.collectAsStateWithLifecycle()
    val quests by viewModel.questsState.collectAsStateWithLifecycle()

    val feedback by viewModel.feedback.collectAsStateWithLifecycle()
    val timerState by viewModel.workoutTimer.collectAsStateWithLifecycle()
    val generatedRoutineState by viewModel.generatedRoutineState.collectAsStateWithLifecycle()
    val mealEstimateState by viewModel.mealEstimateState.collectAsStateWithLifecycle()
    val generatedRecipeState by viewModel.generatedRecipeState.collectAsStateWithLifecycle()
    val cookingChatMessages by viewModel.cookingChatMessages.collectAsStateWithLifecycle()
    val cookingChatBusy by viewModel.cookingChatBusy.collectAsStateWithLifecycle()
    val coachMessages by viewModel.coachMessages.collectAsStateWithLifecycle()
    val coachBusy by viewModel.coachBusy.collectAsStateWithLifecycle()
    val weeklyScheduleState by viewModel.weeklyScheduleState.collectAsStateWithLifecycle()
    val blueprintBusy by viewModel.blueprintBusy.collectAsStateWithLifecycle()
    val blueprintStreamText by viewModel.blueprintStreamText.collectAsStateWithLifecycle()
    val progressInsightState by viewModel.progressInsightState.collectAsStateWithLifecycle()
    val videoAssistantMessages by viewModel.videoAssistantMessages.collectAsStateWithLifecycle()
    val videoAssistantBusy by viewModel.videoAssistantBusy.collectAsStateWithLifecycle()
    val aiVideoGenState by viewModel.aiVideoGenState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val shellScope = rememberCoroutineScope()
    var currentRoute by remember { mutableStateOf("home") }
    var editingOnboarding by remember { mutableStateOf(false) }
    var showExploreSheet by remember { mutableStateOf(false) }
    var homeVideoProgram by remember { mutableStateOf<WorkoutProgram?>(null) }

    LaunchedEffect(feedback.message) {
        val msg = feedback.message
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    when (val pState = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Text("Syncing FitSphere AI...", style = MaterialTheme.typography.titleMedium)
                }
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                GlassCard {
                    Text("Connection Issue", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        pState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(16.dp))
                    OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) {
                        Text("Sign Out")
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = pState.data
            if (profile == null || !profile.onboardingDone || editingOnboarding) {
                BackHandler(enabled = editingOnboarding && profile?.onboardingDone == true) {
                    editingOnboarding = false
                }
                OnboardingScreen(
                    initialName = userName,
                    photoUrl = userPhotoUrl,
                    existingProfile = profile,
                    onCompleteOnboarding = { name, photo, goal, ageRange, level, diet, cuisine, equip, prefs, weight, sched, sleepNote, sleepHours ->
                        viewModel.saveOnboardingProfile(
                            displayName = name,
                            photoUrl = photo,
                            fitnessGoal = goal,
                            ageRange = ageRange,
                            activityLevel = level,
                            dietPreference = diet,
                            cuisinePreference = cuisine,
                            equipment = equip,
                            workoutPreferences = prefs,
                            weightKg = weight,
                            dailyScheduleNote = sched,
                            sleepRoutineNote = sleepNote,
                            sleepTargetHours = sleepHours,
                            generateAiBlueprint = true
                        )
                        editingOnboarding = false
                    }
                )
            } else {
                val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
                val meals = (mealsState as? UiState.Success)?.data.orEmpty()
                val dailyLogs = (dailyLogsState as? UiState.Success)?.data.orEmpty()
                val habits = (habitsState as? UiState.Success)?.data.orEmpty()
                val personalRecords = (personalRecordsState as? UiState.Success)?.data.orEmpty()
                val savedRecipes = (savedRecipesState as? UiState.Success)?.data.orEmpty()
                val arenaLeaderboard = (arenaLeaderboardState as? UiState.Success)?.data.orEmpty()
                val todayKey = viewModel.todayKey
                val todayLog = dailyLogs.firstOrNull { it.dateKey == todayKey }
                val todayMeals = meals.filter { it.dateKey == todayKey }
                val csvLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("text/csv")
                ) { uri ->
                    if (uri != null) {
                        val (csvContent, rowCount) = FitSphereCsvExporter.buildWellnessCsv(
                            profile = profile,
                            workouts = workouts,
                            meals = meals,
                            dailyLogs = dailyLogs,
                            habits = habits,
                            personalRecords = personalRecords
                        )
                        shellScope.launch {
                            val result = FitSphereCsvExporter.writeCsvToUri(shellContext, uri, csvContent)
                            val msg = if (result.isSuccess) {
                                "Exported $rowCount records to CSV successfully."
                            } else {
                                "CSV export failed: ${result.exceptionOrNull()?.localizedMessage ?: "Unknown error"}"
                            }
                            snackbarHostState.showSnackbar(msg)
                        }
                    }
                }
                val triggerCsvExport = {
                    csvLauncher.launch("fitsphere_export_${todayKey}.csv")
                }

                BackHandler(enabled = currentRoute != "home") {
                    currentRoute = "home"
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isWideScreen = maxWidth >= 840.dp
                    val currentTitle = AllDestinations.firstOrNull { it.route == currentRoute }?.label ?: "FitSphere AI"

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.96f),
                                    titleContentColor = MaterialTheme.colorScheme.onBackground
                                ),
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Rounded.Bolt,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = if (currentRoute == "home") "FitSphere AI" else currentTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Lvl ${profile.level} • ${profile.xp} XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = {
                                            val next = if (themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
                                            onSelectThemeMode(next)
                                        },
                                        modifier = Modifier.testTag("toggle_theme_button")
                                    ) {
                                        Icon(
                                            imageVector = if (themeMode == ThemeMode.LIGHT) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                            contentDescription = "Toggle Light or Dark Theme"
                                        )
                                    }
                                    IconButton(
                                        onClick = { currentRoute = "settings" },
                                        modifier = Modifier.testTag("top_profile_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = "Profile & Settings"
                                        )
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            if (!isWideScreen) {
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                                    tonalElevation = 0.dp
                                ) {
                                    PrimaryMobileTabs.forEach { dest ->
                                        val selected = currentRoute == dest.route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { currentRoute = dest.route },
                                            modifier = Modifier.testTag(dest.testTag),
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = { Text(dest.label, maxLines = 1) },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        )
                                    }
                                    val exploreSelected = currentRoute !in PrimaryMobileTabs.map { it.route }
                                    NavigationBarItem(
                                        selected = exploreSelected,
                                        onClick = { showExploreSheet = true },
                                        modifier = Modifier.testTag("nav_explore"),
                                        icon = { Icon(Icons.Rounded.Apps, contentDescription = "More Features") },
                                        label = { Text("More", maxLines = 1) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            if (isWideScreen) {
                                NavigationRail(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .verticalScroll(rememberScrollState()),
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    AllDestinations.forEach { dest ->
                                        NavigationRailItem(
                                            selected = currentRoute == dest.route,
                                            onClick = { currentRoute = dest.route },
                                            modifier = Modifier.testTag("rail_${dest.route}"),
                                            icon = { Icon(dest.icon, contentDescription = dest.label) },
                                            label = {
                                                Text(
                                                    dest.label.substringBefore(" "),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                Crossfade(targetState = currentRoute, label = "screen_crossfade") { route ->
                                    when (route) {
                                        "home" -> HomeDashboardScreen(
                                            profile = profile,
                                            todayLog = todayLog,
                                            workouts = workouts,
                                            todayMeals = todayMeals,
                                            habits = habits,
                                            quests = quests,
                                            todayKey = todayKey,
                                            onStartWorkout = { program ->
                                                viewModel.startWorkoutSession(program)
                                                currentRoute = "workouts"
                                            },
                                            onWatchWorkoutVideo = { program ->
                                                homeVideoProgram = program
                                            },
                                            onQuickAskCoach = { question ->
                                                currentRoute = "coach"
                                                viewModel.sendCoachMessage(question)
                                            },
                                            onAnswerAllFeaturedCoach = { qs ->
                                                currentRoute = "coach"
                                                viewModel.answerAllCoachQuestions(qs)
                                            },
                                            onAddWater = viewModel::addWater,
                                            onAddSteps = viewModel::addSteps,
                                            onToggleHabit = viewModel::toggleHabitCompletion,
                                            onNavigateToSection = { target -> currentRoute = target }
                                        )

                                        "videos", "ai_video_studio" -> VideoHubScreen(
                                            profile = profile,
                                            workoutsHistory = workouts,
                                            todayMeals = todayMeals,
                                            favoriteIds = favoriteVideoIds,
                                            offlineIds = offlineVideoPackIds,
                                            customVideoUris = customVideoUris,
                                            generatedAiVideos = generatedAiVideos,
                                            aiVideoGenState = aiVideoGenState,
                                            initialShowAiStudio = route == "ai_video_studio",
                                            onPreviewAiVideoPlan = viewModel::previewAiVideoActionPlan,
                                            onGenerateAiVideo = { subjType, title, cat, details, custom ->
                                                viewModel.generateRealAiHumanVideo(
                                                    outputDirectory = aiVideosDir,
                                                    subjectType = subjType,
                                                    subjectName = title,
                                                    category = cat,
                                                    customDetails = details,
                                                    customization = custom,
                                                    onVideoSaved = onSaveGeneratedAiVideo
                                                )
                                            },
                                            onCancelAiVideoGeneration = viewModel::cancelAiVideoGeneration,
                                            onDeleteGeneratedAiVideo = onDeleteGeneratedAiVideo,
                                            onToggleFavorite = onToggleFavoriteVideo,
                                            onToggleOffline = onToggleOfflineVideo,
                                            onSaveCustomVideoUri = onSaveCustomVideoUri,
                                            videoAssistantMessages = videoAssistantMessages,
                                            videoAssistantBusy = videoAssistantBusy,
                                            onAskVideoAssistant = viewModel::askVideoAssistant,
                                            onClearVideoAssistant = viewModel::clearVideoAssistant,
                                            onStartWorkout = { program ->
                                                viewModel.startWorkoutSession(program)
                                                currentRoute = "workouts"
                                            }
                                        )

                                        "workouts" -> WorkoutsScreen(
                                            workouts = workouts,
                                            timerState = timerState,
                                            generatedRoutineState = generatedRoutineState,
                                            onStartWorkout = viewModel::startWorkoutSession,
                                            onToggleTimerPlayPause = viewModel::toggleWorkoutTimerPlayPause,
                                            onAdjustTimer = viewModel::adjustTimerSeconds,
                                            onAdvanceStep = viewModel::advanceWorkoutStep,
                                            onCompleteWorkout = viewModel::completeActiveWorkout,
                                            onDismissPlayer = viewModel::dismissWorkoutPlayer,
                                            onLogManualWorkout = { title, cat, dur, cals, diff, count ->
                                                viewModel.logWorkout(title, cat, dur, cals, diff, count)
                                            },
                                            onDeleteWorkout = viewModel::deleteWorkout,
                                            onGenerateRoutine = viewModel::generateSmartRoutine,
                                            onClearGeneratedRoutine = viewModel::clearGeneratedRoutine,
                                            onOpenVideoHub = { currentRoute = "videos" }
                                        )

                                        "nutrition" -> NutritionScreen(
                                            profile = profile,
                                            todayLog = todayLog,
                                            meals = meals,
                                            todayKey = todayKey,
                                            mealEstimateState = mealEstimateState,
                                            onLogFoodCatalog = viewModel::logFoodCatalogItem,
                                            onLogMeal = viewModel::logMeal,
                                            onDeleteMeal = viewModel::deleteMeal,
                                            onEstimateText = viewModel::estimateMealWithText,
                                            onEstimatePhoto = viewModel::estimateMealWithPhoto,
                                            onClearEstimate = viewModel::clearMealEstimate,
                                            onAddWater = viewModel::addWater,
                                            onOpenProteinKitchen = { currentRoute = "kitchen" }
                                        )

                                        "store" -> FitSphereStoreScreen(
                                            storeViewModel = storeViewModel,
                                            profile = profile,
                                            todayMeals = todayMeals,
                                            onLogMealToNutrition = { meal ->
                                                viewModel.logMeal(
                                                    name = meal.name,
                                                    mealType = when (meal.category) {
                                                        "breakfast" -> "breakfast"
                                                        "dinner" -> "dinner"
                                                        "snacks" -> "snack"
                                                        else -> "lunch"
                                                    },
                                                    calories = meal.calories.toInt(),
                                                    proteinG = meal.proteinG,
                                                    carbsG = meal.carbsG,
                                                    fatG = meal.fatG,
                                                    fiberG = 4.0,
                                                    servingDesc = "${meal.portionSize} (FitSphere Store)",
                                                    aiEstimated = false
                                                )
                                            },
                                            onShowToast = { msg ->
                                                shellScope.launch { snackbarHostState.showSnackbar(msg) }
                                            }
                                        )

                                        "kitchen" -> ProteinKitchenScreen(
                                            savedRecipes = savedRecipes,
                                            generatedRecipeState = generatedRecipeState,
                                            cookingChatMessages = cookingChatMessages,
                                            cookingChatBusy = cookingChatBusy,
                                            onGenerateRecipe = viewModel::generateSmartRecipe,
                                            onSaveCatalogRecipe = viewModel::saveProteinRecipe,
                                            onSaveGeneratedRecipe = viewModel::saveGeneratedRecipe,
                                            onDeleteSavedRecipe = viewModel::deleteSavedRecipe,
                                            onLogCookedMeal = { name, cals, pro, carb, fat ->
                                                viewModel.logMeal(
                                                    name = name,
                                                    mealType = "dinner",
                                                    calories = cals,
                                                    proteinG = pro,
                                                    carbsG = carb,
                                                    fatG = fat,
                                                    fiberG = 4.0,
                                                    servingDesc = "Cooked in Protein Kitchen",
                                                    aiEstimated = false
                                                )
                                            },
                                            onSendCookingQuestion = viewModel::sendCookingAssistantMessage,
                                            onAnswerAllCookingQuestions = viewModel::answerAllCookingQuestions
                                        )

                                        "coach" -> AiCoachScreen(
                                            profile = profile,
                                            coachMessages = coachMessages,
                                            coachBusy = coachBusy,
                                            weeklyScheduleState = weeklyScheduleState,
                                            blueprintBusy = blueprintBusy,
                                            blueprintStreamText = blueprintStreamText,
                                            initialTab = 0,
                                            onSendCoachMessage = viewModel::sendCoachMessage,
                                            onAnswerAllQuestions = viewModel::answerAllCoachQuestions,
                                            onGenerateWeeklySchedule = viewModel::generateWeeklySchedule,
                                            onRegenerateBlueprint = { viewModel.regenerateBlueprint() },
                                            onEditOnboarding = { editingOnboarding = true }
                                        )

                                        "blueprint" -> AiCoachScreen(
                                            profile = profile,
                                            coachMessages = coachMessages,
                                            coachBusy = coachBusy,
                                            weeklyScheduleState = weeklyScheduleState,
                                            blueprintBusy = blueprintBusy,
                                            blueprintStreamText = blueprintStreamText,
                                            initialTab = 2,
                                            onSendCoachMessage = viewModel::sendCoachMessage,
                                            onAnswerAllQuestions = viewModel::answerAllCoachQuestions,
                                            onGenerateWeeklySchedule = viewModel::generateWeeklySchedule,
                                            onRegenerateBlueprint = { viewModel.regenerateBlueprint() },
                                            onEditOnboarding = { editingOnboarding = true }
                                        )

                                        "recovery" -> RecoveryScreen(
                                            todayLog = todayLog,
                                            onSubmitReadiness = viewModel::submitReadinessCheckIn
                                        )

                                        "progress" -> ProgressScreen(
                                            profile = profile,
                                            workouts = workouts,
                                            dailyLogs = dailyLogs,
                                            habits = habits,
                                            personalRecords = personalRecords,
                                            progressInsightState = progressInsightState,
                                            onGenerateInsights = viewModel::generateProgressInsights,
                                            onLogWeight = viewModel::logTodayWeight,
                                            onAddPersonalRecord = viewModel::addPersonalRecord,
                                            onDeletePersonalRecord = viewModel::deletePersonalRecord,
                                            onAddHabit = viewModel::addHabit,
                                            onDeleteHabit = viewModel::deleteHabit,
                                            onExportCsv = triggerCsvExport
                                        )

                                        "quest" -> FitnessQuestScreen(
                                            profile = profile,
                                            quests = quests,
                                            arenaLeaderboard = arenaLeaderboard,
                                            onTogglePublicProfile = viewModel::togglePublicArenaProfile
                                        )

                                        "settings" -> ProfileSettingsScreen(
                                            profile = profile,
                                            userEmail = userEmail,
                                            themeMode = themeMode,
                                            onSelectThemeMode = onSelectThemeMode,
                                            onTogglePublicProfile = viewModel::togglePublicArenaProfile,
                                            onEditOnboarding = { editingOnboarding = true },
                                            onOpenBlueprint = { currentRoute = "blueprint" },
                                            onOpenPrivacyPolicy = { currentRoute = "privacy" },
                                            onExportCsv = triggerCsvExport,
                                            onDeleteAllData = {
                                                viewModel.deleteAllMyData {
                                                    onSignOut()
                                                }
                                            },
                                            onSignOut = onSignOut
                                        )

                                        "privacy" -> PrivacyPolicyScreen(
                                            onBack = { currentRoute = "settings" }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (showExploreSheet) {
                        ModalBottomSheet(
                            onDismissRequest = { showExploreSheet = false },
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                            ) {
                                Text("FitSphere Ecosystem", style = MaterialTheme.typography.titleLarge)
                                Text(
                                    "Jump directly to any AI wellness module",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(14.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val secondaryPrimaryRoutes = PrimaryMobileTabs.map { it.route }.filter { it != "home" }
                                    AllDestinations.filter { it.route !in secondaryPrimaryRoutes }.forEach { dest ->
                                        val isCurrent = currentRoute == dest.route
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .fillMaxWidth(0.47f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable {
                                                    currentRoute = dest.route
                                                    showExploreSheet = false
                                                }
                                                .testTag(dest.testTag)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    dest.icon,
                                                    contentDescription = dest.label,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(Modifier.width(10.dp))
                                                Text(
                                                    dest.label,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    maxLines = 2
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                    }

                    homeVideoProgram?.let { prog ->
                        WorkoutHowToVideoDialog(
                            program = prog,
                            initialExerciseIndex = 0,
                            isFavorite = prog.id in favoriteVideoIds,
                            isOfflineSaved = prog.id in offlineVideoPackIds,
                            customVideoUri = customVideoUris[prog.id],
                            onToggleFavorite = { onToggleFavoriteVideo(prog.id) },
                            onToggleOffline = { onToggleOfflineVideo(prog.id) },
                            onSaveCustomVideoUri = { uri -> onSaveCustomVideoUri(prog.id, uri) },
                            assistantMessages = videoAssistantMessages,
                            assistantBusy = videoAssistantBusy,
                            onAskAssistant = { q, step, lang ->
                                viewModel.askVideoAssistant(
                                    question = q,
                                    demoTitle = prog.title,
                                    demoType = "Workout Form Coaching",
                                    currentStep = step,
                                    language = lang,
                                    extraDetails = "Difficulty=${prog.difficulty}, Equipment=${prog.equipment}"
                                )
                            },
                            onDismiss = { homeVideoProgram = null }
                        )
                    }
                }
            }
        }
    }
}
