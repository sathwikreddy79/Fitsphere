package com.example.data.export

import android.content.Context
import android.net.Uri
import com.example.data.model.DailyLog
import com.example.data.model.HabitItem
import com.example.data.model.MealLog
import com.example.data.model.PersonalRecord
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutLog
import java.io.OutputStreamWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object FitSphereCsvExporter {

    private const val HEADER =
        "record_type,date,title_or_name,category_or_type,primary_value,secondary_value,calories,protein_g,carbs_g,fat_g,details"

    fun buildWellnessCsv(
        profile: UserProfile,
        workouts: List<WorkoutLog>,
        meals: List<MealLog>,
        dailyLogs: List<DailyLog>,
        habits: List<HabitItem>,
        personalRecords: List<PersonalRecord>
    ): Pair<String, Int> {
        val lines = mutableListOf(HEADER)
        var rowCount = 0

        lines += csvRow(
            "profile",
            "",
            profile.displayName,
            profile.fitnessGoal,
            "${profile.weightKg} kg",
            "Level ${profile.level} (${profile.xp} XP)",
            profile.dailyCalorieTarget.toString(),
            profile.dailyProteinTargetG.toString(),
            "",
            "",
            "Activity=${profile.activityLevel}; Diet=${profile.dietPreference}; WaterTargetMl=${profile.dailyWaterTargetMl}"
        )
        rowCount++

        workouts.forEach { w ->
            lines += csvRow(
                "workout",
                w.dateKey,
                w.title,
                w.category,
                "${w.durationMin} min",
                w.difficulty,
                w.caloriesBurned.toString(),
                "",
                "",
                "",
                "Exercises=${w.exercisesCount}; Completed=${w.completed}${w.notes?.let { "; Notes=$it" }.orEmpty()}"
            )
            rowCount++
        }

        meals.forEach { m ->
            lines += csvRow(
                "meal",
                m.dateKey,
                m.name,
                m.mealType,
                m.servingDesc,
                if (m.aiEstimated) "AI Estimate" else "Logged",
                m.calories.toString(),
                m.proteinG.toString(),
                m.carbsG.toString(),
                m.fatG.toString(),
                "FiberG=${m.fiberG}"
            )
            rowCount++
        }

        dailyLogs.forEach { d ->
            lines += csvRow(
                "daily_log",
                d.dateKey,
                "Daily Readiness & Activity",
                d.readinessLabel,
                "Readiness ${d.readinessScore}%",
                "Steps=${d.stepsCount}; WaterMl=${d.waterMl}",
                "",
                "",
                "",
                "",
                "Sleep=${d.sleepQuality}/5; Energy=${d.energyLevel}/5; Mood=${d.moodScore}/5${d.weightKg?.let { "; WeightKg=$it" }.orEmpty()}"
            )
            rowCount++
        }

        personalRecords.forEach { pr ->
            lines += csvRow(
                "personal_record",
                "",
                pr.exerciseName,
                "PR",
                pr.valueDisplay,
                pr.unit,
                "",
                "",
                "",
                "",
                "Numeric=${pr.numericValue}"
            )
            rowCount++
        }

        habits.forEach { h ->
            lines += csvRow(
                "habit",
                "",
                h.title,
                h.category,
                "+${h.xpReward} XP",
                "",
                "",
                "",
                "",
                "",
                ""
            )
            rowCount++
        }

        return lines.joinToString(separator = "\n") to rowCount
    }

    suspend fun writeCsvToUri(
        context: Context,
        uri: Uri,
        csvContent: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val stream = context.contentResolver.openOutputStream(uri)
                ?: error("Unable to open destination file for writing")
            stream.use { out ->
                OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                    writer.write(csvContent)
                    writer.flush()
                }
            }
        }
    }

    private fun csvRow(vararg cells: String): String =
        cells.joinToString(separator = ",") { escapeCsv(it) }

    private fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
