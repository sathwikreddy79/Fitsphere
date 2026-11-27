package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val photoUrl: String? = null,
    val fitnessGoal: String = "build_muscle",
    val ageRange: String = "25-34",
    val activityLevel: String = "intermediate",
    val dietPreference: String = "non_veg",
    val cuisinePreference: String = "both",
    val equipment: List<String> = listOf("Bodyweight", "Dumbbells"),
    val workoutPreferences: List<String> = listOf("Strength", "HIIT"),
    val weightKg: Double = 70.0,
    val dailyCalorieTarget: Long = 2300L,
    val dailyProteinTargetG: Long = 135L,
    val dailyWaterTargetMl: Long = 2800L,
    val sleepTargetHours: Double = 7.5,
    val dailyScheduleNote: String = "Morning or evening 45 min sessions",
    val sleepRoutineNote: String = "10:30 PM - 6:00 AM",
    val blueprintSummary: String = "",
    val xp: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 1L,
    val profilePublic: Boolean = false,
    val onboardingDone: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "strength",
    val durationMin: Long = 30L,
    val caloriesBurned: Long = 200L,
    val difficulty: String = "intermediate",
    val exercisesCount: Long = 5L,
    val notes: String? = null,
    val completed: Boolean = true,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MealLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val mealType: String = "lunch",
    val calories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    val fiberG: Double = 0.0,
    val servingDesc: String = "1 serving",
    val aiEstimated: Boolean = false,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val waterMl: Long = 0L,
    val stepsCount: Long = 0L,
    val sleepQuality: Long = 4L,
    val energyLevel: Long = 4L,
    val moodScore: Long = 4L,
    val sorenessLevel: Long = 2L,
    val stressLevel: Long = 2L,
    val readinessScore: Long = 80L,
    val readinessLabel: String = "High Energy",
    val weightKg: Double? = null,
    val completedHabits: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HabitItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Wellness",
    val xpReward: Long = 25L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PersonalRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val exerciseName: String = "",
    val valueDisplay: String = "",
    val numericValue: Double = 0.0,
    val unit: String = "kg",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedRecipe(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Chicken",
    val prepMin: Long = 10L,
    val cookMin: Long = 15L,
    val proteinG: Double = 35.0,
    val calories: Long = 420L,
    val carbsG: Double = 35.0,
    val fatG: Double = 12.0,
    val ingredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val safetyNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ArenaProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val fitnessGoal: String = "build_muscle",
    val xp: Long = 0L,
    val level: Long = 1L,
    val streakDays: Long = 1L,
    val workoutsCount: Long = 0L,
    val latestMilestone: String = "Joined FitSphere Arena",
    val arenaVisible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// Domain / Catalog Models
data class ExerciseItem(
    val name: String,
    val durationSec: Int,
    val sets: Int,
    val reps: String,
    val restSec: Int,
    val difficulty: String,
    val targetMuscles: String,
    val equipment: String,
    val instructions: String,
    val videoUrl: String? = null,
    val formMistakes: List<String> = emptyList()
)

data class WorkoutProgram(
    val id: String,
    val title: String,
    val category: String,
    val difficulty: String,
    val durationMin: Int,
    val caloriesEst: Int,
    val equipment: String,
    val description: String,
    val exercises: List<ExerciseItem>,
    val videoUrl: String? = null
)

data class FoodCatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val cuisine: String,
    val vegetarian: Boolean,
    val vegan: Boolean,
    val servingDesc: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double
)

data class ProteinRecipe(
    val id: String,
    val title: String,
    val category: String,
    val prepMin: Int,
    val cookMin: Int,
    val difficulty: String,
    val proteinG: Double,
    val calories: Int,
    val carbsG: Double,
    val fatG: Double,
    val equipment: String,
    val ingredients: List<String>,
    val steps: List<String>,
    val safetyNote: String,
    val vegetarian: Boolean,
    val vegan: Boolean,
    val videoUrl: String? = null
)

data class ShakeIngredient(
    val id: String,
    val name: String,
    val quantityLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val substitution: String,
    val vegan: Boolean
)

data class RecoveryRoutine(
    val id: String,
    val title: String,
    val type: String,
    val durationMin: Int,
    val description: String,
    val steps: List<String>,
    val inhaleSec: Int = 0,
    val holdSec: Int = 0,
    val exhaleSec: Int = 0
)

data class QuestChallenge(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val target: Int,
    val current: Int,
    val xpReward: Int,
    val weekly: Boolean,
    val badgeName: String
)

data class ChatMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val streaming: Boolean = false
)

data class MealEstimate(
    val name: String,
    val servingDesc: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val fiberG: Double,
    val notes: String
)

data class GeneratedRoutine(
    val title: String,
    val category: String,
    val difficulty: String,
    val durationMin: Int,
    val caloriesEst: Int,
    val equipment: String,
    val exercises: List<ExerciseItem>
)

data class GeneratedRecipe(
    val title: String,
    val category: String,
    val prepMin: Int,
    val cookMin: Int,
    val proteinG: Double,
    val calories: Int,
    val carbsG: Double,
    val fatG: Double,
    val ingredients: List<String>,
    val steps: List<String>,
    val safetyNote: String,
    val videoUrl: String? = null
)

