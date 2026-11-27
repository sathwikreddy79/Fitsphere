package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.ChatMessage
import com.example.data.model.GeneratedRecipe
import com.example.data.model.ProteinRecipe
import com.example.data.model.SavedRecipe
import com.example.data.model.UiState
import com.example.ui.components.RecipeCookingVideoDialog
import com.example.ui.theme.AiEstimateBadge
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.WellnessDisclaimerBanner
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProteinKitchenScreen(
    savedRecipes: List<SavedRecipe>,
    generatedRecipeState: UiState<GeneratedRecipe>?,
    cookingChatMessages: List<ChatMessage>,
    cookingChatBusy: Boolean,
    onGenerateRecipe: (String, Int, String) -> Unit,
    onSaveCatalogRecipe: (ProteinRecipe) -> Unit,
    onSaveGeneratedRecipe: (GeneratedRecipe) -> Unit,
    onDeleteSavedRecipe: (String) -> Unit,
    onLogCookedMeal: (String, Int, Double, Double, Double) -> Unit,
    onSendCookingQuestion: (String) -> Unit,
    onAnswerAllCookingQuestions: (List<String>) -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Recipes", "AI Generator", "Cooking AI", "Saved")
    var activeCookingRecipe by remember { mutableStateOf<ProteinRecipe?>(null) }
    var activeVideoRecipe by remember { mutableStateOf<ProteinRecipe?>(null) }

    fun GeneratedRecipe.toProteinRecipe(): ProteinRecipe = ProteinRecipe(
        id = "gen_${title.hashCode()}",
        title = title,
        category = category,
        prepMin = prepMin,
        cookMin = cookMin,
        difficulty = "Custom AI",
        proteinG = proteinG,
        calories = calories,
        carbsG = carbsG,
        fatG = fatG,
        equipment = "Kitchen basics",
        ingredients = ingredients,
        steps = steps,
        safetyNote = safetyNote,
        vegetarian = false,
        vegan = false,
        videoUrl = videoUrl
    )

    fun SavedRecipe.toProteinRecipe(): ProteinRecipe = ProteinRecipe(
        id = id,
        title = title,
        category = category,
        prepMin = prepMin.toInt(),
        cookMin = cookMin.toInt(),
        difficulty = "Saved",
        proteinG = proteinG,
        calories = calories.toInt(),
        carbsG = carbsG,
        fatG = fatG,
        equipment = "Kitchen",
        ingredients = ingredients,
        steps = steps,
        safetyNote = safetyNote ?: "Follow standard food hygiene and safe cooking temperatures.",
        vegetarian = false,
        vegan = false
    )

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (selectedTab) {
            0 -> RecipeLibraryTab(
                onOpenCookingMode = { activeCookingRecipe = it },
                onWatchVideo = { activeVideoRecipe = it },
                onSaveRecipe = onSaveCatalogRecipe
            )
            1 -> SmartRecipeGeneratorTab(
                generatedRecipeState = generatedRecipeState,
                onGenerateRecipe = onGenerateRecipe,
                onSaveGeneratedRecipe = onSaveGeneratedRecipe,
                onStartCooking = { gen -> activeCookingRecipe = gen.toProteinRecipe() },
                onWatchVideo = { gen -> activeVideoRecipe = gen.toProteinRecipe() }
            )
            2 -> CookingAssistantTab(
                messages = cookingChatMessages,
                busy = cookingChatBusy,
                onSend = onSendCookingQuestion,
                onAnswerAll = onAnswerAllCookingQuestions
            )
            3 -> SavedCookbookTab(
                savedRecipes = savedRecipes,
                onDelete = onDeleteSavedRecipe,
                onStartCooking = { saved -> activeCookingRecipe = saved.toProteinRecipe() },
                onWatchVideo = { saved -> activeVideoRecipe = saved.toProteinRecipe() }
            )
        }
    }

    // Interactive Step-by-Step Cooking Mode Modal
    activeCookingRecipe?.let { recipe ->
        InteractiveCookingModeDialog(
            recipe = recipe,
            onWatchVideo = { activeVideoRecipe = recipe },
            onLogMeal = { servings ->
                onLogCookedMeal(
                    recipe.title,
                    recipe.calories * servings,
                    recipe.proteinG * servings,
                    recipe.carbsG * servings,
                    recipe.fatG * servings
                )
            },
            onDismiss = { activeCookingRecipe = null }
        )
    }

    activeVideoRecipe?.let { recipe ->
        RecipeCookingVideoDialog(
            recipe = recipe,
            onDismiss = { activeVideoRecipe = null }
        )
    }
}

@Composable
private fun RecipeLibraryTab(
    onOpenCookingMode: (ProteinRecipe) -> Unit,
    onWatchVideo: (ProteinRecipe) -> Unit,
    onSaveRecipe: (ProteinRecipe) -> Unit
) {
    val categories = listOf(
        "All", "Chicken", "Meat", "Fish", "Eggs",
        "Paneer", "Soy", "Dal & Lentils", "Salads", "Breakfast", "Vegan", "Shakes", "Post-Workout"
    )
    var selectedCat by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }
    var maxCookMin by remember { mutableIntStateOf(30) }
    var minProtein by remember { mutableIntStateOf(0) }

    val filtered = remember(selectedCat, searchQuery, maxCookMin, minProtein) {
        FitSphereCatalog.proteinRecipes.filter { r ->
            (selectedCat == "All" || r.category.equals(selectedCat, ignoreCase = true)) &&
                (searchQuery.isBlank() || r.title.contains(searchQuery, ignoreCase = true) || r.ingredients.any { it.contains(searchQuery, ignoreCase = true) }) &&
                r.cookMin <= maxCookMin &&
                r.proteinG >= minProtein
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_protein_kitchen),
                    contentDescription = "AI Protein Kitchen healthy dishes",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.9f))))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("AI Protein Kitchen", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Text("Beginner-friendly step-by-step high-protein cooking academy", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                label = { Text("Search chicken, fish, paneer, eggs, oats...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    FilterChip(selected = selectedCat == cat, onClick = { selectedCat = cat }, label = { Text(cat) })
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = maxCookMin == 15,
                    onClick = { maxCookMin = if (maxCookMin == 15) 30 else 15 },
                    label = { Text("<= 15m Cook") }
                )
                FilterChip(
                    selected = minProtein == 30,
                    onClick = { minProtein = if (minProtein == 30) 0 else 30 },
                    label = { Text("30g+ Protein") }
                )
            }
        }

        items(filtered, key = { it.id }) { recipe ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onWatchVideo(recipe) }
                    ) {
                        Image(
                            painter = painterResource(
                                id = if (recipe.category.contains("shake", ignoreCase = true) || recipe.category.contains("vegan", ignoreCase = true)) {
                                    R.drawable.img_video_chef_prep
                                } else {
                                    R.drawable.img_video_chef_cook
                                }
                            ),
                            contentDescription = "Watch ${recipe.title} step-by-step chef video",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.42f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = AmberEnergy.copy(alpha = 0.9f),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Play cooking video",
                                        tint = Color.Black,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(recipe.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${recipe.category} • ${recipe.prepMin + recipe.cookMin}m total • ${recipe.difficulty}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Est. ${recipe.proteinG.toInt()}g Protein • ${recipe.calories} kcal • C:${recipe.carbsG.toInt()}g • F:${recipe.fatG.toInt()}g",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = { onSaveRecipe(recipe) }) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = "Save recipe")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Key hygiene: ${recipe.safetyNote}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onWatchVideo(recipe) },
                        modifier = Modifier.weight(1f).testTag("watch_recipe_video_${recipe.id}")
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, contentDescription = "Watch recipe video", modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Recipe Video")
                    }
                    Button(
                        onClick = { onOpenCookingMode(recipe) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cook Mode")
                    }
                }
            }
        }

        item {
            WellnessDisclaimerBanner(
                text = "Food Safety Guide: Cook poultry to 74°C (165°F), ground meat to 71°C (160°F), fish to 63°C (145°F), and eggs until firm. Wash hands & boards after raw meat prep. Macros are estimates."
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SmartRecipeGeneratorTab(
    generatedRecipeState: UiState<GeneratedRecipe>?,
    onGenerateRecipe: (String, Int, String) -> Unit,
    onSaveGeneratedRecipe: (GeneratedRecipe) -> Unit,
    onStartCooking: (GeneratedRecipe) -> Unit,
    onWatchVideo: (GeneratedRecipe) -> Unit
) {
    var ingredientsInput by remember { mutableStateOf("") }
    var maxTime by remember { mutableIntStateOf(20) }
    var equipment by remember { mutableStateOf("Skillet / Pan") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GlassCard(accentBorder = true) {
                Text("AI Smart Recipe Generator", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Tell AI what ingredients you have (e.g., \"200g chicken, 2 eggs and rice\" or \"paneer, spinach and oats\") for a healthy high-protein recipe.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ingredientsInput,
                    onValueChange = { ingredientsInput = it },
                    label = { Text("Available ingredients") },
                    modifier = Modifier.fillMaxWidth().testTag("recipe_ingredients_input")
                )
                Spacer(Modifier.height(8.dp))
                Text("Max Cooking Time", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 20, 30, 45).forEach { m ->
                        FilterChip(selected = maxTime == m, onClick = { maxTime = m }, label = { Text("${m}m") })
                    }
                }
                Text("Kitchen Equipment", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Skillet / Pan", "Air Fryer", "Pressure Cooker", "Blender").forEach { eq ->
                        FilterChip(selected = equipment == eq, onClick = { equipment = eq }, label = { Text(eq) })
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = { onGenerateRecipe(ingredientsInput, maxTime, equipment) },
                    enabled = ingredientsInput.isNotBlank() && generatedRecipeState !is UiState.Loading,
                    modifier = Modifier.fillMaxWidth().testTag("generate_recipe_btn")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate High-Protein Recipe")
                }
            }
        }

        when (generatedRecipeState) {
            is UiState.Loading -> item {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Creating your step-by-step recipe...")
                    }
                }
            }
            is UiState.Error -> item {
                GlassCard { Text(generatedRecipeState.message, color = MaterialTheme.colorScheme.error) }
            }
            is UiState.Success -> item {
                val rec = generatedRecipeState.data
                GlassCard(accentBorder = true) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(rec.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        AiEstimateBadge()
                    }
                    Text(
                        "Est. ${rec.proteinG.toInt()}g Protein • ${rec.calories} kcal • Prep ${rec.prepMin}m / Cook ${rec.cookMin}m",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Ingredients:", style = MaterialTheme.typography.titleSmall)
                    rec.ingredients.forEach { ing -> Text("• $ing", style = MaterialTheme.typography.bodySmall) }
                    Spacer(Modifier.height(8.dp))
                    Text("Steps:", style = MaterialTheme.typography.titleSmall)
                    rec.steps.forEachIndexed { i, st -> Text("${i + 1}. $st", style = MaterialTheme.typography.bodySmall) }
                    Spacer(Modifier.height(8.dp))
                    WellnessDisclaimerBanner(text = rec.safetyNote)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onSaveGeneratedRecipe(rec) }, modifier = Modifier.weight(1f)) {
                            Text("Save")
                        }
                        OutlinedButton(onClick = { onWatchVideo(rec) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Video")
                        }
                        Button(onClick = { onStartCooking(rec) }, modifier = Modifier.weight(1f)) {
                            Text("Cook")
                        }
                    }
                }
            }
            null -> Unit
        }
    }
}

@Composable
private fun CookingAssistantTab(
    messages: List<ChatMessage>,
    busy: Boolean,
    onSend: (String) -> Unit,
    onAnswerAll: (List<String>) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val prompts = listOf(
        "How do I cook chicken for muscle building?",
        "High-protein vegetarian breakfast ideas?",
        "How do I prepare fish with minimal oil?",
        "What can I cook with paneer and eggs?"
    )

    val listState = rememberLazyListState()
    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilledTonalButton(
                onClick = { onAnswerAll(prompts) },
                modifier = Modifier.testTag("cooking_answer_all_btn")
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Answer All ${prompts.size} Cooking Qs")
            }
            if (busy) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Live", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(prompts) { p ->
                FilterChip(selected = false, onClick = { onSend(p) }, label = { Text(p) })
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (msg.fromUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            if (msg.fromUser) "You" else "Protein Cooking AI",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(msg.text.ifBlank { if (msg.streaming) "Answering..." else "" }, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Ask a cooking question...") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (input.isNotBlank()) {
                        onSend(input)
                        input = ""
                    }
                }),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    onSend(input)
                    input = ""
                },
                enabled = input.isNotBlank()
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send cooking question")
            }
        }
    }
}

@Composable
private fun SavedCookbookTab(
    savedRecipes: List<SavedRecipe>,
    onDelete: (String) -> Unit,
    onStartCooking: (SavedRecipe) -> Unit,
    onWatchVideo: (SavedRecipe) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (savedRecipes.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "Your saved cookbook is empty. Bookmark recipes from the Library or save AI-generated recipes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(savedRecipes, key = { it.id }) { rec ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.title, style = MaterialTheme.typography.titleMedium)
                            Text("${rec.proteinG.toInt()}g Protein • ${rec.calories} kcal • ${rec.prepMin + rec.cookMin} min", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                        }
                        IconButton(onClick = { onDelete(rec.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete saved recipe")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onWatchVideo(rec) }, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cooking Video")
                        }
                        Button(onClick = { onStartCooking(rec) }, modifier = Modifier.weight(1f)) {
                            Text("Cook Mode")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveCookingModeDialog(
    recipe: ProteinRecipe,
    onWatchVideo: () -> Unit,
    onLogMeal: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var servings by remember { mutableIntStateOf(1) }
    val checkedIngredients = remember { mutableStateListOf<Int>() }
    val completedSteps = remember { mutableStateListOf<Int>() }
    var cookTimerSec by remember { mutableIntStateOf((recipe.cookMin.coerceAtLeast(1)) * 60) }
    var timerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(timerRunning) {
        while (timerRunning && cookTimerSec > 0) {
            delay(1000L)
            cookTimerSec -= 1
        }
        if (cookTimerSec == 0) timerRunning = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(recipe.title) },
        text = {
            LazyColumn(
                modifier = Modifier.height(420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Servings: ${servings}x (${(recipe.proteinG * servings).toInt()}g P • ${recipe.calories * servings} kcal)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Row {
                            TextButton(onClick = { if (servings > 1) servings-- }) { Text("-1") }
                            TextButton(onClick = { if (servings < 4) servings++ }) { Text("+1") }
                        }
                    }
                }

                // Built-in Cooking Timer
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Timer, contentDescription = null, tint = AmberEnergy)
                                Spacer(Modifier.width(8.dp))
                                val mins = cookTimerSec / 60
                                val secs = cookTimerSec % 60
                                Text("%02d:%02d".format(mins, secs), style = MaterialTheme.typography.titleMedium)
                            }
                            Button(onClick = { timerRunning = !timerRunning }) {
                                Icon(if (timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text(if (timerRunning) "Pause" else "Cook Timer")
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(onClick = onWatchVideo, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Watch Recipe Preparation Video")
                    }
                }

                // Ingredient Checklist
                item {
                    Text("Ingredient Checklist (${servings}x)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
                items(recipe.ingredients.size) { idx ->
                    val checked = idx in checkedIngredients
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) checkedIngredients.remove(idx) else checkedIngredients.add(idx)
                            }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (checked) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(recipe.ingredients[idx], style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Step-by-Step Instructions
                item {
                    Text("Step-by-Step Guide", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
                items(recipe.steps.size) { idx ->
                    val done = idx in completedSteps
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (done) completedSteps.remove(idx) else completedSteps.add(idx)
                            }
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                if (done) Icons.Rounded.CheckBox else Icons.Rounded.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Step ${idx + 1}: ${recipe.steps[idx]}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                item {
                    Surface(shape = RoundedCornerShape(12.dp), color = AmberEnergy.copy(alpha = 0.14f)) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = AmberEnergy, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(recipe.safetyNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onLogMeal(servings)
                onDismiss()
            }) {
                Text("Log Cooked Meal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
