package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Blender
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.DailyLog
import com.example.data.model.FoodCatalogItem
import com.example.data.model.MealEstimate
import com.example.data.model.MealLog
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.theme.AiEstimateBadge
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.MacroDonutChart
import com.example.ui.theme.ProgressRingCanvas
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.WellnessDisclaimerBanner

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    profile: UserProfile,
    todayLog: DailyLog?,
    meals: List<MealLog>,
    todayKey: String,
    mealEstimateState: UiState<MealEstimate>?,
    onLogFoodCatalog: (FoodCatalogItem, String) -> Unit,
    onLogMeal: (String, String, Int, Double, Double, Double, Double, String, Boolean) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onEstimateText: (String) -> Unit,
    onEstimatePhoto: (Bitmap) -> Unit,
    onClearEstimate: () -> Unit,
    onAddWater: (Int) -> Unit,
    onOpenProteinKitchen: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daily Log", "Protein & Fuel", "Food DB")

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
            0 -> DailyNutritionTab(
                profile = profile,
                todayLog = todayLog,
                meals = meals,
                todayKey = todayKey,
                mealEstimateState = mealEstimateState,
                onLogMeal = onLogMeal,
                onDeleteMeal = onDeleteMeal,
                onEstimateText = onEstimateText,
                onEstimatePhoto = onEstimatePhoto,
                onClearEstimate = onClearEstimate,
                onAddWater = onAddWater,
                onOpenProteinKitchen = onOpenProteinKitchen
            )
            1 -> ProteinMakerAndFuelTab(
                profile = profile,
                todayMeals = meals.filter { it.dateKey == todayKey },
                onLogMeal = onLogMeal,
                onOpenProteinKitchen = onOpenProteinKitchen
            )
            2 -> FoodDatabaseTab(
                onLogFoodCatalog = onLogFoodCatalog
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DailyNutritionTab(
    profile: UserProfile,
    todayLog: DailyLog?,
    meals: List<MealLog>,
    todayKey: String,
    mealEstimateState: UiState<MealEstimate>?,
    onLogMeal: (String, String, Int, Double, Double, Double, Double, String, Boolean) -> Unit,
    onDeleteMeal: (String) -> Unit,
    onEstimateText: (String) -> Unit,
    onEstimatePhoto: (Bitmap) -> Unit,
    onClearEstimate: () -> Unit,
    onAddWater: (Int) -> Unit,
    onOpenProteinKitchen: () -> Unit
) {
    val context = LocalContext.current
    val todayMeals = remember(meals, todayKey) { meals.filter { it.dateKey == todayKey } }
    val totalCals = todayMeals.sumOf { it.calories }.toInt()
    val totalProtein = todayMeals.sumOf { it.proteinG }.toFloat()
    val totalCarbs = todayMeals.sumOf { it.carbsG }.toFloat()
    val totalFat = todayMeals.sumOf { it.fatG }.toFloat()
    val totalFiber = todayMeals.sumOf { it.fiberG }.toFloat()

    var selectedMealSlot by remember { mutableStateOf("lunch") }
    var aiFoodQuery by remember { mutableStateOf("") }
    var showManualDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val src = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }
                val scaled = scaleBitmapIfNeeded(bitmap, 1024)
                onEstimatePhoto(scaled)
            } catch (_: Exception) {
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Macro Summary Card
        item {
            GlassCard(accentBorder = true) {
                SectionHeader(
                    title = "Today's Nutrition",
                    subtitle = "$totalCals / ${profile.dailyCalorieTarget} kcal estimated",
                    actionLabel = "Manual +",
                    actionTag = "nutrition_manual_add_btn",
                    onActionClick = { showManualDialog = true }
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MacroDonutChart(proteinG = totalProtein, carbsG = totalCarbs, fatG = totalFat)
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        MacroBar("Protein", totalProtein.toInt(), profile.dailyProteinTargetG.toInt(), MaterialTheme.colorScheme.primary)
                        MacroBar("Carbs", totalCarbs.toInt(), 250, CyberCyan)
                        MacroBar("Fat", totalFat.toInt(), 75, AmberEnergy)
                        Text(
                            text = "Fiber: ${totalFiber.toInt()}g • Water: ${todayLog?.waterMl ?: 0}ml",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { onAddWater(250) }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+250ml Water")
                    }
                    FilledTonalButton(onClick = onOpenProteinKitchen, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.SoupKitchen, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Protein Kitchen")
                    }
                }
            }
        }

        // AI Food Estimator (Text + Zero-Permission Photo Picker)
        item {
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(8.dp))
                    Text("AI Food & Photo Estimator", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Describe any Indian or global meal, or pick a meal photo to get approximate macro estimates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("breakfast", "lunch", "dinner", "snack", "shake").forEach { slot ->
                        FilterChip(
                            selected = selectedMealSlot == slot,
                            onClick = { selectedMealSlot = slot },
                            label = { Text(slot.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = aiFoodQuery,
                    onValueChange = { aiFoodQuery = it },
                    label = { Text("e.g., 2 masala dosa with sambar and 2 boiled eggs") },
                    modifier = Modifier.fillMaxWidth().testTag("ai_food_query_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onEstimateText(aiFoodQuery) },
                        enabled = aiFoodQuery.isNotBlank() && mealEstimateState !is UiState.Loading,
                        modifier = Modifier.weight(1f).testTag("ai_estimate_food_btn")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Estimate Meal")
                    }
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = mealEstimateState !is UiState.Loading,
                        modifier = Modifier.testTag("ai_photo_food_btn")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Pick food photo", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Photo")
                    }
                }

                when (mealEstimateState) {
                    is UiState.Loading -> {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                            Text("Estimating macros with Gemini...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is UiState.Error -> {
                        Spacer(Modifier.height(8.dp))
                        Text(mealEstimateState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    is UiState.Success -> {
                        val est = mealEstimateState.data
                        Spacer(Modifier.height(12.dp))
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(est.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    AiEstimateBadge("Approximate AI Estimate")
                                }
                                Text("${est.servingDesc} • ${est.calories} kcal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text("P: ${est.proteinG.toInt()}g • C: ${est.carbsG.toInt()}g • F: ${est.fatG.toInt()}g • Fiber: ${est.fiberG.toInt()}g", style = MaterialTheme.typography.bodySmall)
                                Text(est.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = onClearEstimate, modifier = Modifier.weight(1f)) { Text("Dismiss") }
                                    Button(
                                        onClick = {
                                            onLogMeal(
                                                est.name,
                                                selectedMealSlot,
                                                est.calories,
                                                est.proteinG,
                                                est.carbsG,
                                                est.fatG,
                                                est.fiberG,
                                                est.servingDesc,
                                                true
                                            )
                                            onClearEstimate()
                                            aiFoodQuery = ""
                                        },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Log Meal") }
                                }
                            }
                        }
                    }
                    null -> Unit
                }
            }
        }

        // Logged Meals Today & History
        item {
            SectionHeader(title = "Meal History", subtitle = "${meals.size} total logged entries")
        }
        if (meals.isEmpty()) {
            item {
                GlassCard {
                    Text(
                        "No meals logged yet. Use the AI Estimator, Manual Log, or Indian & Global Food DB tab to track your nutrition.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(meals, key = { it.id }) { meal ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(meal.name, style = MaterialTheme.typography.titleSmall)
                                if (meal.aiEstimated) AiEstimateBadge()
                            }
                            Text(
                                "${meal.mealType.uppercase()} • ${meal.calories} kcal • P:${meal.proteinG.toInt()}g C:${meal.carbsG.toInt()}g F:${meal.fatG.toInt()}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("${meal.servingDesc} • ${meal.dateKey}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { onDeleteMeal(meal.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete meal")
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        var name by remember { mutableStateOf("") }
        var calText by remember { mutableStateOf("350") }
        var protText by remember { mutableStateOf("22") }
        var carbText by remember { mutableStateOf("40") }
        var fatText by remember { mutableStateOf("10") }
        var slot by remember { mutableStateOf(selectedMealSlot) }

        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Manual Meal Entry") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Food Name") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = calText, onValueChange = { calText = it }, label = { Text("kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = protText, onValueChange = { protText = it }, label = { Text("Protein g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = carbText, onValueChange = { carbText = it }, label = { Text("Carbs g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                        OutlinedTextField(value = fatText, onValueChange = { fatText = it }, label = { Text("Fat g") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f), singleLine = true)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("breakfast", "lunch", "dinner", "snack", "shake").forEach { s ->
                            FilterChip(selected = slot == s, onClick = { slot = s }, label = { Text(s) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onLogMeal(
                        name.ifBlank { "Custom Meal" },
                        slot,
                        calText.toIntOrNull()?.coerceIn(0, 5000) ?: 300,
                        protText.toDoubleOrNull()?.coerceIn(0.0, 400.0) ?: 15.0,
                        carbText.toDoubleOrNull()?.coerceIn(0.0, 600.0) ?: 30.0,
                        fatText.toDoubleOrNull()?.coerceIn(0.0, 300.0) ?: 10.0,
                        4.0,
                        "1 serving",
                        false
                    )
                    showManualDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showManualDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProteinMakerAndFuelTab(
    profile: UserProfile,
    todayMeals: List<MealLog>,
    onLogMeal: (String, String, Int, Double, Double, Double, Double, String, Boolean) -> Unit,
    onOpenProteinKitchen: () -> Unit
) {
    var fuelTab by remember { mutableIntStateOf(0) } // 0 = Pre, 1 = Post
    var timeWindow by remember { mutableStateOf("60 min") }
    var setting by remember { mutableStateOf("Gym") }
    var dietFilter by remember { mutableStateOf(profile.dietPreference) }

    val selectedShakeIds = remember { mutableStateListOf("sh_milk", "sh_banana", "sh_whey", "sh_pb") }
    val activeIngredients = FitSphereCatalog.shakeIngredients.filter { it.id in selectedShakeIds }
    val shakeCalories = activeIngredients.sumOf { it.calories }
    val shakeProtein = activeIngredients.sumOf { it.proteinG }
    val shakeCarbs = activeIngredients.sumOf { it.carbsG }
    val shakeFat = activeIngredients.sumOf { it.fatG }

    val proteinConsumed = todayMeals.sumOf { it.proteinG }.toInt()
    val proteinTarget = profile.dailyProteinTargetG.toInt().coerceAtLeast(40)
    val remaining = (proteinTarget - proteinConsumed).coerceAtLeast(0)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Protein & Fuel Dashboard Header
        item {
            GlassCard(accentBorder = true) {
                SectionHeader(
                    title = "AI Protein Maker & Fuel",
                    subtitle = "Personal Protein Target Estimator & Pre/Post Fueling",
                    actionLabel = "Kitchen",
                    onActionClick = onOpenProteinKitchen
                )
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    ProgressRingCanvas(
                        progress = proteinConsumed.toFloat() / proteinTarget.toFloat(),
                        ringColor = MaterialTheme.colorScheme.primary,
                        size = 96.dp,
                        centerLabel = "${proteinConsumed}g",
                        centerSubLabel = "of ${proteinTarget}g"
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Daily Target: ~${proteinTarget - 10}–${proteinTarget + 10}g", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Remaining today: ${remaining}g protein", style = MaterialTheme.typography.bodyMedium)
                        Text("Suggested split: 4 meals × ~${proteinTarget / 4}g", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                WellnessDisclaimerBanner(
                    text = "Educational estimate based on body weight (${profile.weightKg.toInt()}kg) and goal. Not medical advice—if you have kidney disease or dietary restrictions, consult a qualified healthcare professional."
                )
            }
        }

        // Pre-Workout vs Post-Workout Interactive Fuel Planner
        item {
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = fuelTab == 0,
                        onClick = { fuelTab = 0 },
                        label = { Text("Pre-Workout Fuel") },
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = fuelTab == 1,
                        onClick = { fuelTab = 1 },
                        label = { Text("Post-Workout Builder") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))

                if (fuelTab == 0) {
                    Text("Time Before Workout", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("30 min", "60 min", "2 hours").forEach { w ->
                            FilterChip(selected = timeWindow == w, onClick = { timeWindow = w }, label = { Text(w) })
                        }
                    }
                    Text("Workout Setting", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Home", "Gym", "Outdoor").forEach { s ->
                            FilterChip(selected = setting == s, onClick = { setting = s }, label = { Text(s) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val preIdeas = when (timeWindow) {
                        "30 min" -> listOf(
                            Triple("1 Ripe Banana + Water", "Fast carbs + gentle hydration (105 kcal, 1g P)", 105 to 1.0),
                            Triple("3 Dates + Black Coffee/Water", "Quick natural glucose boost (70 kcal, 1g P)", 70 to 1.0)
                        )
                        "60 min" -> listOf(
                            Triple("Peanut Butter Banana Toast", "Balanced carbs + light fat/protein (340 kcal, 12g P)", 340 to 12.0),
                            Triple("Greek Yogurt & Fruit Cup", "Digestible protein + carbs (180 kcal, 15g P)", 180 to 15.0)
                        )
                        else -> listOf(
                            Triple("Rolled Oats, Milk & Berries", "Sustained slow-release energy (390 kcal, 15g P)", 390 to 15.0),
                            Triple("Moong Dal Chilla (2 pcs) + Curd", "Indian complex carbs + protein (320 kcal, 17g P)", 320 to 17.0)
                        )
                    }
                    Text("Recommended Before $setting Session ($timeWindow):", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    preIdeas.forEach { (title, desc, macros) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall)
                                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilledTonalButton(onClick = {
                                onLogMeal(title, "snack", macros.first, macros.second, 38.0, 6.0, 3.0, "Pre-workout fuel", false)
                            }) { Text("+ Log") }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Hydration tip: Sip 300–450ml water 30 minutes prior.", style = MaterialTheme.typography.labelSmall, color = CyberCyan)
                } else {
                    Text("Filter Dietary Preference", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("non_veg" to "Non-Veg", "vegetarian" to "Veg", "vegan" to "Vegan").forEach { (k, l) ->
                            FilterChip(selected = dietFilter == k, onClick = { dietFilter = k }, label = { Text(l) })
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val postMeals = when (dietFilter) {
                        "vegan" -> listOf(
                            listOf("Dal Tadka with Steamed Rice", "Complete plant amino acid recovery meal", "415", "16", "72", "6"),
                            listOf("Spiced Soya Chunks & Roti", "High-protein vegan recovery bowl", "380", "32", "48", "5")
                        )
                        "vegetarian" -> listOf(
                            listOf("Paneer Bhurji with 2 Roti", "Slow + fast dairy protein & whole grains", "510", "29", "48", "22"),
                            listOf("Milk, Banana & Greek Yogurt Bowl", "Quick recovery carbs + casein/whey", "320", "19", "44", "7")
                        )
                        else -> listOf(
                            listOf("Grilled Chicken & Jeera Rice", "Lean protein + glycogen replenishment", "480", "44", "52", "8"),
                            listOf("3 Eggs with Whole-Wheat Toast", "Bioavailable protein + complex carbs", "410", "25", "32", "19")
                        )
                    }
                    postMeals.forEach { m ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m[0], style = MaterialTheme.typography.titleSmall)
                                Text("${m[1]} (${m[2]} kcal • ${m[3]}g protein)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilledTonalButton(onClick = {
                                onLogMeal(m[0], "lunch", m[2].toInt(), m[3].toDouble(), m[4].toDouble(), m[5].toDouble(), 5.0, "Post-workout recovery", false)
                            }) { Text("+ Log") }
                        }
                    }
                }
            }
        }

        // Smart Protein Shake Creator
        item {
            GlassCard(accentBorder = true) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.img_protein_shake),
                        contentDescription = "Protein Shake Builder",
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Smart Protein Shake Creator", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "${shakeProtein.toInt()}g Protein • $shakeCalories kcal • C:${shakeCarbs.toInt()}g • F:${shakeFat.toInt()}g",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Select Ingredients", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FitSphereCatalog.shakeIngredients.forEach { ing ->
                        val active = ing.id in selectedShakeIds
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active) selectedShakeIds.remove(ing.id)
                                else selectedShakeIds.add(ing.id)
                            },
                            label = { Text(ing.name.substringBefore(" (")) },
                            leadingIcon = if (active) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
                if (activeIngredients.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("Recipe & Quantities:", style = MaterialTheme.typography.titleSmall)
                    activeIngredients.forEach { ing ->
                        Text("• ${ing.quantityLabel} ${ing.name} (Swap: ${ing.substitution})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Prep: Pour liquid first, add soft fruit/nut butter & protein powder, blend 30s until smooth.", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onLogMeal(
                                "Custom FitSphere Protein Shake",
                                "shake",
                                shakeCalories,
                                shakeProtein,
                                shakeCarbs,
                                shakeFat,
                                4.0,
                                "${activeIngredients.size} ingredients",
                                false
                            )
                        },
                        modifier = Modifier.fillMaxWidth().testTag("log_custom_shake_btn")
                    ) {
                        Icon(Icons.Rounded.Blender, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Log Custom Shake (+${shakeProtein.toInt()}g Protein)")
                    }
                }
            }
        }

        // Pre vs Post Comparison Educational Card
        item {
            GlassCard {
                Text("Pre-Workout vs Post-Workout Comparison", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Before Workout", style = MaterialTheme.typography.titleSmall, color = AmberEnergy)
                            Spacer(Modifier.height(4.dp))
                            Text("• Fuel with digestible carbs\n• Light protein optional\n• Adjust timing to comfort\n• Pre-hydrate with water", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("After Workout", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(4.dp))
                            Text("• Support recovery with protein\n• Replenish carbs as needed\n• Rehydrate electrolytes/water\n• Prioritize whole balanced meals", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoodDatabaseTab(
    onLogFoodCatalog: (FoodCatalogItem, String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterVegOnly by remember { mutableStateOf(false) }
    var filterIndianOnly by remember { mutableStateOf(false) }
    var selectedSlot by remember { mutableStateOf("lunch") }

    val filtered = remember(searchQuery, filterVegOnly, filterIndianOnly) {
        FitSphereCatalog.foodDatabase.filter { item ->
            (searchQuery.isBlank() || item.name.contains(searchQuery, ignoreCase = true) || item.category.contains(searchQuery, ignoreCase = true)) &&
                (!filterVegOnly || item.vegetarian) &&
                (!filterIndianOnly || item.cuisine == "Indian" || item.cuisine == "Both")
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                label = { Text("Search dosa, idli, dal, roti, paneer, eggs, chicken...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("food_db_search_input")
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = filterVegOnly, onClick = { filterVegOnly = !filterVegOnly }, label = { Text("Vegetarian Only") })
                FilterChip(selected = filterIndianOnly, onClick = { filterIndianOnly = !filterIndianOnly }, label = { Text("Indian Foods") })
                listOf("breakfast", "lunch", "dinner", "snack").forEach { s ->
                    FilterChip(selected = selectedSlot == s, onClick = { selectedSlot = s }, label = { Text(s) })
                }
            }
        }

        items(filtered, key = { it.id }) { food ->
            GlassCard {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(food.name, style = MaterialTheme.typography.titleSmall)
                        Text("${food.servingDesc} • ${food.cuisine}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${food.calories} kcal • P:${food.proteinG}g • C:${food.carbsG}g • F:${food.fatG}g • Fiber:${food.fiberG}g",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    FilledTonalButton(onClick = { onLogFoodCatalog(food, selectedSlot) }) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text("Log")
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBar(label: String, current: Int, target: Int, color: androidx.compose.ui.graphics.Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text("${current}g / ${target}g", style = MaterialTheme.typography.labelSmall, color = color)
        }
        LinearProgressIndicator(
            progress = { (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
        )
    }
}

private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= maxDim && h <= maxDim) return bitmap
    val ratio = maxDim.toFloat() / maxOf(w, h).toFloat()
    return Bitmap.createScaledBitmap(bitmap, (w * ratio).toInt(), (h * ratio).toInt(), true)
}
