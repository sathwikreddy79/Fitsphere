package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import com.example.R
import com.example.data.catalog.ExpertTrainingTip
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.AiGeneratedVideoRecord
import com.example.data.model.AiVideoCustomization
import com.example.data.model.AiVideoGenerationState
import com.example.data.model.AiVideoSubjectType
import com.example.data.model.ChatMessage
import com.example.data.model.MealLog
import com.example.data.model.ProteinRecipe
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutProgram
import com.example.ui.components.RecipeCookingVideoDialog
import com.example.ui.components.WorkoutHowToVideoDialog
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard

private val LearnWatchCategories = listOf(
    "All",
    "Workout Tutorials",
    "Gym Training",
    "Home Workouts",
    "Protein Cooking",
    "Healthy Recipes",
    "Protein Shake Tutorials",
    "Meal Preparation",
    "Yoga & Recovery",
    "Beginner Training",
    "Expert Tips",
    "Favorites"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoHubScreen(
    profile: UserProfile = UserProfile(),
    workoutsHistory: List<WorkoutLog> = emptyList(),
    todayMeals: List<MealLog> = emptyList(),
    favoriteIds: Set<String> = emptySet(),
    offlineIds: Set<String> = emptySet(),
    customVideoUris: Map<String, String> = emptyMap(),
    generatedAiVideos: List<AiGeneratedVideoRecord> = emptyList(),
    aiVideoGenState: AiVideoGenerationState = AiVideoGenerationState(),
    initialShowAiStudio: Boolean = false,
    onPreviewAiVideoPlan: (AiVideoSubjectType, String, String, AiVideoCustomization) -> Unit = { _, _, _, _ -> },
    onGenerateAiVideo: (AiVideoSubjectType, String, String, String, AiVideoCustomization) -> Unit = { _, _, _, _, _ -> },
    onCancelAiVideoGeneration: () -> Unit = {},
    onDeleteGeneratedAiVideo: (String) -> Unit = {},
    onToggleFavorite: (String) -> Unit = {},
    onToggleOffline: (String) -> Unit = {},
    onSaveCustomVideoUri: (String, String?) -> Unit = { _, _ -> },
    videoAssistantMessages: List<ChatMessage> = emptyList(),
    videoAssistantBusy: Boolean = false,
    onAskVideoAssistant: (question: String, demoTitle: String, demoType: String, currentStep: String, language: String, extraDetails: String) -> Unit = { _, _, _, _, _, _ -> },
    onClearVideoAssistant: () -> Unit = {},
    onStartWorkout: (WorkoutProgram) -> Unit
) {
    val workouts = FitSphereCatalog.workoutPrograms
    val recipes = FitSphereCatalog.proteinRecipes
    val expertTips = FitSphereCatalog.expertTips

    var activeHubTab by remember(initialShowAiStudio) { mutableStateOf(if (initialShowAiStudio) 1 else 0) }
    var selectedCategory by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var activeWorkoutVideo by remember { mutableStateOf<WorkoutProgram?>(null) }
    var activeRecipeVideo by remember { mutableStateOf<ProteinRecipe?>(null) }

    // Personalized Smart Video Recommendations
    val smartRecommendedWorkout = remember(profile, workoutsHistory) {
        val prefersHome = profile.equipment.none { "gym" in it.lowercase() || "barbell" in it.lowercase() }
        when {
            profile.activityLevel == "beginner" -> workouts.firstOrNull { it.difficulty == "beginner" }
            profile.fitnessGoal == "lose_fat" -> workouts.firstOrNull { it.category == "hiit" }
            profile.fitnessGoal == "endurance" -> workouts.firstOrNull { it.category == "cardio" }
            prefersHome -> workouts.firstOrNull { it.category == "home" || it.category == "bodyweight" }
            else -> workouts.firstOrNull { it.category == "gym" }
        } ?: workouts.first()
    }

    val proteinConsumed = todayMeals.sumOf { it.proteinG }
    val proteinGap = (profile.dailyProteinTargetG - proteinConsumed).coerceAtLeast(0.0)
    val smartRecommendedRecipe = remember(profile, proteinGap) {
        val vegOnly = profile.dietPreference in listOf("veg", "vegan")
        val veganOnly = profile.dietPreference == "vegan"
        val eligible = recipes.filter { rec ->
            (!veganOnly || rec.vegan) && (!vegOnly || rec.vegetarian)
        }.ifEmpty { recipes }
        if (proteinGap > 30) {
            eligible.maxByOrNull { it.proteinG } ?: eligible.first()
        } else {
            eligible.firstOrNull { it.category.equals("Shakes", true) } ?: eligible.first()
        }
    }

    val filteredWorkouts = remember(searchQuery, selectedCategory, favoriteIds) {
        val catMatches = workouts.filter { prog ->
            when (selectedCategory) {
                "All", "Workout Tutorials" -> true
                "Gym Training" -> prog.category in listOf("gym", "strength", "dumbbell")
                "Home Workouts" -> prog.category in listOf("home", "bodyweight", "hiit", "cardio")
                "Yoga & Recovery" -> prog.category in listOf("yoga", "stretching", "mobility")
                "Beginner Training" -> prog.difficulty.equals("beginner", ignoreCase = true) ||
                    prog.exercises.any { it.difficulty.equals("beginner", ignoreCase = true) }
                "Favorites" -> prog.id in favoriteIds
                else -> false
            }
        }
        catMatches.filter { prog ->
            searchQuery.isBlank() ||
                prog.title.contains(searchQuery, ignoreCase = true) ||
                prog.category.contains(searchQuery, ignoreCase = true) ||
                prog.equipment.contains(searchQuery, ignoreCase = true) ||
                prog.exercises.any { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    val filteredRecipes = remember(searchQuery, selectedCategory, favoriteIds) {
        val catMatches = recipes.filter { rec ->
            when (selectedCategory) {
                "All" -> true
                "Protein Cooking" -> rec.category in listOf("Chicken", "Fish", "Meat", "Eggs", "Paneer", "Soy", "Post-Workout")
                "Healthy Recipes" -> rec.category in listOf("Dal & Lentils", "Vegan", "Salads", "Breakfast", "Fish")
                "Protein Shake Tutorials" -> rec.category.equals("Shakes", ignoreCase = true)
                "Meal Preparation" -> (rec.prepMin + rec.cookMin) >= 15 || rec.category in listOf("Post-Workout", "Chicken", "Dal & Lentils", "Meal Prep")
                "Beginner Training" -> rec.difficulty.equals("Beginner", ignoreCase = true)
                "Favorites" -> rec.id in favoriteIds
                else -> false
            }
        }
        catMatches.filter { rec ->
            searchQuery.isBlank() ||
                rec.title.contains(searchQuery, ignoreCase = true) ||
                rec.category.contains(searchQuery, ignoreCase = true) ||
                rec.ingredients.any { it.contains(searchQuery, ignoreCase = true) }
        }
    }

    val filteredTips = remember(searchQuery, selectedCategory) {
        val showTips = selectedCategory in listOf("All", "Expert Tips")
        if (!showTips) emptyList()
        else expertTips.filter { tip ->
            searchQuery.isBlank() ||
                tip.title.contains(searchQuery, ignoreCase = true) ||
                tip.summary.contains(searchQuery, ignoreCase = true)
        }
    }

    val totalItems = workouts.size + recipes.size + expertTips.size

    Column(modifier = Modifier.fillMaxSize()) {
        SecondaryTabRow(
            selectedTabIndex = activeHubTab,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Tab(
                selected = activeHubTab == 0,
                onClick = { activeHubTab = 0 },
                text = { Text("Guided Library") },
                modifier = Modifier.testTag("tab_guided_library")
            )
            Tab(
                selected = activeHubTab == 1,
                onClick = { activeHubTab = 1 },
                text = { Text("AI Video Studio (${generatedAiVideos.size})") },
                modifier = Modifier.testTag("tab_ai_video_studio")
            )
        }

        if (activeHubTab == 1) {
            AiVideoStudioScreen(
                genState = aiVideoGenState,
                savedVideos = generatedAiVideos,
                onPreviewActionPlan = onPreviewAiVideoPlan,
                onGenerateRealVideo = onGenerateAiVideo,
                onCancelGeneration = onCancelAiVideoGeneration,
                onDeleteVideo = onDeleteGeneratedAiVideo
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlassCard(
                        accentBorder = true,
                        onClick = { activeHubTab = 1 }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = EmeraldPulse.copy(alpha = 0.16f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EmeraldPulse)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("AI Human Performance Video Generator", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Create real photorealistic human workout reps & step-by-step cooking MP4s with Google Veo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { activeHubTab = 1 },
                                modifier = Modifier.testTag("open_ai_video_studio_cta")
                            ) {
                                Text("Open")
                            }
                        }
                    }
                }
                item {
                    GlassCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = CyberCyan.copy(alpha = 0.16f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = CyberCyan)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Learn & Watch Hub", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$totalItems interactive form guides, cooking walkthroughs & expert notes — English, हिन्दी & తెలుగు",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onClearVideoAssistant()
                            activeWorkoutVideo = smartRecommendedWorkout
                        },
                        modifier = Modifier.weight(1f).testTag("video_hub_quick_workout")
                    ) {
                        Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Workout Guide")
                    }
                    OutlinedButton(
                        onClick = {
                            onClearVideoAssistant()
                            activeRecipeVideo = smartRecommendedRecipe
                        },
                        modifier = Modifier.weight(1f).testTag("video_hub_quick_cooking")
                    ) {
                        Icon(Icons.Rounded.SoupKitchen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cooking Guide")
                    }
                }
            }
        }

        // Smart Video Recommendations Row
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CyberCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Smart Video Picks For You", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Matched to ${profile.activityLevel} • ${profile.dietPreference} • ${proteinGap.toInt()}g protein left today",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CyberCyan.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onClearVideoAssistant()
                                activeWorkoutVideo = smartRecommendedWorkout
                            }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("RECOMMENDED FORM", style = MaterialTheme.typography.labelSmall, color = CyberCyan, fontWeight = FontWeight.Bold)
                            Text(smartRecommendedWorkout.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${smartRecommendedWorkout.durationMin}m • ${smartRecommendedWorkout.difficulty}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = AmberEnergy.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, AmberEnergy.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onClearVideoAssistant()
                                activeRecipeVideo = smartRecommendedRecipe
                            }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("RECOMMENDED RECIPE", style = MaterialTheme.typography.labelSmall, color = AmberEnergy, fontWeight = FontWeight.Bold)
                            Text(smartRecommendedRecipe.title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${smartRecommendedRecipe.proteinG.toInt()}g Protein • ${smartRecommendedRecipe.calories} kcal", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        // Search & 10+ Category Filter Strip
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                label = { Text("Search push-up, pull-up, deadlift, chicken curry, paneer, shake...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("video_hub_search")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LearnWatchCategories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) }
                    )
                }
            }
        }

        if (filteredWorkouts.isNotEmpty()) {
            item {
                Text(
                    text = "Exercise Form Demonstrations (${filteredWorkouts.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = CyberCyan
                )
            }
            items(filteredWorkouts, key = { "vid_${it.id}" }) { program ->
                val thumbRes = when (program.category.lowercase()) {
                    "yoga", "stretching", "mobility", "home", "bodyweight" -> R.drawable.img_video_trainer_mat
                    "hiit", "cardio", "dumbbell" -> R.drawable.img_video_trainer_squat
                    else -> R.drawable.img_video_trainer_strength
                }
                val hasCustomMp4 = !customVideoUris[program.id].isNullOrBlank()
                VideoAcademyCard(
                    drawableRes = thumbRes,
                    badgeLabel = if (hasCustomMp4) "MP4 ATTACHED • ${program.category.uppercase()}" else "GUIDED COACH (PREVIEW) • ${program.category.uppercase()}",
                    badgeColor = if (hasCustomMp4) EmeraldPulse else CyberCyan,
                    durationBadge = "${program.durationMin}m • 6-Step Form",
                    title = program.title,
                    subtitle = "${program.equipment} • ${program.exercises.joinToString(", ") { it.name }}",
                    primaryCta = "Open Guide",
                    secondaryCta = "Start Session",
                    isFavorite = program.id in favoriteIds,
                    isOfflineSaved = program.id in offlineIds,
                    cardTestTag = "hub_video_${program.id}",
                    onToggleFavorite = { onToggleFavorite(program.id) },
                    onToggleOffline = { onToggleOffline(program.id) },
                    onWatchClick = {
                        onClearVideoAssistant()
                        activeWorkoutVideo = program
                    },
                    onSecondaryClick = { onStartWorkout(program) }
                )
            }
        }

        if (filteredRecipes.isNotEmpty()) {
            item {
                Text(
                    text = "Protein Kitchen & Shake Cooking Guides (${filteredRecipes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = AmberEnergy
                )
            }
            items(filteredRecipes, key = { "rec_${it.id}" }) { recipe ->
                val thumbRes = if (recipe.category.contains("shake", ignoreCase = true) || recipe.category.contains("salad", ignoreCase = true) || recipe.category.contains("vegan", ignoreCase = true)) {
                    R.drawable.img_video_chef_prep
                } else {
                    R.drawable.img_video_chef_cook
                }
                val hasCustomMp4 = !customVideoUris[recipe.id].isNullOrBlank()
                VideoAcademyCard(
                    drawableRes = thumbRes,
                    badgeLabel = if (hasCustomMp4) "MP4 ATTACHED • ${recipe.category.uppercase()}" else "GUIDED CHEF (PREVIEW) • ${recipe.category.uppercase()}",
                    badgeColor = if (hasCustomMp4) EmeraldPulse else AmberEnergy,
                    durationBadge = "${recipe.prepMin + recipe.cookMin}m • ${recipe.proteinG.toInt()}g P",
                    title = recipe.title,
                    subtitle = "${recipe.calories} kcal • C ${recipe.carbsG.toInt()}g • F ${recipe.fatG.toInt()}g • ${recipe.equipment}",
                    primaryCta = "Watch & Cook",
                    secondaryCta = null,
                    isFavorite = recipe.id in favoriteIds,
                    isOfflineSaved = recipe.id in offlineIds,
                    cardTestTag = "hub_video_${recipe.id}",
                    onToggleFavorite = { onToggleFavorite(recipe.id) },
                    onToggleOffline = { onToggleOffline(recipe.id) },
                    onWatchClick = {
                        onClearVideoAssistant()
                        activeRecipeVideo = recipe
                    },
                    onSecondaryClick = null
                )
            }
        }

        if (filteredTips.isNotEmpty()) {
            item {
                Text(
                    text = "Expert Form & Kitchen Tips (${filteredTips.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldPulse
                )
            }
            items(filteredTips, key = { it.id }) { tip ->
                ExpertTipCard(tip = tip)
            }
        }

        if (filteredWorkouts.isEmpty() && filteredRecipes.isEmpty() && filteredTips.isEmpty()) {
            item {
                GlassCard {
                    Text("No matches found", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (selectedCategory == "Favorites") "Tap the heart button on any workout or cooking guide to save Favorites."
                        else "Try clearing your search or switching category tabs.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        }
    }
    }

    activeWorkoutVideo?.let { prog ->
        WorkoutHowToVideoDialog(
            program = prog,
            initialExerciseIndex = 0,
            isFavorite = prog.id in favoriteIds,
            isOfflineSaved = prog.id in offlineIds,
            customVideoUri = customVideoUris[prog.id],
            onToggleFavorite = { onToggleFavorite(prog.id) },
            onToggleOffline = { onToggleOffline(prog.id) },
            onSaveCustomVideoUri = { uri -> onSaveCustomVideoUri(prog.id, uri) },
            assistantMessages = videoAssistantMessages,
            assistantBusy = videoAssistantBusy,
            onAskAssistant = { q, step, lang ->
                onAskVideoAssistant(
                    q,
                    prog.title,
                    "Workout Form Coaching",
                    step,
                    lang,
                    "Difficulty=${prog.difficulty}, Equipment=${prog.equipment}"
                )
            },
            onDismiss = { activeWorkoutVideo = null }
        )
    }

    activeRecipeVideo?.let { rec ->
        RecipeCookingVideoDialog(
            recipe = rec,
            isFavorite = rec.id in favoriteIds,
            isOfflineSaved = rec.id in offlineIds,
            customVideoUri = customVideoUris[rec.id],
            onToggleFavorite = { onToggleFavorite(rec.id) },
            onToggleOffline = { onToggleOffline(rec.id) },
            onSaveCustomVideoUri = { uri -> onSaveCustomVideoUri(rec.id, uri) },
            assistantMessages = videoAssistantMessages,
            assistantBusy = videoAssistantBusy,
            onAskAssistant = { q, step, lang ->
                onAskVideoAssistant(
                    q,
                    rec.title,
                    "Protein Kitchen Chef",
                    step,
                    lang,
                    "${rec.proteinG.toInt()}g protein, ${rec.calories} kcal, Ingredients: ${rec.ingredients.joinToString()}"
                )
            },
            onDismiss = { activeRecipeVideo = null }
        )
    }
}

@Composable
private fun ExpertTipCard(tip: ExpertTrainingTip) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = EmeraldPulse.copy(alpha = 0.16f), modifier = Modifier.size(34.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = EmeraldPulse, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "${tip.category.uppercase()} • ${tip.durationBadge}",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPulse,
                    fontWeight = FontWeight.Bold
                )
                Text(tip.title, style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(tip.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        tip.takeaways.forEach { bullet ->
            Text("• $bullet", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun VideoAcademyCard(
    drawableRes: Int,
    badgeLabel: String,
    badgeColor: Color,
    durationBadge: String,
    title: String,
    subtitle: String,
    primaryCta: String,
    secondaryCta: String?,
    isFavorite: Boolean,
    isOfflineSaved: Boolean,
    cardTestTag: String,
    onToggleFavorite: () -> Unit,
    onToggleOffline: () -> Unit,
    onWatchClick: () -> Unit,
    onSecondaryClick: (() -> Unit)?
) {
    GlassCard(onClick = onWatchClick) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onWatchClick)
                .testTag(cardTestTag)
        ) {
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.72f))
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.65f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = badgeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = durationBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = CircleShape,
                color = badgeColor.copy(alpha = 0.92f),
                modifier = Modifier
                    .size(54.dp)
                    .align(Alignment.Center)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Open $title",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row {
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Toggle Favorite",
                        tint = if (isFavorite) CoralAlert else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleOffline) {
                    Icon(
                        if (isOfflineSaved) Icons.Rounded.DownloadDone else Icons.Rounded.DownloadForOffline,
                        contentDescription = "Toggle Offline Pack",
                        tint = if (isOfflineSaved) EmeraldPulse else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onWatchClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(primaryCta)
            }
            if (secondaryCta != null && onSecondaryClick != null) {
                OutlinedButton(
                    onClick = onSecondaryClick,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(secondaryCta)
                }
            }
        }
    }
}
