package com.example.ui.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.FitSphereAiRepository
import com.example.data.catalog.FitSphereCatalog
import com.example.data.model.AiGeneratedVideoRecord
import com.example.data.model.AiVideoCustomization
import com.example.data.model.AiVideoGenerationStage
import com.example.data.model.AiVideoGenerationState
import com.example.data.model.AiVideoSubjectType
import com.example.data.model.ArenaProfile
import com.example.data.model.ChatMessage
import com.example.data.model.DailyLog
import com.example.data.model.ExerciseItem
import com.example.data.model.FoodCatalogItem
import com.example.data.model.GeneratedRecipe
import com.example.data.model.GeneratedRoutine
import com.example.data.model.HabitItem
import com.example.data.model.MealEstimate
import com.example.data.model.MealLog
import com.example.data.model.PersonalRecord
import com.example.data.model.ProteinRecipe
import com.example.data.model.QuestChallenge
import com.example.data.model.SavedRecipe
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutProgram
import com.example.data.repository.FitSphereRepository
import com.example.data.video.VeoVideoGenerationService
import com.google.firebase.firestore.FirebaseFirestoreException
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class ActiveWorkoutTimerState(
    val program: WorkoutProgram? = null,
    val exerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val isResting: Boolean = false,
    val secondsRemaining: Int = 0,
    val isRunning: Boolean = false,
    val finished: Boolean = false
)

data class FitSphereUiFeedback(
    val message: String? = null,
    val isError: Boolean = false
)

class FitSphereViewModel(
    private val repository: FitSphereRepository,
    private val aiRepository: FitSphereAiRepository,
    val currentUserId: String,
    private val veoService: VeoVideoGenerationService = VeoVideoGenerationService()
) : ViewModel() {

    private val _feedback = MutableStateFlow(FitSphereUiFeedback())
    val feedback: StateFlow<FitSphereUiFeedback> = _feedback.asStateFlow()

    val todayKey: String get() = repository.todayDateKey()

    private fun <T> Flow<T>.toUiStateFlow(tagLabel: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tagLabel", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $tagLabel"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId).toUiStateFlow("profile")

    val workoutsState: StateFlow<UiState<List<WorkoutLog>>> =
        repository.observeWorkouts(currentUserId).toUiStateFlow("workouts")

    val mealsState: StateFlow<UiState<List<MealLog>>> =
        repository.observeMeals(currentUserId).toUiStateFlow("meals")

    val dailyLogsState: StateFlow<UiState<List<DailyLog>>> =
        repository.observeDailyLogs(currentUserId).toUiStateFlow("dailyLogs")

    val habitsState: StateFlow<UiState<List<HabitItem>>> =
        repository.observeHabits(currentUserId).toUiStateFlow("habits")

    val personalRecordsState: StateFlow<UiState<List<PersonalRecord>>> =
        repository.observePersonalRecords(currentUserId).toUiStateFlow("personalRecords")

    val savedRecipesState: StateFlow<UiState<List<SavedRecipe>>> =
        repository.observeSavedRecipes(currentUserId).toUiStateFlow("savedRecipes")

    val arenaLeaderboardState: StateFlow<UiState<List<ArenaProfile>>> =
        repository.observeArenaLeaderboard().toUiStateFlow("arenaLeaderboard")

    // Computed Dynamic Fitness Quests from live Firestore data
    val questsState: StateFlow<List<QuestChallenge>> = combine(
        workoutsState,
        mealsState,
        dailyLogsState,
        userProfileState
    ) { wState, mState, dState, pState ->
        val workouts = (wState as? UiState.Success)?.data.orEmpty()
        val meals = (mState as? UiState.Success)?.data.orEmpty()
        val logs = (dState as? UiState.Success)?.data.orEmpty()
        val profile = (pState as? UiState.Success)?.data
        val today = todayKey
        val todayLog = logs.firstOrNull { it.dateKey == today }
        val todayWater = (todayLog?.waterMl ?: 0L).toInt()
        val todaySteps = (todayLog?.stepsCount ?: 0L).toInt()
        val todayHabitsDone = todayLog?.completedHabits?.size ?: 0
        val todayWorkouts = workouts.count { it.dateKey == today && it.completed }
        val todayProtein = meals.filter { it.dateKey == today }.sumOf { it.proteinG }.toInt()
        val proteinTarget = (profile?.dailyProteinTargetG ?: 120L).toInt()
        val waterTarget = (profile?.dailyWaterTargetMl ?: 2500L).toInt()
        val weeklyWorkouts = workouts.count { it.completed }

        listOf(
            QuestChallenge(
                id = "q_daily_workout",
                title = "Daily Momentum",
                description = "Complete 1 workout session today",
                category = "Workout",
                target = 1,
                current = todayWorkouts.coerceAtMost(1),
                xpReward = 100,
                weekly = false,
                badgeName = "Iron Spark"
            ),
            QuestChallenge(
                id = "q_hydration",
                title = "Hydration Surge",
                description = "Reach ${waterTarget}ml daily hydration",
                category = "Hydration",
                target = waterTarget,
                current = todayWater.coerceAtMost(waterTarget),
                xpReward = 60,
                weekly = false,
                badgeName = "Aqua Pulse"
            ),
            QuestChallenge(
                id = "q_protein",
                title = "Protein Precision",
                description = "Log ${proteinTarget}g protein today",
                category = "Nutrition",
                target = proteinTarget,
                current = todayProtein.coerceAtMost(proteinTarget),
                xpReward = 80,
                weekly = false,
                badgeName = "Macro Master"
            ),
            QuestChallenge(
                id = "q_walking",
                title = "Stride Explorer",
                description = "Log 8,000 steps today",
                category = "Walking",
                target = 8000,
                current = todaySteps.coerceAtMost(8000),
                xpReward = 70,
                weekly = false,
                badgeName = "Trail Blazer"
            ),
            QuestChallenge(
                id = "q_habits",
                title = "Habit Consistency",
                description = "Complete 3 daily wellness habits",
                category = "Habits",
                target = 3,
                current = todayHabitsDone.coerceAtMost(3),
                xpReward = 65,
                weekly = false,
                badgeName = "Ritual Keeper"
            ),
            QuestChallenge(
                id = "q_weekly_5",
                title = "Weekly Warrior",
                description = "Complete 5 total workouts",
                category = "Weekly",
                target = 5,
                current = weeklyWorkouts.coerceAtMost(5),
                xpReward = 250,
                weekly = true,
                badgeName = "Sphere Champion"
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    // --- AI Coach & Cooking Chat State ---
    private val _coachMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_coach",
                fromUser = false,
                text = "Welcome to FitSphere AI Coach. Ask me for personalized workouts, form cues, equipment swaps, or weekly recovery adjustments."
            )
        )
    )
    val coachMessages: StateFlow<List<ChatMessage>> = _coachMessages.asStateFlow()

    private val _coachBusy = MutableStateFlow(false)
    val coachBusy: StateFlow<Boolean> = _coachBusy.asStateFlow()

    private val _cookingChatMessages = MutableStateFlow(
        listOf(
            ChatMessage(
                id = "welcome_cook",
                fromUser = false,
                text = "Welcome to AI Protein Kitchen! Ask how to cook juicy chicken breast, paneer or dal protein meals, low-oil fish, or homemade shakes."
            )
        )
    )
    val cookingChatMessages: StateFlow<List<ChatMessage>> = _cookingChatMessages.asStateFlow()

    private val _cookingChatBusy = MutableStateFlow(false)
    val cookingChatBusy: StateFlow<Boolean> = _cookingChatBusy.asStateFlow()

    private val _videoAssistantMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val videoAssistantMessages: StateFlow<List<ChatMessage>> = _videoAssistantMessages.asStateFlow()

    private val _videoAssistantBusy = MutableStateFlow(false)
    val videoAssistantBusy: StateFlow<Boolean> = _videoAssistantBusy.asStateFlow()

    // --- AI Generation Results ---
    private val _blueprintBusy = MutableStateFlow(false)
    val blueprintBusy: StateFlow<Boolean> = _blueprintBusy.asStateFlow()

    private val _blueprintStreamText = MutableStateFlow<String?>(null)
    val blueprintStreamText: StateFlow<String?> = _blueprintStreamText.asStateFlow()

    private val _weeklyScheduleState = MutableStateFlow<UiState<String>?>(null)
    val weeklyScheduleState: StateFlow<UiState<String>?> = _weeklyScheduleState.asStateFlow()

    private val _generatedRoutineState = MutableStateFlow<UiState<GeneratedRoutine>?>(null)
    val generatedRoutineState: StateFlow<UiState<GeneratedRoutine>?> = _generatedRoutineState.asStateFlow()

    private val _mealEstimateState = MutableStateFlow<UiState<MealEstimate>?>(null)
    val mealEstimateState: StateFlow<UiState<MealEstimate>?> = _mealEstimateState.asStateFlow()

    private val _generatedRecipeState = MutableStateFlow<UiState<GeneratedRecipe>?>(null)
    val generatedRecipeState: StateFlow<UiState<GeneratedRecipe>?> = _generatedRecipeState.asStateFlow()

    private val _progressInsightState = MutableStateFlow<UiState<String>?>(null)
    val progressInsightState: StateFlow<UiState<String>?> = _progressInsightState.asStateFlow()

    private val _aiVideoGenState = MutableStateFlow(AiVideoGenerationState())
    val aiVideoGenState: StateFlow<AiVideoGenerationState> = _aiVideoGenState.asStateFlow()

    // --- Active Workout & Rest Timer ---
    private val _workoutTimer = MutableStateFlow(ActiveWorkoutTimerState())
    val workoutTimer: StateFlow<ActiveWorkoutTimerState> = _workoutTimer.asStateFlow()
    private var workoutTimerJob: Job? = null
    private var coachJob: Job? = null
    private var cookingJob: Job? = null
    private var videoAssistantJob: Job? = null
    private var blueprintJob: Job? = null
    private var scheduleJob: Job? = null
    private var insightJob: Job? = null
    private var veoJob: Job? = null

    init {
        viewModelScope.launch {
            repository.seedDefaultHabitsIfEmpty(currentUserId)
        }
        viewModelScope.launch(Dispatchers.IO) {
            aiRepository.warmUp()
        }
    }

    fun clearFeedback() {
        _feedback.value = FitSphereUiFeedback()
    }

    private fun showMessage(msg: String, isError: Boolean = false) {
        _feedback.value = FitSphereUiFeedback(msg, isError)
    }

    // --- Profile, Onboarding & My Blueprint ---

    fun saveOnboardingProfile(
        displayName: String,
        photoUrl: String?,
        fitnessGoal: String,
        ageRange: String,
        activityLevel: String,
        dietPreference: String,
        cuisinePreference: String,
        equipment: List<String>,
        workoutPreferences: List<String>,
        weightKg: Double,
        dailyScheduleNote: String,
        sleepRoutineNote: String,
        sleepTargetHours: Double,
        generateAiBlueprint: Boolean = true
    ) {
        viewModelScope.launch {
            val baseCals = when (fitnessGoal) {
                "build_muscle" -> (weightKg * 34).toLong()
                "lose_fat" -> (weightKg * 26).toLong()
                "endurance" -> (weightKg * 32).toLong()
                else -> (weightKg * 29).toLong()
            }.coerceIn(1400L, 4200L)
            val proteinMult = when (fitnessGoal) {
                "build_muscle" -> 1.8
                "lose_fat" -> 1.7
                "endurance" -> 1.5
                else -> 1.4
            }
            val proteinTarget = (weightKg * proteinMult).toLong().coerceIn(55L, 260L)
            val waterTarget = (weightKg * 38).toLong().coerceIn(1800L, 4500L)

            val existing = (userProfileState.value as? UiState.Success)?.data
            val draft = (existing ?: UserProfile(userId = currentUserId)).copy(
                userId = currentUserId,
                displayName = displayName.ifBlank { "Athlete" },
                photoUrl = photoUrl,
                fitnessGoal = fitnessGoal,
                ageRange = ageRange,
                activityLevel = activityLevel,
                dietPreference = dietPreference,
                cuisinePreference = cuisinePreference,
                equipment = equipment,
                workoutPreferences = workoutPreferences,
                weightKg = weightKg,
                dailyCalorieTarget = baseCals,
                dailyProteinTargetG = proteinTarget,
                dailyWaterTargetMl = waterTarget,
                sleepTargetHours = sleepTargetHours,
                dailyScheduleNote = dailyScheduleNote,
                sleepRoutineNote = sleepRoutineNote,
                onboardingDone = true
            )
            val saveRes = repository.saveUserProfile(draft)
            if (saveRes.isFailure) {
                showMessage(saveRes.exceptionOrNull()?.localizedMessage ?: "Failed to save profile", true)
                return@launch
            }
            showMessage("Profile & targets saved!")
            if (generateAiBlueprint) {
                regenerateBlueprint(draft)
            }
        }
    }

    fun regenerateBlueprint(overrideProfile: UserProfile? = null) {
        val profile = overrideProfile ?: (userProfileState.value as? UiState.Success)?.data ?: return
        blueprintJob?.cancel()
        blueprintJob = viewModelScope.launch {
            _blueprintBusy.value = true
            _blueprintStreamText.value = ""
            var finalText = ""
            try {
                aiRepository.streamBlueprint(profile).collect { partial ->
                    finalText = partial
                    _blueprintStreamText.value = partial
                }
                if (finalText.isNotBlank()) {
                    repository.saveUserProfile(profile.copy(blueprintSummary = finalText, onboardingDone = true))
                    showMessage("My Blueprint updated")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Blueprint stream error", e)
                showMessage(e.localizedMessage ?: "Could not generate blueprint", true)
            } finally {
                _blueprintBusy.value = false
                _blueprintStreamText.value = null
            }
        }
    }

    fun togglePublicArenaProfile(isPublic: Boolean) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        val workoutsCount = (workoutsState.value as? UiState.Success)?.data?.count { it.completed } ?: 0
        viewModelScope.launch {
            val updated = profile.copy(profilePublic = isPublic)
            repository.saveUserProfile(updated)
            repository.syncArenaProfile(
                profile = updated,
                workoutsCount = workoutsCount,
                latestMilestone = "Level ${updated.level} • ${updated.streakDays}d Streak"
            )
            showMessage(if (isPublic) "Profile shared to Social Fitness Arena" else "Profile set to Private")
        }
    }

    private fun grantXp(delta: Long, milestone: String? = null) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        val workoutsCount = (workoutsState.value as? UiState.Success)?.data?.count { it.completed } ?: 0
        val newXp = profile.xp + delta
        val newLevel = (newXp / 500L) + 1L
        viewModelScope.launch {
            repository.awardXp(currentUserId, newXp, newLevel, profile.streakDays.coerceAtLeast(1L))
            if (profile.profilePublic) {
                repository.syncArenaProfile(
                    profile.copy(xp = newXp, level = newLevel),
                    workoutsCount,
                    milestone ?: "Earned +$delta XP"
                )
            }
        }
    }

    // --- Workout & Timer Actions ---

    fun startWorkoutSession(program: WorkoutProgram) {
        if (program.exercises.isEmpty()) return
        workoutTimerJob?.cancel()
        val first = program.exercises.first()
        _workoutTimer.value = ActiveWorkoutTimerState(
            program = program,
            exerciseIndex = 0,
            currentSet = 1,
            isResting = false,
            secondsRemaining = first.durationSec,
            isRunning = true,
            finished = false
        )
        runTimerLoop()
    }

    fun toggleWorkoutTimerPlayPause() {
        val cur = _workoutTimer.value
        if (cur.program == null || cur.finished) return
        val nextRunning = !cur.isRunning
        _workoutTimer.value = cur.copy(isRunning = nextRunning)
        if (nextRunning) runTimerLoop() else workoutTimerJob?.cancel()
    }

    fun adjustTimerSeconds(delta: Int) {
        _workoutTimer.update { state ->
            state.copy(secondsRemaining = (state.secondsRemaining + delta).coerceIn(5, 900))
        }
    }

    fun advanceWorkoutStep() {
        val state = _workoutTimer.value
        val program = state.program ?: return
        val ex = program.exercises.getOrNull(state.exerciseIndex) ?: return

        if (!state.isResting) {
            if (state.currentSet < ex.sets) {
                _workoutTimer.value = state.copy(
                    isResting = true,
                    secondsRemaining = ex.restSec
                )
            } else if (state.exerciseIndex + 1 < program.exercises.size) {
                _workoutTimer.value = state.copy(
                    isResting = true,
                    secondsRemaining = ex.restSec
                )
            } else {
                completeActiveWorkout()
            }
        } else {
            if (state.currentSet < ex.sets) {
                _workoutTimer.value = state.copy(
                    currentSet = state.currentSet + 1,
                    isResting = false,
                    secondsRemaining = ex.durationSec
                )
            } else if (state.exerciseIndex + 1 < program.exercises.size) {
                val nextIdx = state.exerciseIndex + 1
                val nextEx = program.exercises[nextIdx]
                _workoutTimer.value = state.copy(
                    exerciseIndex = nextIdx,
                    currentSet = 1,
                    isResting = false,
                    secondsRemaining = nextEx.durationSec
                )
            } else {
                completeActiveWorkout()
            }
        }
    }

    fun completeActiveWorkout() {
        val program = _workoutTimer.value.program ?: return
        workoutTimerJob?.cancel()
        _workoutTimer.update { it.copy(isRunning = false, finished = true) }
        logWorkout(
            title = program.title,
            category = program.category,
            durationMin = program.durationMin,
            caloriesBurned = program.caloriesEst,
            difficulty = program.difficulty,
            exercisesCount = program.exercises.size,
            notes = "Completed guided session"
        )
    }

    fun dismissWorkoutPlayer() {
        workoutTimerJob?.cancel()
        _workoutTimer.value = ActiveWorkoutTimerState()
    }

    private fun runTimerLoop() {
        workoutTimerJob?.cancel()
        workoutTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _workoutTimer.value
                if (!cur.isRunning || cur.program == null || cur.finished) break
                if (cur.secondsRemaining > 1) {
                    _workoutTimer.value = cur.copy(secondsRemaining = cur.secondsRemaining - 1)
                } else {
                    advanceWorkoutStep()
                }
            }
        }
    }

    fun logWorkout(
        title: String,
        category: String,
        durationMin: Int,
        caloriesBurned: Int,
        difficulty: String,
        exercisesCount: Int,
        notes: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.addWorkoutLog(
                WorkoutLog(
                    userId = currentUserId,
                    title = title,
                    category = category,
                    durationMin = durationMin.toLong(),
                    caloriesBurned = caloriesBurned.toLong(),
                    difficulty = difficulty,
                    exercisesCount = exercisesCount.toLong(),
                    notes = notes,
                    completed = true,
                    dateKey = todayKey
                )
            )
            if (res.isSuccess) {
                grantXp(100L, "Completed $title")
                showMessage("Workout logged! +100 XP earned")
            } else {
                showMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to log workout", true)
            }
        }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            repository.deleteWorkoutLog(currentUserId, workoutId)
        }
    }

    fun generateSmartRoutine(
        durationMin: Int,
        equipment: String,
        level: String,
        goal: String,
        environment: String,
        workoutType: String
    ) {
        viewModelScope.launch {
            _generatedRoutineState.value = UiState.Loading
            val res = aiRepository.generateCustomRoutine(durationMin, equipment, level, goal, environment, workoutType)
            res.onSuccess {
                _generatedRoutineState.value = UiState.Success(it)
            }.onFailure {
                _generatedRoutineState.value = UiState.Error(it.localizedMessage ?: "Routine generation failed")
            }
        }
    }

    fun clearGeneratedRoutine() {
        _generatedRoutineState.value = null
    }

    // --- Nutrition, Food, Protein Maker & Kitchen Actions ---

    fun logFoodCatalogItem(item: FoodCatalogItem, mealType: String) {
        logMeal(
            name = item.name,
            mealType = mealType,
            calories = item.calories,
            proteinG = item.proteinG,
            carbsG = item.carbsG,
            fatG = item.fatG,
            fiberG = item.fiberG,
            servingDesc = item.servingDesc,
            aiEstimated = false
        )
    }

    fun logMeal(
        name: String,
        mealType: String,
        calories: Int,
        proteinG: Double,
        carbsG: Double,
        fatG: Double,
        fiberG: Double,
        servingDesc: String,
        aiEstimated: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.addMealLog(
                MealLog(
                    userId = currentUserId,
                    name = name,
                    mealType = mealType,
                    calories = calories.toLong(),
                    proteinG = proteinG,
                    carbsG = carbsG,
                    fatG = fatG,
                    fiberG = fiberG,
                    servingDesc = servingDesc,
                    aiEstimated = aiEstimated,
                    dateKey = todayKey
                )
            )
            if (res.isSuccess) {
                grantXp(25L, "Logged $name")
                showMessage("$name logged (+25 XP)")
            } else {
                showMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to log meal", true)
            }
        }
    }

    fun deleteMeal(mealId: String) {
        viewModelScope.launch {
            repository.deleteMealLog(currentUserId, mealId)
        }
    }

    fun estimateMealWithText(description: String) {
        if (description.isBlank()) return
        viewModelScope.launch {
            _mealEstimateState.value = UiState.Loading
            val res = aiRepository.estimateMealFromText(description)
            res.onSuccess {
                _mealEstimateState.value = UiState.Success(it)
            }.onFailure {
                _mealEstimateState.value = UiState.Error(it.localizedMessage ?: "Food estimation failed")
            }
        }
    }

    fun estimateMealWithPhoto(bitmap: Bitmap) {
        viewModelScope.launch {
            _mealEstimateState.value = UiState.Loading
            val res = aiRepository.estimateMealFromBitmap(bitmap)
            res.onSuccess {
                _mealEstimateState.value = UiState.Success(it)
            }.onFailure {
                _mealEstimateState.value = UiState.Error(it.localizedMessage ?: "Photo analysis failed")
            }
        }
    }

    fun clearMealEstimate() {
        _mealEstimateState.value = null
    }

    fun generateSmartRecipe(
        ingredientsInput: String,
        maxCookMin: Int,
        equipment: String
    ) {
        if (ingredientsInput.isBlank()) return
        val profile = (userProfileState.value as? UiState.Success)?.data
        val diet = profile?.dietPreference ?: "non_veg"
        val goal = profile?.fitnessGoal ?: "build_muscle"
        viewModelScope.launch {
            _generatedRecipeState.value = UiState.Loading
            val res = aiRepository.generateProteinRecipe(ingredientsInput, diet, goal, maxCookMin, equipment)
            res.onSuccess {
                _generatedRecipeState.value = UiState.Success(it)
            }.onFailure {
                _generatedRecipeState.value = UiState.Error(it.localizedMessage ?: "Recipe generation failed")
            }
        }
    }

    fun saveProteinRecipe(recipe: ProteinRecipe) {
        viewModelScope.launch {
            val res = repository.saveRecipe(
                SavedRecipe(
                    userId = currentUserId,
                    title = recipe.title,
                    category = recipe.category,
                    prepMin = recipe.prepMin.toLong(),
                    cookMin = recipe.cookMin.toLong(),
                    proteinG = recipe.proteinG,
                    calories = recipe.calories.toLong(),
                    carbsG = recipe.carbsG,
                    fatG = recipe.fatG,
                    ingredients = recipe.ingredients,
                    steps = recipe.steps,
                    safetyNote = recipe.safetyNote
                )
            )
            if (res.isSuccess) showMessage("Saved ${recipe.title} to your cookbook")
        }
    }

    fun saveGeneratedRecipe(recipe: GeneratedRecipe) {
        viewModelScope.launch {
            val res = repository.saveRecipe(
                SavedRecipe(
                    userId = currentUserId,
                    title = recipe.title,
                    category = recipe.category,
                    prepMin = recipe.prepMin.toLong(),
                    cookMin = recipe.cookMin.toLong(),
                    proteinG = recipe.proteinG,
                    calories = recipe.calories.toLong(),
                    carbsG = recipe.carbsG,
                    fatG = recipe.fatG,
                    ingredients = recipe.ingredients,
                    steps = recipe.steps,
                    safetyNote = recipe.safetyNote
                )
            )
            if (res.isSuccess) showMessage("Saved AI recipe to Cookbook!")
        }
    }

    fun deleteSavedRecipe(recipeId: String) {
        viewModelScope.launch {
            repository.deleteSavedRecipe(currentUserId, recipeId)
        }
    }

    // --- Hydration, Steps, Adaptive Energy Score, Habits, PRs ---

    fun addWater(deltaMl: Int) {
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val today = logs.firstOrNull { it.dateKey == todayKey }
        val newWater = ((today?.waterMl ?: 0L) + deltaMl).coerceIn(0L, 15000L)
        val steps = today?.stepsCount ?: 0L
        viewModelScope.launch {
            val res = repository.updateHydrationAndSteps(currentUserId, todayKey, newWater, steps)
            if (res.isSuccess && deltaMl > 0) {
                grantXp(10L)
            }
        }
    }

    fun addSteps(deltaSteps: Int) {
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val today = logs.firstOrNull { it.dateKey == todayKey }
        val water = today?.waterMl ?: 0L
        val newSteps = ((today?.stepsCount ?: 0L) + deltaSteps).coerceIn(0L, 100000L)
        viewModelScope.launch {
            repository.updateHydrationAndSteps(currentUserId, todayKey, water, newSteps)
        }
    }

    fun submitReadinessCheckIn(
        sleepQuality: Int,
        energyLevel: Int,
        moodScore: Int,
        sorenessLevel: Int,
        stressLevel: Int
    ) {
        // Higher sleep, energy, mood boost score; higher soreness & stress reduce readiness
        val rawScore = (
            sleepQuality * 5 +
                energyLevel * 5 +
                moodScore * 4 +
                (6 - sorenessLevel) * 3 +
                (6 - stressLevel) * 3
            ) * 100 / 100
        val score = rawScore.coerceIn(15, 100)
        val label = when {
            score >= 75 -> "High Energy"
            score >= 50 -> "Moderate Energy"
            else -> "Low Energy"
        }
        viewModelScope.launch {
            val res = repository.updateReadinessCheckIn(
                userId = currentUserId,
                dateKey = todayKey,
                sleepQuality = sleepQuality.toLong(),
                energyLevel = energyLevel.toLong(),
                moodScore = moodScore.toLong(),
                sorenessLevel = sorenessLevel.toLong(),
                stressLevel = stressLevel.toLong(),
                readinessScore = score.toLong(),
                readinessLabel = label
            )
            if (res.isSuccess) {
                grantXp(20L, "Daily Energy Check-In ($score%)")
                showMessage("Adaptive Energy Score updated: $score% ($label)")
            }
        }
    }

    fun toggleHabitCompletion(habit: HabitItem) {
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val today = logs.firstOrNull { it.dateKey == todayKey }
        val currentCompleted = today?.completedHabits.orEmpty()
        val nowCompleted = if (habit.id in currentCompleted) {
            currentCompleted - habit.id
        } else {
            currentCompleted + habit.id
        }
        viewModelScope.launch {
            val res = repository.updateWeightAndHabits(currentUserId, todayKey, today?.weightKg, nowCompleted)
            if (res.isSuccess && habit.id !in currentCompleted) {
                grantXp(habit.xpReward, "Habit: ${habit.title}")
            }
        }
    }

    fun addHabit(title: String, category: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val res = repository.addHabit(currentUserId, title, category)
            if (res.isSuccess) showMessage("Habit added")
        }
    }

    fun deleteHabit(habitId: String) {
        viewModelScope.launch { repository.deleteHabit(currentUserId, habitId) }
    }

    fun logTodayWeight(weightKg: Double) {
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val today = logs.firstOrNull { it.dateKey == todayKey }
        viewModelScope.launch {
            val res = repository.updateWeightAndHabits(
                currentUserId,
                todayKey,
                weightKg.coerceIn(25.0, 300.0),
                today?.completedHabits.orEmpty()
            )
            if (res.isSuccess) showMessage("Weight logged: ${"%.1f".format(weightKg)} kg")
        }
    }

    fun addPersonalRecord(exerciseName: String, numericValue: Double, unit: String) {
        if (exerciseName.isBlank()) return
        val display = "${if (numericValue % 1.0 == 0.0) numericValue.toInt() else numericValue} $unit"
        viewModelScope.launch {
            val res = repository.addPersonalRecord(currentUserId, exerciseName, display, numericValue, unit)
            if (res.isSuccess) {
                grantXp(50L, "New PR: $exerciseName ($display)")
                showMessage("Personal Record saved (+50 XP)")
            }
        }
    }

    fun deletePersonalRecord(recordId: String) {
        viewModelScope.launch { repository.deletePersonalRecord(currentUserId, recordId) }
    }

    // --- AI Coach & Assistant Streaming ---

    fun sendCoachMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isBlank()) return
        coachJob?.cancel()

        val profile = (userProfileState.value as? UiState.Success)?.data
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val todayLog = logs.firstOrNull { it.dateKey == todayKey }
        val contextStr = "Goal=${profile?.fitnessGoal ?: "general"}, Level=${profile?.activityLevel ?: "intermediate"}, " +
            "Equipment=${profile?.equipment?.joinToString() ?: "Bodyweight"}, " +
            "Readiness=${todayLog?.readinessScore ?: 80}% (${todayLog?.readinessLabel ?: "High Energy"})"

        val userMsg = ChatMessage(UUID.randomUUID().toString(), fromUser = true, text = trimmed)
        val botId = UUID.randomUUID().toString()
        val priorHistory = _coachMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }

        _coachMessages.value = priorHistory + userMsg + ChatMessage(botId, fromUser = false, text = "", streaming = true)
        _coachBusy.value = true

        coachJob = viewModelScope.launch {
            try {
                aiRepository.streamCoachChat(priorHistory, trimmed, contextStr).collect { partial ->
                    _coachMessages.update { list ->
                        list.map { if (it.id == botId) it.copy(text = partial, streaming = true) else it }
                    }
                }
                _coachMessages.update { list ->
                    list.map { if (it.id == botId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _coachMessages.update { list ->
                    list.filterNot { it.id == botId && it.text.isBlank() }
                        .map { if (it.id == botId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach stream error", e)
                _coachMessages.update { list ->
                    list.map {
                        if (it.id == botId) it.copy(
                            text = "Could not reach AI Coach: ${e.localizedMessage ?: "Unknown error"}",
                            streaming = false
                        ) else it
                    }
                }
            } finally {
                _coachBusy.value = false
            }
        }
    }

    fun answerAllCoachQuestions(questions: List<String>) {
        if (questions.isEmpty()) return
        coachJob?.cancel()
        val profile = (userProfileState.value as? UiState.Success)?.data
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val todayLog = logs.firstOrNull { it.dateKey == todayKey }
        val contextStr = "Goal=${profile?.fitnessGoal ?: "general"}, Level=${profile?.activityLevel ?: "intermediate"}, " +
            "Equipment=${profile?.equipment?.joinToString() ?: "Bodyweight"}, " +
            "Readiness=${todayLog?.readinessScore ?: 80}%"

        val userMsg = ChatMessage(UUID.randomUUID().toString(), fromUser = true, text = "Answer all featured fitness coach questions")
        val botId = UUID.randomUUID().toString()
        val priorHistory = _coachMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }
        _coachMessages.value = priorHistory + userMsg + ChatMessage(botId, fromUser = false, text = "", streaming = true)
        _coachBusy.value = true

        coachJob = viewModelScope.launch {
            try {
                aiRepository.streamBatchQa(questions, "FitSphere AI Fitness Coach", contextStr).collect { partial ->
                    _coachMessages.update { list ->
                        list.map { if (it.id == botId) it.copy(text = partial, streaming = true) else it }
                    }
                }
                _coachMessages.update { list ->
                    list.map { if (it.id == botId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _coachMessages.update { list ->
                    list.filterNot { it.id == botId && it.text.isBlank() }
                        .map { if (it.id == botId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach batch QA error", e)
                _coachMessages.update { list ->
                    list.map {
                        if (it.id == botId) it.copy(
                            text = "Could not answer questions right now: ${e.localizedMessage ?: "Unknown error"}",
                            streaming = false
                        ) else it
                    }
                }
            } finally {
                _coachBusy.value = false
            }
        }
    }

    fun sendCookingAssistantMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isBlank()) return
        cookingJob?.cancel()

        val profile = (userProfileState.value as? UiState.Success)?.data
        val contextStr = "Cooking Assistant Mode. Diet=${profile?.dietPreference ?: "non_veg"}, " +
            "Cuisine=${profile?.cuisinePreference ?: "both"}, Goal=${profile?.fitnessGoal ?: "build_muscle"}. " +
            "Give concise beginner-friendly cooking steps, safe internal temperatures, and hygiene tips."

        val userMsg = ChatMessage(UUID.randomUUID().toString(), fromUser = true, text = trimmed)
        val botId = UUID.randomUUID().toString()
        val priorHistory = _cookingChatMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }

        _cookingChatMessages.value = priorHistory + userMsg + ChatMessage(botId, fromUser = false, text = "", streaming = true)
        _cookingChatBusy.value = true

        cookingJob = viewModelScope.launch {
            try {
                aiRepository.streamCoachChat(priorHistory, trimmed, contextStr).collect { partial ->
                    _cookingChatMessages.update { list ->
                        list.map { if (it.id == botId) it.copy(text = partial, streaming = true) else it }
                    }
                }
                _cookingChatMessages.update { list ->
                    list.map { if (it.id == botId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _cookingChatMessages.update { list ->
                    list.filterNot { it.id == botId && it.text.isBlank() }
                        .map { if (it.id == botId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Cooking assistant error", e)
                _cookingChatMessages.update { list ->
                    list.map {
                        if (it.id == botId) it.copy(
                            text = "Cooking assistant error: ${e.localizedMessage ?: "Unknown error"}",
                            streaming = false
                        ) else it
                    }
                }
            } finally {
                _cookingChatBusy.value = false
            }
        }
    }

    fun answerAllCookingQuestions(questions: List<String>) {
        if (questions.isEmpty()) return
        cookingJob?.cancel()

        val profile = (userProfileState.value as? UiState.Success)?.data
        val contextStr = "Protein Cooking Assistant. Diet=${profile?.dietPreference ?: "non_veg"}, " +
            "Cuisine=${profile?.cuisinePreference ?: "both"}, Goal=${profile?.fitnessGoal ?: "build_muscle"}. " +
            "Include safe internal temps & hygiene tips."

        val userMsg = ChatMessage(UUID.randomUUID().toString(), fromUser = true, text = "Answer all protein cooking questions")
        val botId = UUID.randomUUID().toString()
        val priorHistory = _cookingChatMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }
        _cookingChatMessages.value = priorHistory + userMsg + ChatMessage(botId, fromUser = false, text = "", streaming = true)
        _cookingChatBusy.value = true

        cookingJob = viewModelScope.launch {
            try {
                aiRepository.streamBatchQa(questions, "AI Protein Kitchen Chef", contextStr).collect { partial ->
                    _cookingChatMessages.update { list ->
                        list.map { if (it.id == botId) it.copy(text = partial, streaming = true) else it }
                    }
                }
                _cookingChatMessages.update { list ->
                    list.map { if (it.id == botId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _cookingChatMessages.update { list ->
                    list.filterNot { it.id == botId && it.text.isBlank() }
                        .map { if (it.id == botId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Cooking batch QA error", e)
                _cookingChatMessages.update { list ->
                    list.map {
                        if (it.id == botId) it.copy(
                            text = "Cooking assistant error: ${e.localizedMessage ?: "Unknown error"}",
                            streaming = false
                        ) else it
                    }
                }
            } finally {
                _cookingChatBusy.value = false
            }
        }
    }

    fun generateWeeklySchedule() {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: UserProfile(userId = currentUserId)
        scheduleJob?.cancel()
        scheduleJob = viewModelScope.launch {
            _weeklyScheduleState.value = UiState.Loading
            try {
                aiRepository.streamWeeklySchedule(profile).collect { partial ->
                    _weeklyScheduleState.value = UiState.Success(partial)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _weeklyScheduleState.value = UiState.Error(e.localizedMessage ?: "Schedule failed")
            }
        }
    }

    fun generateProgressInsights() {
        val workouts = (workoutsState.value as? UiState.Success)?.data.orEmpty()
        val meals = (mealsState.value as? UiState.Success)?.data.orEmpty()
        val logs = (dailyLogsState.value as? UiState.Success)?.data.orEmpty()
        val profile = (userProfileState.value as? UiState.Success)?.data

        val stats = "Total logged workouts: ${workouts.size}, Avg workout duration: " +
            "${workouts.map { it.durationMin }.average().takeIf { !it.isNaN() }?.toInt() ?: 0} min, " +
            "Total meals logged: ${meals.size}, Recent readiness avg: " +
            "${logs.map { it.readinessScore }.average().takeIf { !it.isNaN() }?.toInt() ?: 80}%, " +
            "Streak: ${profile?.streakDays ?: 1} days, Goal: ${profile?.fitnessGoal ?: "stay_active"}."

        insightJob?.cancel()
        insightJob = viewModelScope.launch {
            _progressInsightState.value = UiState.Loading
            try {
                aiRepository.streamProgressInsights(stats).collect { partial ->
                    _progressInsightState.value = UiState.Success(partial)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _progressInsightState.value = UiState.Error(e.localizedMessage ?: "Insight failed")
            }
        }
    }

    fun askVideoAssistant(
        question: String,
        demoTitle: String,
        demoType: String,
        currentStep: String,
        language: String,
        extraDetails: String
    ) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        videoAssistantJob?.cancel()

        val userMsg = ChatMessage(UUID.randomUUID().toString(), fromUser = true, text = trimmed)
        val botId = UUID.randomUUID().toString()
        val priorHistory = _videoAssistantMessages.value.filter { it.text.isNotBlank() }.map { it.copy(streaming = false) }
        _videoAssistantMessages.value = priorHistory + userMsg + ChatMessage(botId, fromUser = false, text = "", streaming = true)
        _videoAssistantBusy.value = true

        videoAssistantJob = viewModelScope.launch {
            try {
                aiRepository.streamVideoAssistantQuestion(
                    history = priorHistory,
                    question = trimmed,
                    demoTitle = demoTitle,
                    demoType = demoType,
                    currentStep = currentStep,
                    language = language,
                    extraDetails = extraDetails
                ).collect { partial ->
                    _videoAssistantMessages.update { list ->
                        list.map { if (it.id == botId) it.copy(text = partial, streaming = true) else it }
                    }
                }
                _videoAssistantMessages.update { list ->
                    list.map { if (it.id == botId) it.copy(streaming = false) else it }
                }
            } catch (e: CancellationException) {
                _videoAssistantMessages.update { list ->
                    list.filterNot { it.id == botId && it.text.isBlank() }
                        .map { if (it.id == botId) it.copy(streaming = false) else it }
                }
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Video assistant stream error", e)
                _videoAssistantMessages.update { list ->
                    list.map {
                        if (it.id == botId) it.copy(
                            text = "Assistant unavailable: ${e.localizedMessage ?: "Please try again."}",
                            streaming = false
                        ) else it
                    }
                }
            } finally {
                _videoAssistantBusy.value = false
            }
        }
    }

    fun clearVideoAssistant() {
        videoAssistantJob?.cancel()
        _videoAssistantMessages.value = emptyList()
        _videoAssistantBusy.value = false
    }

    fun previewAiVideoActionPlan(
        subjectType: AiVideoSubjectType,
        subjectName: String,
        customDetails: String,
        customization: AiVideoCustomization
    ) {
        if (subjectName.isBlank()) return
        veoJob?.cancel()
        veoJob = viewModelScope.launch {
            _aiVideoGenState.value = AiVideoGenerationState(
                stage = AiVideoGenerationStage.BUILDING_PROMPT,
                progressFraction = 0.15f,
                statusMessage = "Writing detailed continuous-action human prompt & checking safety cues..."
            )
            try {
                val plan = aiRepository.generateAiVideoActionPlan(
                    subjectType = subjectType,
                    subjectName = subjectName.trim(),
                    customDetails = customDetails.trim(),
                    customization = customization
                )
                _aiVideoGenState.value = AiVideoGenerationState(
                    stage = AiVideoGenerationStage.IDLE,
                    progressFraction = 0f,
                    statusMessage = "Action prompt & technique review ready. Tap Generate AI Video to render.",
                    promptPlan = plan
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _aiVideoGenState.value = AiVideoGenerationState(
                    stage = AiVideoGenerationStage.ERROR,
                    errorMessage = e.localizedMessage ?: "Failed to build action prompt."
                )
            }
        }
    }

    fun generateRealAiHumanVideo(
        outputDirectory: File,
        subjectType: AiVideoSubjectType,
        subjectName: String,
        category: String,
        customDetails: String,
        customization: AiVideoCustomization,
        onVideoSaved: (AiGeneratedVideoRecord) -> Unit
    ) {
        if (subjectName.isBlank()) {
            showMessage("Please choose or enter an exercise or recipe first.", true)
            return
        }
        veoJob?.cancel()
        veoJob = viewModelScope.launch {
            _aiVideoGenState.value = AiVideoGenerationState(
                stage = AiVideoGenerationStage.BUILDING_PROMPT,
                progressFraction = 0.10f,
                statusMessage = "Creating step-by-step photorealistic human action prompt & safety check..."
            )
            try {
                val plan = aiRepository.generateAiVideoActionPlan(
                    subjectType = subjectType,
                    subjectName = subjectName.trim(),
                    customDetails = customDetails.trim(),
                    customization = customization
                )
                _aiVideoGenState.update {
                    it.copy(
                        promptPlan = plan,
                        progressFraction = 0.18f,
                        statusMessage = "Action plan verified. Connecting to Google Veo..."
                    )
                }

                val result = veoService.generateAndDownloadVideo(
                    subjectType = subjectType,
                    subjectName = subjectName.trim(),
                    category = category,
                    customization = customization,
                    promptPlan = plan,
                    outputDirectory = outputDirectory,
                    onProgress = { prog ->
                        _aiVideoGenState.update {
                            it.copy(
                                stage = prog.stage,
                                progressFraction = prog.progressFraction,
                                statusMessage = prog.statusMessage,
                                promptPlan = plan,
                                errorMessage = null
                            )
                        }
                    }
                )

                result.onSuccess { record ->
                    onVideoSaved(record)
                    _aiVideoGenState.value = AiVideoGenerationState(
                        stage = AiVideoGenerationStage.COMPLETED,
                        progressFraction = 1f,
                        statusMessage = "Generated & saved real MP4 video with ${record.modelUsed}!",
                        promptPlan = plan,
                        activeRecord = record
                    )
                    grantXp(40L, "Generated AI Video: ${record.title}")
                    showMessage("AI Human Video ready: ${record.title} (+40 XP)")
                }.onFailure { error ->
                    val msg = error.localizedMessage ?: "AI video generation failed."
                    _aiVideoGenState.value = AiVideoGenerationState(
                        stage = AiVideoGenerationStage.ERROR,
                        progressFraction = 0f,
                        statusMessage = "Generation stopped",
                        promptPlan = plan,
                        errorMessage = msg
                    )
                    showMessage(msg, true)
                }
            } catch (e: CancellationException) {
                _aiVideoGenState.update {
                    it.copy(
                        stage = AiVideoGenerationStage.IDLE,
                        progressFraction = 0f,
                        statusMessage = "Video generation cancelled."
                    )
                }
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "AI video generation failed."
                _aiVideoGenState.value = AiVideoGenerationState(
                    stage = AiVideoGenerationStage.ERROR,
                    errorMessage = msg
                )
                showMessage(msg, true)
            }
        }
    }

    fun cancelAiVideoGeneration() {
        veoJob?.cancel()
        _aiVideoGenState.update {
            it.copy(
                stage = AiVideoGenerationStage.IDLE,
                progressFraction = 0f,
                statusMessage = "Video generation cancelled.",
                errorMessage = null
            )
        }
    }

    fun clearAiVideoGenerationState() {
        _aiVideoGenState.value = AiVideoGenerationState()
    }

    fun deleteAllMyData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteAllUserData(currentUserId)
            if (res.isSuccess) {
                showMessage("All personal FitSphere data deleted from cloud")
                onComplete()
            } else {
                showMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to delete data", true)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        workoutTimerJob?.cancel()
        coachJob?.cancel()
        cookingJob?.cancel()
        videoAssistantJob?.cancel()
        blueprintJob?.cancel()
        scheduleJob?.cancel()
        insightJob?.cancel()
        veoJob?.cancel()
    }

    private companion object {
        const val TAG = "FitSphereVM"
    }
}
