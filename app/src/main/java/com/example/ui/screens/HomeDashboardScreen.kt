package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SoupKitchen
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.DailyLog
import com.example.data.model.HabitItem
import com.example.data.model.MealLog
import com.example.data.model.QuestChallenge
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutProgram
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.ProgressRingCanvas
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.StatPill
import com.example.ui.theme.VioletQuest

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeDashboardScreen(
    profile: UserProfile,
    todayLog: DailyLog?,
    workouts: List<WorkoutLog>,
    todayMeals: List<MealLog>,
    habits: List<HabitItem>,
    quests: List<QuestChallenge>,
    todayKey: String,
    onStartWorkout: (WorkoutProgram) -> Unit,
    onWatchWorkoutVideo: (WorkoutProgram) -> Unit,
    onQuickAskCoach: (String) -> Unit,
    onAnswerAllFeaturedCoach: (List<String>) -> Unit,
    onAddWater: (Int) -> Unit,
    onAddSteps: (Int) -> Unit,
    onToggleHabit: (HabitItem) -> Unit,
    onNavigateToSection: (String) -> Unit
) {
    val readiness = (todayLog?.readinessScore ?: 80L).toInt().coerceIn(0, 100)
    val readinessLabel = todayLog?.readinessLabel ?: "Ready to Train"
    val waterMl = todayLog?.waterMl ?: 0L
    val waterTarget = profile.dailyWaterTargetMl.coerceAtLeast(1500L)
    val stepsCount = todayLog?.stepsCount ?: 0L
    val stepsTarget = 8000L

    val caloriesToday = todayMeals.sumOf { it.calories }
    val proteinToday = todayMeals.sumOf { it.proteinG }
    val workoutsToday = workouts.count { it.dateKey == todayKey }
    val completedHabitIds = todayLog?.completedHabits.orEmpty().toSet()

    val recommendedProgram = remember(profile.fitnessGoal, profile.equipment, profile.activityLevel, readiness) {
        rememberRecommendedProgram(profile, readiness)
    }

    val featuredQuestions = remember(profile.fitnessGoal) {
        listOf(
            "What is the best workout split today for ${formatGoalLabel(profile.fitnessGoal)}?",
            "How much protein and water should I target around my training?",
            "How can I fix my squat and push-up posture?",
            "Quick 10-minute high-protein meal ideas for tonight"
        )
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Greeting & Adaptive Today Focus
            item {
                HomeHeroBannerCard(
                    profile = profile,
                    workoutsToday = workoutsToday,
                    readiness = readiness,
                    onOpenBlueprint = { onNavigateToSection("blueprint") }
                )
            }

            // Recommended Workout Card
            item {
                SectionHeader(
                    title = "Today's Recommended Session",
                    subtitle = "Matched to your readiness ($readiness%) & equipment",
                    actionLabel = "All Workouts",
                    actionTag = "home_all_workouts_btn",
                    onActionClick = { onNavigateToSection("workouts") }
                )
                Spacer(Modifier.height(10.dp))
                RecommendedSessionCard(
                    program = recommendedProgram,
                    onStart = { onStartWorkout(recommendedProgram) },
                    onWatchVideo = { onWatchWorkoutVideo(recommendedProgram) }
                )
            }

            // Instant AI Answers & Video Hub (no text input bar)
            item {
                GlassCard(accentBorder = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = "AI Coach",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    "Instant AI Answers & Video Hub",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "Tap a topic for live coaching or launch realistic form demos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onAnswerAllFeaturedCoach(featuredQuestions) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_answer_all_questions_btn")
                        ) {
                            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Answer All Qs Fast", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        FilledTonalButton(
                            onClick = { onNavigateToSection("videos") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_open_videos_hub_btn")
                        ) {
                            Icon(Icons.Rounded.VideoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Learn & Watch", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(featuredQuestions) { question ->
                            FilterChip(
                                selected = false,
                                onClick = { onQuickAskCoach(question) },
                                label = {
                                    Text(
                                        question,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            )
                        }
                    }
                }
            }

            // Readiness & Nutrition Rings
            item {
                SectionHeader(
                    title = "Energy & Fuel Pulse",
                    subtitle = "Tap a ring to inspect recovery or log meals"
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_readiness_card"),
                        onClick = { onNavigateToSection("recovery") }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ProgressRingCanvas(
                                progress = readiness / 100f,
                                ringColor = CyberCyan,
                                size = 86.dp,
                                centerLabel = "$readiness%",
                                centerSubLabel = "Ready"
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Readiness",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                readinessLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = CyberCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val proteinTarget = profile.dailyProteinTargetG.coerceAtLeast(1L)
                    val proteinPct = (proteinToday / proteinTarget.toDouble()).toFloat().coerceIn(0f, 1f)
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_fuel_card"),
                        onClick = { onNavigateToSection("nutrition") }
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ProgressRingCanvas(
                                progress = proteinPct,
                                ringColor = AmberEnergy,
                                size = 86.dp,
                                centerLabel = "${proteinToday.toInt()}g",
                                centerSubLabel = "/${proteinTarget}g"
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "Protein & Fuel",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "$caloriesToday / ${profile.dailyCalorieTarget} kcal",
                                style = MaterialTheme.typography.bodySmall,
                                color = AmberEnergy,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Hydration & Steps Quick Tracker
            item {
                GlassCard {
                    Text(
                        "Hydration & Daily Movement",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))

                    // Water progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.WaterDrop,
                                contentDescription = "Water intake",
                                tint = CyberCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Water", style = MaterialTheme.typography.labelLarge)
                        }
                        Text(
                            "$waterMl / $waterTarget ml",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyberCyan
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (waterMl.toFloat() / waterTarget.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = CyberCyan
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onAddWater(250) },
                            modifier = Modifier.testTag("home_add_water_250")
                        ) {
                            Text("+250 ml")
                        }
                        OutlinedButton(
                            onClick = { onAddWater(500) },
                            modifier = Modifier.testTag("home_add_water_500")
                        ) {
                            Text("+500 ml")
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Steps progress
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.DirectionsWalk,
                                contentDescription = "Daily steps",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Steps", style = MaterialTheme.typography.labelLarge)
                        }
                        Text(
                            "$stepsCount / $stepsTarget",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (stepsCount.toFloat() / stepsTarget.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { onAddSteps(1000) },
                        modifier = Modifier.testTag("home_add_steps_1000")
                    ) {
                        Text("+1,000 Steps")
                    }
                }
            }

            // Daily Habits Checklist
            item {
                SectionHeader(
                    title = "Daily Habits",
                    subtitle = "${completedHabitIds.size} of ${habits.size} completed today",
                    actionLabel = "Manage",
                    actionTag = "home_manage_habits_btn",
                    onActionClick = { onNavigateToSection("progress") }
                )
                Spacer(Modifier.height(10.dp))
                GlassCard {
                    if (habits.isEmpty()) {
                        Text(
                            "No custom habits yet. Add daily hydration, sleep, or mobility anchors in Progress.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            habits.take(5).forEach { habit ->
                                val done = habit.id in completedHabitIds
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (done) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { onToggleHabit(habit) }
                                        .testTag("home_habit_${habit.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                            contentDescription = if (done) "Completed" else "Mark complete",
                                            tint = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                habit.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                habit.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surface
                                        ) {
                                            Text(
                                                "+${habit.xpReward} XP",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AmberEnergy,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Active Quests Preview
            if (quests.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Active Fitness Quests",
                        subtitle = "Earn XP and climb the FitSphere Arena",
                        actionLabel = "Arena",
                        actionTag = "home_open_quest_btn",
                        onActionClick = { onNavigateToSection("quest") }
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        quests.take(2).forEach { quest ->
                            GlassCard(onClick = { onNavigateToSection("quest") }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            Icons.Rounded.EmojiEvents,
                                            contentDescription = "Quest",
                                            tint = VioletQuest,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            quest.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        "+${quest.xpReward} XP",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = VioletQuest
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    quest.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(8.dp))
                                val ratio = (quest.current.toFloat() / quest.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = VioletQuest
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    "${quest.current} / ${quest.target} • ${quest.badgeName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Ecosystem Quick Links
            item {
                SectionHeader(
                    title = "Explore FitSphere AI",
                    subtitle = "Jump directly into any training or nutrition lab"
                )
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    EcosystemShortcutTile(
                        title = "AI Video Studio",
                        subtitle = "Generate AI human demos",
                        icon = Icons.Rounded.MovieCreation,
                        tint = CyberCyan,
                        testTag = "home_tile_ai_video_studio",
                        modifier = Modifier.fillMaxWidth(0.48f),
                        onClick = { onNavigateToSection("ai_video_studio") }
                    )
                    EcosystemShortcutTile(
                        title = "Protein Kitchen",
                        subtitle = "High-protein recipes & chat",
                        icon = Icons.Rounded.SoupKitchen,
                        tint = AmberEnergy,
                        testTag = "home_tile_kitchen",
                        modifier = Modifier.fillMaxWidth(0.48f),
                        onClick = { onNavigateToSection("kitchen") }
                    )
                    EcosystemShortcutTile(
                        title = "AI Coach",
                        subtitle = "Form Q&A & weekly plan",
                        icon = Icons.Rounded.AutoAwesome,
                        tint = MaterialTheme.colorScheme.primary,
                        testTag = "home_tile_coach",
                        modifier = Modifier.fillMaxWidth(0.48f),
                        onClick = { onNavigateToSection("coach") }
                    )
                    EcosystemShortcutTile(
                        title = "Recovery Hub",
                        subtitle = "Sleep & readiness check-in",
                        icon = Icons.Rounded.SelfImprovement,
                        tint = EmeraldPulse,
                        testTag = "home_tile_recovery",
                        modifier = Modifier.fillMaxWidth(0.48f),
                        onClick = { onNavigateToSection("recovery") }
                    )
                    EcosystemShortcutTile(
                        title = "Progress Lab",
                        subtitle = "PRs, trends & AI insights",
                        icon = Icons.Rounded.Insights,
                        tint = VioletQuest,
                        testTag = "home_tile_progress",
                        modifier = Modifier.fillMaxWidth(0.48f),
                        onClick = { onNavigateToSection("progress") }
                    )
                    EcosystemShortcutTile(
                        title = "FitSphere Store",
                        subtitle = "Meals, whey & gear",
                        icon = Icons.Rounded.Storefront,
                        tint = CyberCyan,
                        testTag = "home_tile_store",
                        modifier = Modifier.fillMaxWidth(0.48f),
                        onClick = { onNavigateToSection("store") }
                    )
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun HomeHeroBannerCard(
    profile: UserProfile,
    workoutsToday: Int,
    readiness: Int,
    onOpenBlueprint: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_coach),
                contentDescription = "FitSphere AI Training Hero",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.35f),
                                Color.Black.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .align(Alignment.BottomStart)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "Goal: ${formatGoalLabel(profile.fitnessGoal)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Welcome back, ${profile.displayName}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Readiness $readiness% • $workoutsToday session(s) logged today",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = "Streak",
                        value = "${profile.streakDays}d",
                        tint = AmberEnergy,
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        icon = Icons.Rounded.FitnessCenter,
                        label = "Level",
                        value = "Lvl ${profile.level}",
                        tint = CyberCyan,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(
                        onClick = onOpenBlueprint,
                        modifier = Modifier.testTag("home_blueprint_btn")
                    ) {
                        Text("Blueprint")
                    }
                }
            }
        }
    }
}

@Composable
private fun RecommendedSessionCard(
    program: WorkoutProgram,
    onStart: () -> Unit,
    onWatchVideo: () -> Unit
) {
    GlassCard(accentBorder = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = resolveRecommendedDrawable(program.category)),
                contentDescription = program.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = program.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${program.durationMin} min • ${program.caloriesEst} kcal • ${program.difficulty.replaceFirstChar { it.uppercase() }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Equipment: ${program.equipment}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = program.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onStart,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_start_recommended_btn")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Start Workout")
            }
            OutlinedButton(
                onClick = onWatchVideo,
                modifier = Modifier
                    .weight(1f)
                    .testTag("home_watch_recommended_btn")
            ) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Watch Form")
            }
        }
    }
}

@Composable
private fun EcosystemShortcutTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = tint.copy(alpha = 0.16f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
                    }
                }
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@DrawableRes
private fun resolveRecommendedDrawable(category: String): Int = when (category.lowercase()) {
    "yoga", "stretching", "mobility" -> R.drawable.img_recovery_zen
    "home", "bodyweight" -> R.drawable.img_video_trainer_mat
    "cardio", "hiit" -> R.drawable.img_video_trainer_squat
    else -> R.drawable.img_workout_strength
}

private fun rememberRecommendedProgram(profile: UserProfile, readiness: Int): WorkoutProgram {
    val all = FitSphereCatalog.workoutPrograms
    if (readiness < 55) {
        return all.firstOrNull { it.category in listOf("yoga", "mobility", "stretching") } ?: all.first()
    }
    val hasGym = profile.equipment.any { "gym" in it.lowercase() || "barbell" in it.lowercase() }
    val hasDumbbells = profile.equipment.any { "dumbbell" in it.lowercase() }
    return when {
        profile.fitnessGoal == "endurance" ->
            all.firstOrNull { it.category in listOf("cardio", "hiit") } ?: all.first()
        profile.fitnessGoal == "lose_fat" ->
            all.firstOrNull { it.category == "hiit" } ?: all.firstOrNull { it.category == "home" } ?: all.first()
        hasGym ->
            all.firstOrNull { it.category in listOf("gym", "strength") } ?: all.first()
        hasDumbbells ->
            all.firstOrNull { it.category == "dumbbell" } ?: all.first()
        else ->
            all.firstOrNull { it.category in listOf("home", "bodyweight") } ?: all.first()
    }
}
