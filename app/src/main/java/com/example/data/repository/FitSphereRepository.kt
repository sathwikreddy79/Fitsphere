package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.ArenaProfile
import com.example.data.model.DailyLog
import com.example.data.model.HabitItem
import com.example.data.model.MealLog
import com.example.data.model.PersonalRecord
import com.example.data.model.SavedRecipe
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FitSphereRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        if (expectedUserId != null && expectedUserId != uid) {
            throw IllegalStateException("Signed-in user mismatch.")
        }
        return uid
    }

    private fun <T> Flow<T>.unwrapFirestoreCatch(operationType: OperationType, path: String, expectedUid: String?): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && (expectedUid == null || auth.currentUser?.uid == expectedUid)) {
                handleFirestoreError(exceptionToLog, operationType, path)
            }
            throw error
        }

    fun todayDateKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- Real-time Observers ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserProfile::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.GET, path, uid)
        )
    }

    fun observeWorkouts(userId: String): Flow<List<WorkoutLog>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/workouts"
        emitAll(
            db.collection("users").document(uid).collection("workouts")
                .snapshots()
                .map { snap ->
                    snap.toObjects(WorkoutLog::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeMeals(userId: String): Flow<List<MealLog>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/meals"
        emitAll(
            db.collection("users").document(uid).collection("meals")
                .snapshots()
                .map { snap ->
                    snap.toObjects(MealLog::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeDailyLogs(userId: String): Flow<List<DailyLog>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/dailyLogs"
        emitAll(
            db.collection("users").document(uid).collection("dailyLogs")
                .snapshots()
                .map { snap ->
                    snap.toObjects(DailyLog::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.dateKey }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeHabits(userId: String): Flow<List<HabitItem>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/habits"
        emitAll(
            db.collection("users").document(uid).collection("habits")
                .snapshots()
                .map { snap -> snap.toObjects(HabitItem::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observePersonalRecords(userId: String): Flow<List<PersonalRecord>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/personalRecords"
        emitAll(
            db.collection("users").document(uid).collection("personalRecords")
                .snapshots()
                .map { snap -> snap.toObjects(PersonalRecord::class.java, ServerTimestampBehavior.ESTIMATE) }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeSavedRecipes(userId: String): Flow<List<SavedRecipe>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/savedRecipes"
        emitAll(
            db.collection("users").document(uid).collection("savedRecipes")
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedRecipe::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeArenaLeaderboard(): Flow<List<ArenaProfile>> = flow {
        val uid = requireUserId()
        val path = "arena_profiles"
        emitAll(
            db.collection("arena_profiles")
                .whereEqualTo("arenaVisible", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ArenaProfile::class.java, ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.xp }
                }
                .unwrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    // --- Mutations ---

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        val path = "users/${profile.userId}"
        return try {
            val uid = requireUserId(profile.userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = profile.displayName.trim().ifBlank { "Athlete" }.take(60)
            val safeWeight = (if (profile.weightKg.isFinite()) profile.weightKg else 70.0).coerceIn(25.0, 300.0)
            val safeCal = profile.dailyCalorieTarget.coerceIn(1000L, 6000L)
            val safeProt = profile.dailyProteinTargetG.coerceIn(30L, 400L)
            val safeWater = profile.dailyWaterTargetMl.coerceIn(500L, 8000L)
            val safeSleep = (if (profile.sleepTargetHours.isFinite()) profile.sleepTargetHours else 7.5).coerceIn(4.0, 12.0)

            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "photoUrl" to profile.photoUrl?.take(500),
                    "fitnessGoal" to profile.fitnessGoal,
                    "ageRange" to profile.ageRange,
                    "activityLevel" to profile.activityLevel,
                    "dietPreference" to profile.dietPreference,
                    "cuisinePreference" to profile.cuisinePreference,
                    "equipment" to profile.equipment.take(15),
                    "workoutPreferences" to profile.workoutPreferences.take(15),
                    "weightKg" to safeWeight,
                    "dailyCalorieTarget" to safeCal,
                    "dailyProteinTargetG" to safeProt,
                    "dailyWaterTargetMl" to safeWater,
                    "sleepTargetHours" to safeSleep,
                    "dailyScheduleNote" to profile.dailyScheduleNote.take(300),
                    "sleepRoutineNote" to profile.sleepRoutineNote.take(300),
                    "blueprintSummary" to profile.blueprintSummary.take(4000),
                    "xp" to profile.xp.coerceAtLeast(0L),
                    "level" to profile.level.coerceAtLeast(1L),
                    "streakDays" to profile.streakDays.coerceAtLeast(0L),
                    "profilePublic" to profile.profilePublic,
                    "onboardingDone" to profile.onboardingDone,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "displayName" to safeName,
                    "photoUrl" to profile.photoUrl?.take(500),
                    "fitnessGoal" to profile.fitnessGoal,
                    "ageRange" to profile.ageRange,
                    "activityLevel" to profile.activityLevel,
                    "dietPreference" to profile.dietPreference,
                    "cuisinePreference" to profile.cuisinePreference,
                    "equipment" to profile.equipment.take(15),
                    "workoutPreferences" to profile.workoutPreferences.take(15),
                    "weightKg" to safeWeight,
                    "dailyCalorieTarget" to safeCal,
                    "dailyProteinTargetG" to safeProt,
                    "dailyWaterTargetMl" to safeWater,
                    "sleepTargetHours" to safeSleep,
                    "dailyScheduleNote" to profile.dailyScheduleNote.take(300),
                    "sleepRoutineNote" to profile.sleepRoutineNote.take(300),
                    "blueprintSummary" to profile.blueprintSummary.take(4000),
                    "profilePublic" to profile.profilePublic,
                    "onboardingDone" to profile.onboardingDone,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun awardXp(
        userId: String,
        newXp: Long,
        newLevel: Long,
        newStreak: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "xp" to newXp.coerceIn(0L, 10_000_000L),
                    "level" to newLevel.coerceIn(1L, 500L),
                    "streakDays" to newStreak.coerceIn(0L, 10_000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncArenaProfile(
        profile: UserProfile,
        workoutsCount: Int,
        latestMilestone: String
    ): Result<Unit> {
        val path = "arena_profiles/${profile.userId}"
        return try {
            val uid = requireUserId(profile.userId)
            val docRef = db.collection("arena_profiles").document(uid)
            val existing = docRef.get().await()
            val safeDisplayName = profile.displayName.trim().ifBlank { "Athlete" }.take(60)
            val safeMilestone = latestMilestone.trim().ifBlank { "Active in FitSphere" }.take(160)
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeDisplayName,
                        "fitnessGoal" to profile.fitnessGoal.ifBlank { "build_muscle" }.take(40),
                        "xp" to profile.xp.coerceAtLeast(0L),
                        "level" to profile.level.coerceAtLeast(1L),
                        "streakDays" to profile.streakDays.coerceAtLeast(0L),
                        "workoutsCount" to workoutsCount.toLong().coerceAtLeast(0L),
                        "latestMilestone" to safeMilestone,
                        "arenaVisible" to profile.profilePublic,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to safeDisplayName,
                        "fitnessGoal" to profile.fitnessGoal.ifBlank { "build_muscle" }.take(40),
                        "xp" to profile.xp.coerceAtLeast(0L),
                        "level" to profile.level.coerceAtLeast(1L),
                        "streakDays" to profile.streakDays.coerceAtLeast(0L),
                        "workoutsCount" to workoutsCount.toLong().coerceAtLeast(0L),
                        "latestMilestone" to safeMilestone,
                        "arenaVisible" to profile.profilePublic,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private fun finiteOrZero(value: Double): Double = if (value.isFinite()) value else 0.0

    private fun normalizeWorkoutCategory(raw: String): String {
        val c = raw.trim().lowercase()
        val allowed = setOf("gym", "home", "bodyweight", "dumbbell", "strength", "cardio", "hiit", "yoga", "stretching", "mobility")
        if (c in allowed) return c
        return when {
            "hiit" in c || "interval" in c -> "hiit"
            "cardio" in c || "run" in c || "endurance" in c -> "cardio"
            "yoga" in c -> "yoga"
            "stretch" in c -> "stretching"
            "mobil" in c -> "mobility"
            "dumbbell" in c -> "dumbbell"
            "bodyweight" in c || "calisthenic" in c -> "bodyweight"
            "home" in c -> "home"
            "gym" in c -> "gym"
            else -> "strength"
        }
    }

    private fun normalizeDifficulty(raw: String): String {
        val d = raw.trim().lowercase()
        return if (d in setOf("beginner", "intermediate", "advanced")) d else "intermediate"
    }

    private fun normalizeMealType(raw: String): String {
        val m = raw.trim().lowercase()
        return when (m) {
            "breakfast", "lunch", "dinner", "snack", "shake" -> m
            "snacks" -> "snack"
            "shakes", "protein shake" -> "shake"
            else -> "lunch"
        }
    }

    suspend fun addWorkoutLog(workout: WorkoutLog): Result<Unit> {
        var path = "users/${workout.userId}/workouts"
        return try {
            val uid = requireUserId(workout.userId)
            val docRef = db.collection("users").document(uid).collection("workouts").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to workout.title.trim().ifBlank { "Training Session" }.take(120),
                "category" to normalizeWorkoutCategory(workout.category),
                "durationMin" to workout.durationMin.coerceIn(1L, 300L),
                "caloriesBurned" to workout.caloriesBurned.coerceIn(0L, 3000L),
                "difficulty" to normalizeDifficulty(workout.difficulty),
                "exercisesCount" to workout.exercisesCount.coerceIn(1L, 50L),
                "notes" to workout.notes?.take(1000),
                "completed" to workout.completed,
                "dateKey" to workout.dateKey.ifBlank { todayDateKey() },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutLog(userId: String, workoutId: String): Result<Unit> {
        val path = "users/$userId/workouts/$workoutId"
        return try {
            val uid = requireUserId(userId)
            require(workoutId.isNotBlank())
            db.collection("users").document(uid).collection("workouts").document(workoutId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addMealLog(meal: MealLog): Result<Unit> {
        var path = "users/${meal.userId}/meals"
        return try {
            val uid = requireUserId(meal.userId)
            val docRef = db.collection("users").document(uid).collection("meals").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to meal.name.trim().ifBlank { "Logged Meal" }.take(120),
                    "mealType" to normalizeMealType(meal.mealType),
                    "calories" to meal.calories.coerceIn(0L, 5000L),
                    "proteinG" to finiteOrZero(meal.proteinG).coerceIn(0.0, 500.0),
                    "carbsG" to finiteOrZero(meal.carbsG).coerceIn(0.0, 800.0),
                    "fatG" to finiteOrZero(meal.fatG).coerceIn(0.0, 400.0),
                    "fiberG" to finiteOrZero(meal.fiberG).coerceIn(0.0, 200.0),
                    "servingDesc" to meal.servingDesc.trim().ifBlank { "1 serving" }.take(100),
                    "aiEstimated" to meal.aiEstimated,
                    "dateKey" to meal.dateKey.ifBlank { todayDateKey() },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteMealLog(userId: String, mealId: String): Result<Unit> {
        val path = "users/$userId/meals/$mealId"
        return try {
            val uid = requireUserId(userId)
            require(mealId.isNotBlank())
            db.collection("users").document(uid).collection("meals").document(mealId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun ensureDailyLogExists(uid: String, dateKey: String): com.google.firebase.firestore.DocumentReference {
        val docRef = db.collection("users").document(uid).collection("dailyLogs").document(dateKey)
        val snap = docRef.get().await()
        if (!snap.exists()) {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "waterMl" to 0L,
                    "stepsCount" to 0L,
                    "sleepQuality" to 4L,
                    "energyLevel" to 4L,
                    "moodScore" to 4L,
                    "sorenessLevel" to 2L,
                    "stressLevel" to 2L,
                    "readinessScore" to 80L,
                    "readinessLabel" to "High Energy",
                    "completedHabits" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
        return docRef
    }

    suspend fun updateHydrationAndSteps(userId: String, dateKey: String, waterMl: Long, stepsCount: Long): Result<Unit> {
        val path = "users/$userId/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = ensureDailyLogExists(uid, dateKey)
            docRef.update(
                mapOf(
                    "waterMl" to waterMl.coerceIn(0L, 15000L),
                    "stepsCount" to stepsCount.coerceIn(0L, 100000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateReadinessCheckIn(
        userId: String,
        dateKey: String,
        sleepQuality: Long,
        energyLevel: Long,
        moodScore: Long,
        sorenessLevel: Long,
        stressLevel: Long,
        readinessScore: Long,
        readinessLabel: String
    ): Result<Unit> {
        val path = "users/$userId/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = ensureDailyLogExists(uid, dateKey)
            docRef.update(
                mapOf(
                    "sleepQuality" to sleepQuality.coerceIn(1L, 5L),
                    "energyLevel" to energyLevel.coerceIn(1L, 5L),
                    "moodScore" to moodScore.coerceIn(1L, 5L),
                    "sorenessLevel" to sorenessLevel.coerceIn(1L, 5L),
                    "stressLevel" to stressLevel.coerceIn(1L, 5L),
                    "readinessScore" to readinessScore.coerceIn(0L, 100L),
                    "readinessLabel" to readinessLabel.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWeightAndHabits(
        userId: String,
        dateKey: String,
        weightKg: Double?,
        completedHabits: List<String>
    ): Result<Unit> {
        val path = "users/$userId/dailyLogs/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = ensureDailyLogExists(uid, dateKey)
            val payload = mapOf(
                "weightKg" to weightKg?.coerceIn(25.0, 300.0),
                "completedHabits" to completedHabits.take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addHabit(userId: String, title: String, category: String, xpReward: Long = 25L): Result<Unit> {
        var path = "users/$userId/habits"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("habits").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to title.trim().ifBlank { "Daily Habit" }.take(100),
                    "category" to category.trim().ifBlank { "Wellness" }.take(40),
                    "xpReward" to xpReward.coerceIn(5L, 200L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultHabitsIfEmpty(userId: String): Result<Unit> {
        val path = "users/$userId/habits"
        return try {
            val uid = requireUserId(userId)
            val col = db.collection("users").document(uid).collection("habits")
            val existing = col.limit(1).get().await()
            if (existing.isEmpty) {
                val defaults = listOf(
                    Triple("Morning Hydration (500ml)", "Hydration", 20L),
                    Triple("Hit Daily Protein Target", "Nutrition", 40L),
                    Triple("10-Min Mobility or Walk", "Movement", 30L),
                    Triple("Screen-Free Sleep Wind-Down", "Recovery", 25L)
                )
                defaults.forEach { (title, cat, xp) ->
                    col.document().set(
                        mapOf(
                            "userId" to uid,
                            "title" to title,
                            "category" to cat,
                            "xpReward" to xp,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteHabit(userId: String, habitId: String): Result<Unit> {
        val path = "users/$userId/habits/$habitId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("habits").document(habitId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addPersonalRecord(userId: String, exerciseName: String, valueDisplay: String, numericValue: Double, unit: String): Result<Unit> {
        var path = "users/$userId/personalRecords"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("personalRecords").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "exerciseName" to exerciseName.trim().ifBlank { "Lift" }.take(100),
                    "valueDisplay" to valueDisplay.trim().ifBlank { "$numericValue $unit" }.take(60),
                    "numericValue" to finiteOrZero(numericValue).coerceIn(0.0, 5000.0),
                    "unit" to unit.trim().ifBlank { "kg" }.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deletePersonalRecord(userId: String, recordId: String): Result<Unit> {
        val path = "users/$userId/personalRecords/$recordId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("personalRecords").document(recordId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveRecipe(recipe: SavedRecipe): Result<Unit> {
        var path = "users/${recipe.userId}/savedRecipes"
        return try {
            val uid = requireUserId(recipe.userId)
            val docRef = db.collection("users").document(uid).collection("savedRecipes").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to recipe.title.trim().ifBlank { "Protein Recipe" }.take(120),
                "category" to recipe.category.trim().ifBlank { "Protein" }.take(40),
                "prepMin" to recipe.prepMin.coerceIn(0L, 240L),
                "cookMin" to recipe.cookMin.coerceIn(0L, 240L),
                "proteinG" to finiteOrZero(recipe.proteinG).coerceIn(0.0, 300.0),
                "calories" to recipe.calories.coerceIn(0L, 3000L),
                "carbsG" to finiteOrZero(recipe.carbsG).coerceIn(0.0, 500.0),
                "fatG" to finiteOrZero(recipe.fatG).coerceIn(0.0, 200.0),
                "ingredients" to recipe.ingredients.take(40),
                "steps" to recipe.steps.take(30),
                "safetyNote" to recipe.safetyNote?.take(500),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedRecipe(userId: String, recipeId: String): Result<Unit> {
        val path = "users/$userId/savedRecipes/$recipeId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("savedRecipes").document(recipeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val subcollections = listOf("workouts", "meals", "dailyLogs", "habits", "personalRecords", "savedRecipes")
            subcollections.forEach { sub ->
                val docs = db.collection("users").document(uid).collection(sub).get().await()
                docs.documents.forEach { it.reference.delete().await() }
            }
            db.collection("arena_profiles").document(uid).delete().await()
            db.collection("users").document(uid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
