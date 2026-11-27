package com.example.data.model

enum class AiVideoSubjectType(val label: String) {
    WORKOUT("Workout Exercise"),
    COOKING("Cooking & Protein Meal")
}

data class AiVideoPreset(
    val id: String,
    val title: String,
    val subjectType: AiVideoSubjectType,
    val category: String,
    val actionFocus: String,
    val safetyReviewHint: String
)

data class AiVideoCustomization(
    val gender: String = "Female",
    val appearance: String = "South Asian Athletic",
    val bodyType: String = "Lean & Toned",
    val fitnessLevel: String = "Intermediate",
    val outfit: String = "Black Performance Tank & Shorts",
    val environment: String = "Modern Dark Gym",
    val language: String = "English",
    val durationSeconds: Int = 6,
    val cameraAngle: String = "Side View"
) {
    fun summaryLabel(): String =
        "$gender • $bodyType • $environment • $cameraAngle • ${durationSeconds}s • $language"
}

data class AiActionPromptPlan(
    val actionPrompt: String,
    val techniqueSafetyReview: String,
    val subtitlesSteps: List<String>,
    val aspectRatio: String = "16:9"
)

data class AiGeneratedVideoRecord(
    val id: String,
    val title: String,
    val subjectType: String,
    val category: String,
    val actionPrompt: String,
    val techniqueSafetyReview: String,
    val subtitlesSteps: List<String>,
    val customizationSummary: String,
    val languageLabel: String,
    val cameraAngle: String,
    val durationSeconds: Int,
    val localMp4Path: String,
    val remoteVideoUri: String,
    val modelUsed: String,
    val createdAtMs: Long
)

enum class AiVideoGenerationStage {
    IDLE,
    BUILDING_PROMPT,
    SUBMITTING_JOB,
    RENDERING_VIDEO,
    DOWNLOADING_MP4,
    COMPLETED,
    ERROR
}

data class AiVideoGenerationState(
    val stage: AiVideoGenerationStage = AiVideoGenerationStage.IDLE,
    val progressFraction: Float = 0f,
    val statusMessage: String = "",
    val promptPlan: AiActionPromptPlan? = null,
    val activeRecord: AiGeneratedVideoRecord? = null,
    val errorMessage: String? = null
) {
    val isBusy: Boolean
        get() = stage in listOf(
            AiVideoGenerationStage.BUILDING_PROMPT,
            AiVideoGenerationStage.SUBMITTING_JOB,
            AiVideoGenerationStage.RENDERING_VIDEO,
            AiVideoGenerationStage.DOWNLOADING_MP4
        )
}

object AiVideoCatalogPresets {

    val workoutPresets: List<AiVideoPreset> = listOf(
        AiVideoPreset(
            id = "gen_pushups",
            title = "Push-ups",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Chest & Core",
            actionFocus = "Starts in rigid high plank, bends elbows 45 degrees lowering chest near floor, presses forcefully back up for 3 continuous crisp repetitions.",
            safetyReviewHint = "Neutral cervical spine, braced glutes, elbows tucked ~45° to protect shoulders."
        ),
        AiVideoPreset(
            id = "gen_squats",
            title = "Squats",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Legs & Glutes",
            actionFocus = "Stands shoulder-width, bends hips and knees descending to parallel depth with heels flat, drives upward to standing for 3 full reps.",
            safetyReviewHint = "Knees track over mid-foot without caving inward; neutral lumbar spine."
        ),
        AiVideoPreset(
            id = "gen_pullups",
            title = "Pull-ups",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Back & Lats",
            actionFocus = "Hangs from overhead pull-up bar with straight arms, pulls chest smoothly up above bar level, lowers under 3-second control and repeats.",
            safetyReviewHint = "Full scapular depression, zero kipping swing, full elbow extension at bottom."
        ),
        AiVideoPreset(
            id = "gen_bicep_curls",
            title = "Bicep curls",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Arms",
            actionFocus = "Holds pair of dumbbells at sides, keeps elbows pinned to torso, curls weights smoothly to shoulders, lowers slowly over 2 seconds across multiple reps.",
            safetyReviewHint = "Stable hips and wrists without swinging torso backward."
        ),
        AiVideoPreset(
            id = "gen_bench_press",
            title = "Bench press",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Chest & Triceps",
            actionFocus = "Lies flat on bench with feet planted, lowers barbell steadily to mid-chest with tucked elbows, presses bar upward to lockout across consecutive reps.",
            safetyReviewHint = "Shoulder blades retracted into bench, controlled bar path, wrists stacked over elbows."
        ),
        AiVideoPreset(
            id = "gen_deadlifts",
            title = "Deadlifts",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Posterior Chain",
            actionFocus = "Grips barbell over mid-foot with flat back, pushes floor away extending hips and knees cleanly to upright lockout, hinges bar back down and repeats.",
            safetyReviewHint = "Braced neutral back, bar stays close to shins without lumbar rounding."
        ),
        AiVideoPreset(
            id = "gen_lunges",
            title = "Lunges",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Legs & Balance",
            actionFocus = "Steps smoothly into deep forward/alternating lunges bending both knees to 90 degrees, drives through front heel back to tall standing continuously.",
            safetyReviewHint = "Upright torso, front shin nearly vertical, controlled soft back-knee drop."
        ),
        AiVideoPreset(
            id = "gen_planks",
            title = "Planks",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Core Stability",
            actionFocus = "Transitions from kneeling into forearm plank, braces abs and glutes with visible steady breathing, performs controlled plank shoulder-taps or leg-lifts.",
            safetyReviewHint = "Straight ear-shoulder-hip-ankle line without hip sag or piking."
        ),
        AiVideoPreset(
            id = "gen_yoga",
            title = "Yoga",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Mobility & Flow",
            actionFocus = "Flows seamlessly from Downward Dog through Plank into Cobra and Warrior pose with smooth breath-led transitions across the mat.",
            safetyReviewHint = "Joints stacked softly without hyperextension; unhurried nasal breathing."
        ),
        AiVideoPreset(
            id = "gen_jumping_jacks",
            title = "Jumping jacks",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Cardio HIIT",
            actionFocus = "Performs continuous rhythmic jumping jacks springing lightly on balls of feet while sweeping arms overhead and back to hips smoothly.",
            safetyReviewHint = "Soft knee bend on every landing to absorb impact evenly."
        ),
        AiVideoPreset(
            id = "gen_treadmill_running",
            title = "Treadmill running",
            subjectType = AiVideoSubjectType.WORKOUT,
            category = "Endurance Cardio",
            actionFocus = "Runs smoothly on moving treadmill belt with tall forward ankle lean, 90-degree arm swing, and quick mid-foot strides throughout the video.",
            safetyReviewHint = "Upright posture, eyes forward, landing cleanly under hips without over-striding."
        )
    )

    val cookingPresets: List<AiVideoPreset> = listOf(
        AiVideoPreset(
            id = "cook_wash_cut_veg",
            title = "Wash & Cut Fresh Vegetables",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Prep Basics",
            actionFocus = "Chef rinses colorful bell peppers, spinach, and tomatoes under running kitchen sink water, places them on clean cutting board, and dices evenly with claw-grip knife work.",
            safetyReviewHint = "Keep fingertips curled in claw grip; wash produce thoroughly before chopping."
        ),
        AiVideoPreset(
            id = "cook_cut_grill_chicken",
            title = "Cut, Season & Grill Chicken Breast",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Poultry Protein",
            actionFocus = "Chef trims raw chicken breast into uniform strips on cutting board, rubs spices and lemon oil, places chicken onto sizzling grill pan flipping golden strips with tongs.",
            safetyReviewHint = "Separate raw meat board from cooked tools; cook chicken thoroughly to 74°C (165°F)."
        ),
        AiVideoPreset(
            id = "cook_chicken_curry",
            title = "Cook Home-Style Chicken Curry",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Chicken Dish",
            actionFocus = "Chef sautes chopped onions in pan, sprinkles turmeric and garam masala spices, adds diced chicken pieces and tomato puree, stirring sizzling simmer in deep pot and ladling finished curry.",
            safetyReviewHint = "Bloom dry spices in medium heat without burning; simmer chicken to 74°C (165°F)."
        ),
        AiVideoPreset(
            id = "cook_cut_fish",
            title = "Prep, Cut & Sear Fish Fillet",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Seafood",
            actionFocus = "Chef portions fresh fish fillets cleanly on board, coats with turmeric and herbs, lays fillets gently in skillet watching edges crisp and flipping carefully with wide spatula.",
            safetyReviewHint = "Cook fish until opaque and flaky at 63°C (145°F); sanitize knife immediately after raw prep."
        ),
        AiVideoPreset(
            id = "cook_lean_meat",
            title = "Cut & Cook Lean Meat Skillet",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Lean Meat",
            actionFocus = "Chef slices lean meat strips, sears them in hot cast-iron pan with diced sweet potatoes and peppers, tossing spices and plating hot.",
            safetyReviewHint = "Ensure lean ground/sliced meat browns evenly to safe internal temp (71°C / 160°F)."
        ),
        AiVideoPreset(
            id = "cook_eggs",
            title = "Crack, Beat & Cook Protein Eggs",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Eggs",
            actionFocus = "Chef cracks fresh eggs sharply into glass mixing bowl, whisks briskly with fork until frothy, pours into non-stick pan over sauteed spinach, folds and plates omelette.",
            safetyReviewHint = "Wash hands after handling raw egg shells; cook until whites and yolks are fully set."
        ),
        AiVideoPreset(
            id = "cook_paneer_meal",
            title = "Crumble, Spice & Saute Paneer Bhurji",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Vegetarian Paneer",
            actionFocus = "Chef crumbles fresh white paneer block into bowl, tosses with cumin, onions, tomatoes, and spices in wide sizzling pan, stirs with wooden spatula and serves warm.",
            safetyReviewHint = "Keep heat medium so paneer stays soft and moist without scorching dairy."
        ),
        AiVideoPreset(
            id = "cook_dal_soy",
            title = "Cook Spiced Dal & Soya Chunks Bowl",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Plant Protein",
            actionFocus = "Chef rinses lentils and squeezes boiled soya chunks into bowl, stirs rich masala in pan, combines both protein sources cleanly and garnishes with fresh coriander before serving.",
            safetyReviewHint = "Boil and rinse dry soya chunks cleanly before cooking; rinse lentils thoroughly."
        ),
        AiVideoPreset(
            id = "cook_protein_shake",
            title = "Make & Blend Banana Peanut Protein Shake",
            subjectType = AiVideoSubjectType.COOKING,
            category = "Protein Shakes",
            actionFocus = "Human athlete pours chilled milk into clear blender jar, drops sliced banana, scoops peanut butter and protein powder, presses blend watching swirl smooth, and pours frothy shake into glass.",
            safetyReviewHint = "Pour liquid before powder so blades spin cleanly; rinse blender promptly after serving."
        )
    )

    val genders = listOf("Female", "Male")
    val appearances = listOf("South Asian Athletic", "East Asian Fit", "Black / Afro-Athletic", "Mediterranean", "Fair Athletic")
    val bodyTypes = listOf("Lean & Toned", "Athletic Muscular", "Power Build", "Slim Endurance", "Everyday Beginner")
    val fitnessLevels = listOf("Beginner", "Intermediate", "Advanced")
    val outfits = listOf(
        "Black Performance Tank & Shorts",
        "Fitted Athletic Hoodie & Joggers",
        "Dark T-Shirt & Canvas Chef Apron",
        "Crisp Culinary Jacket & Apron"
    )
    val environments = listOf(
        "Modern Dark Gym",
        "Bright Home Living Room",
        "Warm Culinary Kitchen",
        "Minimalist Yoga Studio"
    )
    val cameraAngles = listOf("Side View", "Front View", "Close-Up", "45° Dynamic Angle")
    val durations = listOf(4, 6, 8)
    val languages = listOf("English", "Hindi (हिन्दी)", "Telugu (తెలుగు)")
}
