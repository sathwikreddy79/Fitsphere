package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.AiActionPromptPlan
import com.example.data.model.AiVideoCatalogPresets
import com.example.data.model.AiVideoCustomization
import com.example.data.model.AiVideoSubjectType
import com.example.data.model.ChatMessage
import com.example.data.model.ExerciseItem
import com.example.data.model.GeneratedRecipe
import com.example.data.model.GeneratedRoutine
import com.example.data.model.MealEstimate
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "FitSphereAiRepo"
private const val GENERAL_MODEL = "gemini-3.8-flash"
private const val FAST_MODEL = "gemini-3.5-flash-lite"
private const val AI_TIMEOUT_MS = 60_000L

class FitSphereAiRepository {

    // Fast QA model without Google Search tool
    private val fastQaModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL,
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 1000
            },
            systemInstruction = content {
                text(
                    "You are FitSphere AI, a knowledgeable fitness, biomechanics, cooking, supplement, and nutrition coach. " +
                        "Give thorough, clear, well-structured answers covering every part of the user's question in simple, practical language. " +
                        "Skip empty filler and never diagnose medical conditions or guarantee outcomes."
                )
            }
        )
    }

    // Longer planning & batch QA model without Google Search tool
    private val generalModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GENERAL_MODEL,
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 1000
            },
            systemInstruction = content {
                text(
                    "You are FitSphere AI, a thorough fitness, movement, recovery, and nutrition companion. " +
                        "Answer accurately using clear bullet points and simple language. " +
                        "Never diagnose medical conditions, prescribe treatments, or promise guaranteed weight-loss/medical outcomes."
                )
            }
        )
    }

    private val mealSchema = Schema.obj(
        properties = mapOf(
            "name" to Schema.string(description = "Concise food or meal name"),
            "servingDesc" to Schema.string(description = "Estimated portion size"),
            "calories" to Schema.integer(description = "Estimated total kilocalories"),
            "proteinG" to Schema.double(description = "Estimated protein in grams"),
            "carbsG" to Schema.double(description = "Estimated carbohydrates in grams"),
            "fatG" to Schema.double(description = "Estimated fat in grams"),
            "fiberG" to Schema.double(description = "Estimated dietary fiber in grams"),
            "notes" to Schema.string(description = "Brief note clarifying these are approximate nutrition estimates")
        )
    )

    private val mealEstimatorModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL,
            generationConfig = generationConfig {
                temperature = 0.2f
                maxOutputTokens = 1000
                responseMimeType = "application/json"
                responseSchema = mealSchema
            }
        )
    }

    private val routineSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Workout routine title"),
            "category" to Schema.string(description = "One of: gym, home, bodyweight, dumbbell, strength, cardio, hiit, yoga, stretching, mobility"),
            "difficulty" to Schema.string(description = "One of: beginner, intermediate, advanced"),
            "durationMin" to Schema.integer(description = "Total routine duration in minutes"),
            "caloriesEst" to Schema.integer(description = "Approximate energy burn estimate"),
            "equipment" to Schema.string(description = "Required equipment summary"),
            "exercises" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(),
                        "durationSec" to Schema.integer(),
                        "sets" to Schema.integer(),
                        "reps" to Schema.string(),
                        "restSec" to Schema.integer(),
                        "difficulty" to Schema.string(),
                        "targetMuscles" to Schema.string(),
                        "equipment" to Schema.string(),
                        "instructions" to Schema.string()
                    )
                )
            )
        )
    )

    private val routineModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL,
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 1000
                responseMimeType = "application/json"
                responseSchema = routineSchema
            }
        )
    }

    private val recipeSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(),
            "category" to Schema.string(),
            "prepMin" to Schema.integer(),
            "cookMin" to Schema.integer(),
            "proteinG" to Schema.double(),
            "calories" to Schema.integer(),
            "carbsG" to Schema.double(),
            "fatG" to Schema.double(),
            "ingredients" to Schema.array(items = Schema.string()),
            "steps" to Schema.array(items = Schema.string()),
            "safetyNote" to Schema.string(description = "Food hygiene, safe cooking temperature, and allergen reminder")
        )
    )

    private val recipeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL,
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 1000
                responseMimeType = "application/json"
                responseSchema = recipeSchema
            }
        )
    }

    private val videoPromptSchema = Schema.obj(
        properties = mapOf(
            "actionPrompt" to Schema.string(
                description = "Detailed photorealistic live-action Veo video prompt showing a real human physically performing every continuous movement from start to finish"
            ),
            "techniqueSafetyReview" to Schema.string(
                description = "Concise biomechanics posture or food hygiene/temperature safety check verified for this prompt"
            ),
            "subtitlesSteps" to Schema.array(
                items = Schema.string(description = "Short timed subtitle step cue in the requested language")
            )
        )
    )

    private val videoPromptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FAST_MODEL,
            generationConfig = generationConfig {
                temperature = 0.25f
                maxOutputTokens = 1000
                responseMimeType = "application/json"
                responseSchema = videoPromptSchema
            }
        )
    }

    /**
     * Pre-initializes lazy Gemini client objects off the main thread so the very first user tap has zero setup lag.
     */
    fun warmUp() {
        try {
            fastQaModel
            generalModel
            mealEstimatorModel
            routineModel
            recipeModel
            videoPromptModel
        } catch (e: Exception) {
            Log.w(TAG, "AI client warmUp skipped: ${e.message}")
        }
    }

    suspend fun generateAiVideoActionPlan(
        subjectType: AiVideoSubjectType,
        subjectName: String,
        customDetails: String,
        customization: AiVideoCustomization
    ): AiActionPromptPlan = withContext(Dispatchers.IO) {
        val fallback = buildDeterministicActionPromptPlan(subjectType, subjectName, customDetails, customization)
        try {
            val subjectKind = if (subjectType == AiVideoSubjectType.WORKOUT) {
                "photorealistic fitness trainer performing continuous multi-rep exercise"
            } else {
                "photorealistic human chef physically preparing, cutting, seasoning, cooking, or blending food"
            }
            val prompt = """
                Create an ultra-detailed Veo text-to-video prompt (90-140 words) for a $subjectKind.
                Subject: "$subjectName" ${if (customDetails.isNotBlank()) "($customDetails)" else ""}
                Human Subject: ${customization.gender}, ${customization.appearance}, ${customization.bodyType} build, ${customization.fitnessLevel} fitness level, wearing ${customization.outfit}.
                Setting & Camera: ${customization.environment}, ${customization.cameraAngle}, cinematic realistic studio lighting, crisp natural skin texture and clothing physics.
                Motion Rules (CRITICAL):
                - The human MUST visibly move continuously throughout the entire ${customization.durationSeconds}-second clip — NEVER a static pose or talking-only head.
                - For workouts: show exact starting posture -> full eccentric/concentric movement -> multiple natural repetitions -> controlled finishing posture.
                - For cooking: show real realistic hand movements, kitchen utensils, washing/cutting/cracking/mixing/stirring/cooking/blending actions in progress.
                - Real photorealistic live-action camera footage only (no cartoon, no anime, no 3D CGI avatar, no overlays/watermarks).
                Also provide:
                - techniqueSafetyReview: 1 crisp sentence reviewing safe joint alignment or food-hygiene temperature safety.
                - subtitlesSteps: 4 concise step-by-step subtitle lines written in ${customization.language}.
            """.trimIndent()

            val response = withTimeout(AI_TIMEOUT_MS) { videoPromptModel.generateContent(prompt) }
            val raw = response.text ?: return@withContext fallback
            val json = JSONObject(raw)
            val actionPrompt = json.optString("actionPrompt", "").trim()
            val review = json.optString("techniqueSafetyReview", "").trim()
            val subsArr = json.optJSONArray("subtitlesSteps")
            val subtitles = buildList {
                if (subsArr != null) {
                    for (i in 0 until subsArr.length()) {
                        val line = subsArr.optString(i, "").trim()
                        if (line.isNotBlank()) add(line)
                    }
                }
            }
            if (actionPrompt.length < 40) return@withContext fallback
            AiActionPromptPlan(
                actionPrompt = actionPrompt,
                techniqueSafetyReview = review.ifBlank { fallback.techniqueSafetyReview },
                subtitlesSteps = subtitles.ifEmpty { fallback.subtitlesSteps },
                aspectRatio = "16:9"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Using deterministic action prompt builder fallback: ${e.message}")
            fallback
        }
    }

    companion object {
        fun buildDeterministicActionPromptPlan(
            subjectType: AiVideoSubjectType,
            subjectName: String,
            customDetails: String,
            customization: AiVideoCustomization
        ): AiActionPromptPlan {
            val allPresets = AiVideoCatalogPresets.workoutPresets + AiVideoCatalogPresets.cookingPresets
            val matched = allPresets.firstOrNull { it.title.equals(subjectName.trim(), ignoreCase = true) }
            val motionCore = matched?.actionFocus ?: if (subjectType == AiVideoSubjectType.WORKOUT) {
                "Performs $subjectName continuously with clean starting stance, smooth full-range concentric and eccentric repetitions, controlled breathing, and crisp finishing control."
            } else {
                "Visibly prepares $subjectName step by step using realistic hand movements, utensils, chopping/mixing/cooking actions, and clean plating."
            }
            val extraNote = if (customDetails.isNotBlank()) " Focus: ${customDetails.trim()}." else ""

            val actionPrompt = buildString {
                append("Photorealistic live-action 4K footage, ${customization.cameraAngle}, ")
                append("real ${customization.appearance} ${customization.gender.lowercase()} ")
                append(if (subjectType == AiVideoSubjectType.WORKOUT) "fitness trainer" else "chef")
                append(" with a ${customization.bodyType.lowercase()} build (${customization.fitnessLevel} level), ")
                append("wearing ${customization.outfit}, inside a well-lit ${customization.environment}. ")
                append("Continuous natural full-body motion across the entire ${customization.durationSeconds}-second shot: ")
                append(motionCore)
                append(extraNote)
                append(" Realistic skin texture, natural muscle/garment physics, smooth fluid camera stability, no cartoon look, no static posing, no text overlays.")
            }

            val safety = matched?.safetyReviewHint ?: if (subjectType == AiVideoSubjectType.WORKOUT) {
                "Biomechanics verified: neutral spine, controlled rep cadence, and stable joint tracking."
            } else {
                "Kitchen hygiene verified: clean prep surfaces, safe utensil handling, and proper cooking heat."
            }

            val subtitles = buildLocalizedSubtitles(subjectType, subjectName, customization.language, motionCore, safety)

            return AiActionPromptPlan(
                actionPrompt = actionPrompt,
                techniqueSafetyReview = safety,
                subtitlesSteps = subtitles,
                aspectRatio = "16:9"
            )
        }

        private fun buildLocalizedSubtitles(
            subjectType: AiVideoSubjectType,
            subjectName: String,
            language: String,
            motionCore: String,
            safety: String
        ): List<String> {
            return when {
                language.contains("Hindi", ignoreCase = true) || language.contains("हिन्दी") -> {
                    if (subjectType == AiVideoSubjectType.WORKOUT) {
                        listOf(
                            "1. सही शुरुआती स्थिति: $subjectName के लिए शरीर सीधा और कोर मजबूत रखें।",
                            "2. नियंत्रित गति: बिना झटके के पूरा दोहराव (rep) स्वाभाविक रूप से करें।",
                            "3. सांस और सुरक्षा: नीचे जाते समय सांस लें, ऊपर आते समय छोड़ें। $safety",
                            "4. अंतिम नियंत्रण: सही मुद्रा के साथ अगला दोहराव जारी रखें।"
                        )
                    } else {
                        listOf(
                            "1. तैयारी: $subjectName के लिए ताज़ी सामग्री धोकर और काटकर तैयार करें।",
                            "2. पकाने की प्रक्रिया: बर्तन में मसाले और सामग्री मिलाकर मध्यम आंच पर पकाएं।",
                            "3. स्वच्छता और सुरक्षा: $safety",
                            "4. परोसना: तैयार हाई-प्रोटीन डिश या शेक को साफ बर्तन में परोसें।"
                        )
                    }
                }
                language.contains("Telugu", ignoreCase = true) || language.contains("తెలుగు") -> {
                    if (subjectType == AiVideoSubjectType.WORKOUT) {
                        listOf(
                            "1. ప్రారంభ భంగిమ: $subjectName కోసం వెన్నెముక నిటారుగా ఉంచి కోర్ బిగించండి.",
                            "2. పూర్తి కదలిక: నియంత్రణతో పూర్తి శ్రేణి వ్యాయామం సహజంగా చేయండి.",
                            "3. శ్వాస & భద్రత: సరైన శ్వాసతో చేయండి. $safety",
                            "4. ముగింపు నియంత్రణ: కీళ్లను స్థిరంగా ఉంచుతూ తదుపరి రిపీట్ చేయండి."
                        )
                    } else {
                        listOf(
                            "1. తయారీ: $subjectName కోసం పదార్థాలను శుభ్రంగా కడిగి కట్ చేయండి.",
                            "2. వంట విధానం: పాత్రలో మసాలాలు, పదార్థాలు కలిపి సరైన వేడిపై వండండి.",
                            "3. భద్రతా సూచన: $safety",
                            "4. వడ్డించడం: తయారైన హై-ప్రోటీన్ ఆహారాన్ని గిన్నె లేదా గ్లాసులోకి వడ్డించండి."
                        )
                    }
                }
                else -> {
                    if (subjectType == AiVideoSubjectType.WORKOUT) {
                        listOf(
                            "1. Starting Setup: Align posture cleanly for $subjectName and brace your core.",
                            "2. Full Movement: $motionCore",
                            "3. Breathing & Form Check: $safety",
                            "4. Controlled Finish: Maintain tension cleanly into the next natural repetition."
                        )
                    } else {
                        listOf(
                            "1. Ingredient Prep: Wash, measure, and chop items cleanly for $subjectName.",
                            "2. Active Action: $motionCore",
                            "3. Hygiene & Heat Safety: $safety",
                            "4. Finish & Serve: Plate hot or pour smoothie cleanly ready to log macros."
                        )
                    }
                }
            }
        }
    }

    private suspend fun collectTextStream(
        streamFlow: Flow<GenerateContentResponse>,
        emptyErrorMessage: String,
        emitText: suspend (String) -> Unit
    ) {
        val accumulated = StringBuilder()
        withTimeout(AI_TIMEOUT_MS) {
            streamFlow.collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    accumulated.append(part)
                    emitText(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException(emptyErrorMessage)
        }
    }

    fun streamCoachChat(
        history: List<ChatMessage>,
        userPrompt: String,
        userContext: String
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(6).map { msg ->
            content(if (msg.fromUser) "user" else "model") { text(msg.text) }
        }
        val chat = fastQaModel.startChat(history = chatHistory)
        val fullPrompt = "Context: $userContext\nAnswer all aspects clearly in structured bullet points: $userPrompt"
        collectTextStream(
            streamFlow = chat.sendMessageStream(fullPrompt),
            emptyErrorMessage = "AI Coach returned an empty response."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun streamVideoAssistantQuestion(
        history: List<ChatMessage>,
        question: String,
        demoTitle: String,
        demoType: String,
        currentStep: String,
        language: String,
        extraDetails: String
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(4).map { msg ->
            content(if (msg.fromUser) "user" else "model") { text(msg.text) }
        }
        val chat = fastQaModel.startChat(history = chatHistory)
        val prompt = """
            Video Learning Assistant ($demoType): "$demoTitle"
            Current Step: "$currentStep"
            Details: $extraDetails
            Respond in $language using simple, beginner-friendly language.
            Include exact posture/hand/cooking guidance, common mistakes to avoid, and direct answer to:
            "$question"
        """.trimIndent()
        collectTextStream(
            streamFlow = chat.sendMessageStream(prompt),
            emptyErrorMessage = "Video assistant returned an empty response."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun streamBatchQa(
        questions: List<String>,
        modeLabel: String,
        userContext: String
    ): Flow<String> = flow {
        val numbered = questions.mapIndexed { idx, q -> "${idx + 1}. $q" }.joinToString("\n")
        val prompt = """
            Role: $modeLabel
            User Context: $userContext
            Answer ALL ${questions.size} questions below completely and accurately in one response.
            Format as Q1, Q2, ... giving practical actionable steps and tips for every question:
            $numbered
        """.trimIndent()
        collectTextStream(
            streamFlow = generalModel.generateContentStream(prompt),
            emptyErrorMessage = "AI returned an empty FAQ batch response."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun streamBlueprint(profile: UserProfile): Flow<String> = flow {
        val prompt = """
            Create a crisp, actionable, non-medical wellness blueprint ("My Blueprint"):
            - Goal: ${profile.fitnessGoal}, Level: ${profile.activityLevel}, Age: ${profile.ageRange}
            - Diet: ${profile.dietPreference} (${profile.cuisinePreference})
            - Equipment: ${profile.equipment.joinToString(", ").ifBlank { "Bodyweight" }}
            - Styles: ${profile.workoutPreferences.joinToString(", ").ifBlank { "Balanced" }}
            - Schedule: ${profile.dailyScheduleNote}; Sleep: ${profile.sleepRoutineNote} (${profile.sleepTargetHours}h)
            - Targets: ${profile.dailyCalorieTarget} kcal, ${profile.dailyProteinTargetG}g protein, ${profile.dailyWaterTargetMl}ml water

            Format into 4 brief bulleted sections:
            1. Weekly Training Rhythm
            2. Nutrition & Protein Strategy
            3. Hydration & Sleep Anchors
            4. Daily Habit Focus
            End with a 1-line non-medical disclaimer.
        """.trimIndent()
        collectTextStream(
            streamFlow = generalModel.generateContentStream(prompt),
            emptyErrorMessage = "AI returned an empty blueprint."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun streamWeeklySchedule(profile: UserProfile): Flow<String> = flow {
        val prompt = """
            Build a concise 7-day workout & recovery plan (Day 1 to Day 7) for ${profile.activityLevel} level, goal ${profile.fitnessGoal}.
            Equipment: ${profile.equipment.joinToString(", ").ifBlank { "Bodyweight" }}.
            Preferred: ${profile.workoutPreferences.joinToString(", ").ifBlank { "Strength, Cardio" }}.
            Include 1-2 active recovery days. Keep each day to 1-2 crisp lines.
        """.trimIndent()
        collectTextStream(
            streamFlow = generalModel.generateContentStream(prompt),
            emptyErrorMessage = "Empty weekly schedule response."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    suspend fun generateCustomRoutine(
        durationMin: Int,
        equipment: String,
        level: String,
        goal: String,
        environment: String,
        workoutType: String
    ): Result<GeneratedRoutine> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Fast $durationMin-min $workoutType routine. Env: $environment, Equip: $equipment, Level: $level, Goal: $goal.
                3 to 5 exercises with clear concise form instructions, sets, reps, restSec, and targetMuscles.
            """.trimIndent()
            val response = withTimeout(AI_TIMEOUT_MS) { routineModel.generateContent(prompt) }
            val raw = response.text ?: return@withContext Result.failure(IllegalStateException("Empty routine JSON."))
            val json = JSONObject(raw)
            val exArray = json.getJSONArray("exercises")
            val exercises = (0 until exArray.length()).map { i ->
                val obj = exArray.getJSONObject(i)
                ExerciseItem(
                    name = obj.optString("name", "Exercise ${i + 1}"),
                    durationSec = obj.optInt("durationSec", 45).coerceIn(15, 600),
                    sets = obj.optInt("sets", 3).coerceIn(1, 10),
                    reps = obj.optString("reps", "12 reps"),
                    restSec = obj.optInt("restSec", 45).coerceIn(10, 180),
                    difficulty = obj.optString("difficulty", level),
                    targetMuscles = obj.optString("targetMuscles", "Full Body"),
                    equipment = obj.optString("equipment", equipment),
                    instructions = obj.optString("instructions", "Perform with controlled form.")
                )
            }
            Result.success(
                GeneratedRoutine(
                    title = json.optString("title", "$durationMin-Min $workoutType Session"),
                    category = json.optString("category", workoutType.lowercase()).lowercase(),
                    difficulty = json.optString("difficulty", level.lowercase()).lowercase(),
                    durationMin = json.optInt("durationMin", durationMin).coerceIn(5, 120),
                    caloriesEst = json.optInt("caloriesEst", durationMin * 7).coerceIn(20, 1500),
                    equipment = json.optString("equipment", equipment),
                    exercises = exercises
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Routine generator timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Routine generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun estimateMealFromText(description: String): Result<MealEstimate> = withContext(Dispatchers.IO) {
        try {
            val prompt = "Estimate approximate calories & macros for: \"$description\"."
            val response = withTimeout(AI_TIMEOUT_MS) { mealEstimatorModel.generateContent(prompt) }
            val raw = response.text ?: return@withContext Result.failure(IllegalStateException("Empty meal estimate."))
            Result.success(parseMealJson(raw))
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Meal estimation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Meal text estimation failed", e)
            Result.failure(e)
        }
    }

    suspend fun estimateMealFromBitmap(bitmap: Bitmap): Result<MealEstimate> = withContext(Dispatchers.IO) {
        try {
            val response = withTimeout(AI_TIMEOUT_MS) {
                mealEstimatorModel.generateContent(
                    content {
                        image(bitmap)
                        text("Identify the food in this photo and give approximate servingDesc, calories, proteinG, carbsG, fatG, fiberG. Note it is an estimate.")
                    }
                )
            }
            val raw = response.text ?: return@withContext Result.failure(IllegalStateException("Empty photo estimate."))
            Result.success(parseMealJson(raw))
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Food photo analysis timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Meal photo estimation failed", e)
            Result.failure(e)
        }
    }

    private fun parseMealJson(raw: String): MealEstimate {
        val json = JSONObject(raw)
        return MealEstimate(
            name = json.optString("name", "Estimated Meal"),
            servingDesc = json.optString("servingDesc", "1 serving"),
            calories = json.optInt("calories", 300).coerceIn(0, 5000),
            proteinG = json.optDouble("proteinG", 15.0).coerceIn(0.0, 500.0),
            carbsG = json.optDouble("carbsG", 35.0).coerceIn(0.0, 800.0),
            fatG = json.optDouble("fatG", 10.0).coerceIn(0.0, 400.0),
            fiberG = json.optDouble("fiberG", 4.0).coerceIn(0.0, 200.0),
            notes = json.optString("notes", "Approximate AI nutrition estimate.")
        )
    }

    suspend fun generateProteinRecipe(
        ingredientsInput: String,
        dietPref: String,
        goal: String,
        maxCookMin: Int,
        equipment: String
    ): Result<GeneratedRecipe> = withContext(Dispatchers.IO) {
        try {
            val prompt = """
                Healthy high-protein recipe using: "$ingredientsInput". Diet: $dietPref, Goal: $goal, Max time: ${maxCookMin}m, Equip: $equipment.
                Use safe cooking methods and include safe internal temperatures & food hygiene tips in safetyNote.
            """.trimIndent()
            val response = withTimeout(AI_TIMEOUT_MS) { recipeModel.generateContent(prompt) }
            val raw = response.text ?: return@withContext Result.failure(IllegalStateException("Empty recipe response."))
            val json = JSONObject(raw)
            val ingArr = json.getJSONArray("ingredients")
            val stepsArr = json.getJSONArray("steps")
            Result.success(
                GeneratedRecipe(
                    title = json.optString("title", "AI High-Protein Meal"),
                    category = json.optString("category", "Custom"),
                    prepMin = json.optInt("prepMin", 10).coerceIn(0, 120),
                    cookMin = json.optInt("cookMin", 15).coerceIn(0, 180),
                    proteinG = json.optDouble("proteinG", 30.0).coerceIn(0.0, 300.0),
                    calories = json.optInt("calories", 420).coerceIn(0, 3000),
                    carbsG = json.optDouble("carbsG", 35.0).coerceIn(0.0, 500.0),
                    fatG = json.optDouble("fatG", 12.0).coerceIn(0.0, 200.0),
                    ingredients = (0 until ingArr.length()).map { ingArr.getString(it) },
                    steps = (0 until stepsArr.length()).map { stepsArr.getString(it) },
                    safetyNote = json.optString("safetyNote", "Cook meats/eggs thoroughly and wash hands after raw prep. Values are estimates.")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Result.failure(Exception("Recipe generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Recipe generation failed", e)
            Result.failure(e)
        }
    }

    fun streamProgressInsights(summaryStats: String): Flow<String> = flow {
        val prompt = """
            Analyze these activity stats and give 4 concise, encouraging, non-medical coaching bullets:
            $summaryStats
        """.trimIndent()
        collectTextStream(
            streamFlow = fastQaModel.generateContentStream(prompt),
            emptyErrorMessage = "Empty progress insight."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun streamShoppingAssistant(
        history: List<ChatMessage>,
        userQuestion: String,
        catalogSummary: String,
        userNutritionContext: String
    ): Flow<String> = flow {
        val chatHistory = history.takeLast(4).map { msg ->
            content(if (msg.fromUser) "user" else "model") { text(msg.text) }
        }
        val chat = fastQaModel.startChat(history = chatHistory)
        val prompt = """
            User & Macros: $userNutritionContext
            Catalog:
            $catalogSummary
            Rules: Compare real catalog items by protein/serving, ingredients, allergens, ₹ price & ₹/g protein. Suggest whole-food alternatives too. No medical claims; note hydration for creatine. Max 4 crisp bullets.
            Question: $userQuestion
        """.trimIndent()
        collectTextStream(
            streamFlow = chat.sendMessageStream(prompt),
            emptyErrorMessage = "Shopping assistant returned an empty response."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)

    fun streamStoreRecommendation(
        userNutritionContext: String,
        catalogSummary: String
    ): Flow<String> = flow {
        val prompt = """
            User & protein gap: $userNutritionContext
            Catalog:
            $catalogSummary
            Recommend 2 optional balanced whole-food meals + 1 optional supplement/bundle matching diet & allergies. Whole foods first. Max 4 crisp bullets.
        """.trimIndent()
        collectTextStream(
            streamFlow = fastQaModel.generateContentStream(prompt),
            emptyErrorMessage = "Store recommendation returned empty."
        ) { emit(it) }
    }.flowOn(Dispatchers.IO)
}
