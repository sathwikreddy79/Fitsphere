package com.example.data.catalog

import com.example.data.model.ExerciseItem
import com.example.data.model.FoodCatalogItem
import com.example.data.model.ProteinRecipe
import com.example.data.model.RecoveryRoutine
import com.example.data.model.ShakeIngredient
import com.example.data.model.WorkoutProgram

object FitSphereCatalog {

    val workoutCategories = listOf(
        "All", "gym", "home", "bodyweight", "dumbbell",
        "strength", "cardio", "hiit", "yoga", "stretching", "mobility"
    )

    val workoutPrograms: List<WorkoutProgram> = listOf(
        WorkoutProgram(
            id = "wp_hypertrophy_gym",
            title = "Neon Iron Push & Pull",
            category = "gym",
            difficulty = "intermediate",
            durationMin = 45,
            caloriesEst = 360,
            equipment = "Barbell, Dumbbells, Cable Machine",
            description = "Balanced upper-body hypertrophy session targeting chest, back, and shoulders with controlled tempo.",
            exercises = listOf(
                ExerciseItem(
                    "Incline Dumbbell Press", 60, 4, "8-10 reps", 75, "intermediate",
                    "Upper Chest, Front Delts", "Dumbbells",
                    "Set bench to 30 degrees and plant feet firmly. Pull shoulder blades down and back against the pad. Lower dumbbells slowly over 3 seconds toward upper chest keeping elbows at 45 degrees. Press smoothly up as you exhale without clanking weights.",
                    formMistakes = listOf("Flaring elbows out to 90 degrees stressing shoulders", "Bouncing weights off chest or lifting hips off bench")
                ),
                ExerciseItem(
                    "Pull-Ups (Assisted or Bodyweight)", 55, 4, "6-10 reps", 75, "intermediate",
                    "Lats, Mid-Back, Biceps", "Pull-Up Bar",
                    "Grip bar slightly wider than shoulder width with straight arms. Depress shoulder blades down before bending elbows. Pull chest toward bar while exhaling and keeping ribs tucked. Lower slowly under full control to a dead hang.",
                    formMistakes = listOf("Kipping or swinging legs for momentum", "Shrugging shoulders up into ears at the top")
                ),
                ExerciseItem(
                    "Seated Dumbbell Shoulder Press", 50, 3, "10 reps", 60, "intermediate",
                    "Shoulders, Triceps", "Dumbbells",
                    "Sit tall with core braced and dumbbells at ear height. Keep forearms vertical and elbows slightly ahead of torso. Press weights overhead on exhale until arms lock without shrugging. Lower gently to ear level keeping spine neutral.",
                    formMistakes = listOf("Over-arching lower back to push heavy weight", "Dropping elbows lower than shoulder line too fast")
                ),
                ExerciseItem(
                    "Standing Dumbbell Bicep Curls", 45, 3, "12 reps", 45, "beginner",
                    "Biceps, Forearms", "Dumbbells",
                    "Stand hip-width apart with dumbbells at sides, palms forward. Pin elbows softly against your ribs. Curl weights smoothly while exhaling and squeezing biceps at the top. Lower over 2 seconds to full arm extension.",
                    formMistakes = listOf("Swinging hips forward to heave dumbbells up", "Letting elbows drift far forward instead of staying tucked")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_home_ignite",
            title = "Home Full-Body Ignite",
            category = "home",
            difficulty = "beginner",
            durationMin = 25,
            caloriesEst = 220,
            equipment = "Mat only",
            description = "Zero-equipment living-room circuit designed to build total-body tone and aerobic stamina.",
            exercises = listOf(
                ExerciseItem(
                    "Tempo Bodyweight Squats", 45, 3, "15 reps", 30, "beginner",
                    "Quads, Glutes", "None",
                    "Stand shoulder-width with toes slightly turned out and chest proud. Brace abs, inhale, and sit hips back and down as if into a chair. Descend until thighs reach parallel with knees tracking over middle toes. Drive through mid-foot and exhale to stand tall.",
                    formMistakes = listOf("Letting knees cave inward toward each other", "Lifting heels off the floor at the bottom")
                ),
                ExerciseItem(
                    "Standard or Knee Push-Ups", 45, 3, "10-12 reps", 30, "beginner",
                    "Chest, Triceps, Core", "None",
                    "Place hands just outside shoulders forming a straight line from head to heels or knees. Screw palms gently into the floor and brace glutes and core. Lower chest to an inch above the floor on inhale with elbows at 45 degrees. Exhale and press floor away cleanly.",
                    formMistakes = listOf("Letting lower back and hips sag toward the mat", "Flaring elbows straight out into a T-shape")
                ),
                ExerciseItem(
                    "Alternating Forward & Reverse Lunges", 50, 3, "12 each leg", 30, "beginner",
                    "Glutes, Hamstrings, Quads", "None",
                    "Stand tall with hands on hips and core engaged. Step cleanly back and lower back knee gently toward the floor keeping front shin upright. Keep front heel grounded and torso tall. Push firmly through the front heel on exhale to return to start.",
                    formMistakes = listOf("Stepping on a narrow tightrope causing wobbling", "Letting front knee collapse inward past the big toe")
                ),
                ExerciseItem(
                    "Forearm Plank Hold", 40, 3, "40 sec", 30, "beginner",
                    "Deep Core, Shoulders", "Mat",
                    "Align elbows directly beneath shoulders with forearms parallel. Tuck pelvis slightly, squeeze glutes, and push floor away through forearms. Breathe steadily through nose and mouth without holding your breath. Finish by lowering knees gently with spine neutral.",
                    formMistakes = listOf("Piking hips too high or dropping belly toward floor", "Holding breath and tensing neck muscles")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_bodyweight_calisthenics",
            title = "Calisthenics Core & Control",
            category = "bodyweight",
            difficulty = "intermediate",
            durationMin = 30,
            caloriesEst = 270,
            equipment = "Pull-Up Bar / Bodyweight",
            description = "Progressive bodyweight strength flow building relative power, pull-ups, push-ups, and core stability.",
            exercises = listOf(
                ExerciseItem(
                    "Classic Chest Push-Ups", 45, 4, "12-15 reps", 45, "beginner",
                    "Chest, Shoulders, Triceps", "Bodyweight",
                    "Hands stacked under shoulders, fingers spread wide for stability. Maintain rigid plank tension from neck through ankles. Lower chest smoothly with elbows tucked 45 degrees on inhale. Press smoothly back to locked arms without dropping head.",
                    formMistakes = listOf("Leading with chin instead of chest", "Cutting range of motion halfway down")
                ),
                ExerciseItem(
                    "Strict Pull-Ups & Negative Control", 50, 4, "6-8 reps", 60, "intermediate",
                    "Lats, Upper Back, Core", "Pull-Up Bar",
                    "Start in an active hang with shoulders pulled away from ears. Engage lats and pull elbows smoothly down toward your ribs. Clear chin above bar while exhaling cleanly. Control a slow 3-second descent back to full extension.",
                    formMistakes = listOf("Partial half-reps without extending elbows at bottom", "Arching lower back excessively while pulling")
                ),
                ExerciseItem(
                    "Bulgarian Split Squats", 60, 3, "10 each leg", 45, "intermediate",
                    "Quads, Glutes", "Bench / Chair",
                    "Rest back laces lightly on bench, front foot two steps ahead. Hinge torso subtly forward while lowering hips straight down. Keep front knee aligned over mid-foot. Drive through front foot to full hip extension.",
                    formMistakes = listOf("Standing too close to bench cramping front knee", "Pushing mostly off the rear resting foot")
                ),
                ExerciseItem(
                    "Hollow Body Hold", 35, 3, "35 sec", 30, "intermediate",
                    "Anterior Core", "Mat",
                    "Lie supine pressing lower back firmly flat into the mat. Lift shoulder blades and extended legs slightly off floor. Breathe rhythmically keeping ribcage knitted down. Rest gently whenever lower back begins to arch.",
                    formMistakes = listOf("Allowing a gap to form under the lower back", "Straining neck forward instead of flexing ribs")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_dumbbell_sculpt",
            title = "Dumbbell Full-Body Sculpt",
            category = "dumbbell",
            difficulty = "intermediate",
            durationMin = 35,
            caloriesEst = 310,
            equipment = "Pair of Dumbbells",
            description = "Full-body unilateral and compound dumbbell workout covering deadlifts, squats, curls, and overhead presses.",
            exercises = listOf(
                ExerciseItem(
                    "Goblet Squat", 50, 4, "12 reps", 45, "beginner",
                    "Quads, Glutes, Core", "1 Dumbbell",
                    "Cup top head of one dumbbell at chest height with elbows tucked down. Inhale and sit deep between hips keeping chest upright. Pause 1 second at bottom with elbows brushing inner thighs. Drive evenly through both feet to lock hips.",
                    formMistakes = listOf("Rounding upper back as weight pulls torso forward", "Rushing the bottom bounce without pause control")
                ),
                ExerciseItem(
                    "Dumbbell Romanian Deadlift", 55, 4, "10-12 reps", 60, "intermediate",
                    "Hamstrings, Glutes, Back", "2 Dumbbells",
                    "Hold dumbbells in front of thighs with shoulders packed back. Unlock knees slightly and push hips straight backward as if closing a car door. Lower weights along shins until hamstrings stretch fully with flat spine. Exhale and snap hips forward squeezing glutes upright.",
                    formMistakes = listOf("Rounding the lower spine to chase extra depth", "Drifting dumbbells far forward away from shins")
                ),
                ExerciseItem(
                    "Alternating Dumbbell Bicep Curls", 45, 3, "12 each arm", 45, "beginner",
                    "Biceps, Brachialis", "2 Dumbbells",
                    "Stand upright with chest open and knees soft. Rotate pinky gently upward as you curl dumbbell toward front shoulder. Hold squeeze for 1 second at top while exhaling. Lower smoothly to full stretch before switching arms.",
                    formMistakes = listOf("Using torso momentum to swing weights", "Dropping weights rapidly without eccentric tension")
                ),
                ExerciseItem(
                    "Dumbbell Thrusters (Full-Body)", 45, 3, "10 reps", 60, "intermediate",
                    "Full Body", "2 Dumbbells",
                    "Rack dumbbells on front shoulders with elbows lifted slightly forward. Squat cleanly down to parallel on inhale. Drive explosively upward through legs, transferring momentum into an overhead press. Return dumbbells softly to shoulders before next squat.",
                    formMistakes = listOf("Pressing arms before legs finish extending", "Letting elbows drop beneath weights in the squat")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_strength_foundation",
            title = "Strength Foundation 5x5",
            category = "strength",
            difficulty = "advanced",
            durationMin = 50,
            caloriesEst = 390,
            equipment = "Barbell, Squat Rack",
            description = "Heavy compound strength progression focused on Barbell Squats, Bench Press, and Deadlifts.",
            exercises = listOf(
                ExerciseItem(
                    "Barbell Back Squat", 75, 5, "5 reps", 120, "advanced",
                    "Quads, Glutes, Erectors", "Barbell",
                    "Set bar evenly across upper traps and grip securely. Take a deep 360-degree belly breath before descending smoothly. Reach hip crease just below knee with neutral spine. Drive upward evenly through mid-foot and exhale near lockout.",
                    formMistakes = listOf("Letting knees buckle inward on heavy ascent", "Good-morning chest collapse when hips rise too fast")
                ),
                ExerciseItem(
                    "Barbell Bench Press", 70, 5, "5 reps", 90, "intermediate",
                    "Chest, Triceps, Front Delts", "Barbell",
                    "Lie with eyes under bar, retract shoulder blades into bench, and plant heels flat. Unrack bar with locked arms over upper chest. Lower smoothly to lower sternum with elbows tucked ~45 degrees. Press slightly back toward shoulder line on exhale.",
                    formMistakes = listOf("Lifting glutes high off bench during press", "Touching bar too high toward collarbone with flared elbows")
                ),
                ExerciseItem(
                    "Conventional Barbell Deadlift", 70, 4, "5 reps", 120, "advanced",
                    "Hamstrings, Glutes, Back, Core", "Barbell",
                    "Stand with bar directly over mid-foot and grip outside shins. Pull slack out of bar while flattening back and engaging lats. Push floor away evenly with legs then lock hips smoothly tall. Hinge hips back smoothly to return bar to floor cleanly.",
                    formMistakes = listOf("Jerking bar with a rounded lumbar spine", "Hyper-extending backwards excessively at lockout")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_running_stride",
            title = "Running Form & Cadence Engine",
            category = "cardio",
            difficulty = "beginner",
            durationMin = 28,
            caloriesEst = 310,
            equipment = "Running Shoes / Space",
            description = "Step-by-step running posture, foot-strike mechanics, breathing rhythm, and Zone 2 pacing.",
            exercises = listOf(
                ExerciseItem(
                    "Tall Running Posture & Arm Swing", 120, 3, "2 min drills", 20, "beginner",
                    "Cardio, Calves, Glutes", "Running Shoes",
                    "Stand tall leaning subtly forward from the ankles, not the waist. Bend elbows ~90 degrees swinging hands softly from hip to chest. Breathe rhythmically using 2-steps-in, 2-steps-out pacing. Keep shoulders relaxed away from ears through every stride.",
                    formMistakes = listOf("Slouching chest forward from the lower back", "Crossing arms tightly across centerline of torso")
                ),
                ExerciseItem(
                    "Mid-Foot Cadence Strides", 150, 4, "2.5 min", 30, "beginner",
                    "Quads, Calves, Heart", "Running Shoes",
                    "Aim for quick light steps (~170-180 spm) landing softly directly under hips. Avoid reaching heel far out ahead of center of mass. Roll effortlessly through mid-foot and push off softly behind. Slow down to brisk jog on recovery intervals.",
                    formMistakes = listOf("Over-striding with heavy locked-knee heel strikes", "Tensing hands into tight fists while running")
                ),
                ExerciseItem(
                    "Cool-Down Walk & Calf Reset", 90, 1, "90 sec", 15, "beginner",
                    "Cardio Recovery, Ankles", "None",
                    "Transition gradually to an easy brisk walk letting heart rate drop. Roll gently heel-to-toe while taking long nasal inhales. Finish upright feeling steady and refreshed.",
                    formMistakes = listOf("Stopping abruptly from high speed without walking down")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_cycling_endurance",
            title = "Cycling Posture & Pedal Power",
            category = "cardio",
            difficulty = "beginner",
            durationMin = 30,
            caloriesEst = 295,
            equipment = "Stationary or Road Bike",
            description = "Proper saddle height, flat-back riding posture, smooth pedal circles, and aerobic cadence intervals.",
            exercises = listOf(
                ExerciseItem(
                    "Saddle Setup & Neutral Spine Hold", 120, 1, "2 min setup", 15, "beginner",
                    "Posture, Core, Hips", "Bike",
                    "Adjust seat height so leg keeps a slight 25-degree knee bend at bottom pedal stroke. Hinge softly from hips with flat back and unlocked elbows. Rest palms lightly on handlebars without death-gripping. Maintain even rhythmic breathing throughout.",
                    formMistakes = listOf("Seat set too low forcing hips to rock side-to-side", "Locking elbows stiffly and shrugging shoulders")
                ),
                ExerciseItem(
                    "High-Cadence Spin Intervals (85-95 RPM)", 120, 5, "2 min intervals", 45, "beginner",
                    "Quads, Glutes, Cardio", "Bike",
                    "Set light-to-moderate resistance where legs spin smoothly without bouncing in seat. Push forward over top of pedal stroke and pull back smoothly across the bottom. Keep knees tracking straight ahead parallel to top tube. Taper resistance down cleanly during recovery.",
                    formMistakes = listOf("Grinding overly heavy resistance at very slow RPM", "Bouncing hips on the saddle from excess speed")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_hiit_turbo",
            title = "HIIT & Full-Body Velocity 20",
            category = "hiit",
            difficulty = "advanced",
            durationMin = 20,
            caloriesEst = 285,
            equipment = "Bodyweight",
            description = "High-output 40s work / 20s rest full-body metabolic HIIT circuit for rapid conditioning.",
            exercises = listOf(
                ExerciseItem(
                    "Full-Body Squat Thrusts", 40, 4, "40 sec", 20, "intermediate",
                    "Full Body", "None",
                    "Stand feet hip-width apart, squat down, and plant palms firmly under shoulders. Jump feet back cleanly into a tight high plank without sagging hips. Snap feet back outside hands and stand tall squeezing glutes. Breathe steadily between explosive reps.",
                    formMistakes = listOf("Dropping hips sharply below plank line", "Landing flat-footed with stiff locked knees")
                ),
                ExerciseItem(
                    "Fast Mountain Climbers", 40, 4, "40 sec", 20, "intermediate",
                    "Core, Shoulders, Cardio", "None",
                    "Start in strong plank with wrists directly below shoulders. Drive one knee rapidly toward chest while keeping back flat. Switch feet rhythmically maintaining level hips and steady exhales. Reset cleanly to standing once interval timer ends.",
                    formMistakes = listOf("Bouncing glutes high in the air on every knee drive", "Shifting shoulders behind wrists")
                ),
                ExerciseItem(
                    "Skater Lateral Bounds", 40, 4, "40 sec", 20, "intermediate",
                    "Glutes, Lateral Power", "None",
                    "Start balanced on right foot in a soft athletic hinge. Push sideways explosively onto left foot absorbing landing gently through hip. Touch trailing foot lightly or keep elevated for extra balance. Finish upright with core braced.",
                    formMistakes = listOf("Landing stiff-legged on concrete instead of bending hip", "Letting knee twist inward upon landing")
                ),
                ExerciseItem(
                    "Full-Body Jumping Jacks to Jab", 40, 4, "40 sec", 20, "beginner",
                    "Conditioning, Shoulders", "None",
                    "Keep soft bend in knees landing quietly on balls of feet. Sync smooth inhales and crisp exhales with punch and jack cadence. Stand tall with even posture at round completion.",
                    formMistakes = listOf("Heavy flat-footed stomping on landings")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_yoga_flow",
            title = "Athletic Vinyasa Yoga Flow",
            category = "yoga",
            difficulty = "beginner",
            durationMin = 25,
            caloriesEst = 120,
            equipment = "Yoga Mat",
            description = "Breath-synchronized yoga movement sequence improving hip flexibility, balance, and focus.",
            exercises = listOf(
                ExerciseItem(
                    "Sun Salutation A Flow", 90, 3, "90 sec", 15, "beginner",
                    "Full Body", "Yoga Mat",
                    "Stand rooted in Mountain Pose pressing all four corners of feet down. Inhale sweeping arms overhead, then exhale hinging from hips into forward fold. Flow smoothly from plank to cobra and downward dog lengthening spine. Return gently to standing breathing deeply.",
                    formMistakes = listOf("Rushing transitions faster than breath cycle", "Hunching shoulders near ears in cobra")
                ),
                ExerciseItem(
                    "Warrior II to Reverse Warrior", 60, 2, "60s each side", 15, "beginner",
                    "Hips, Legs, Spine", "Yoga Mat",
                    "Step one foot back parallel to short edge of mat; bend front knee over ankle. Extend arms wide at shoulder height keeping torso centered between hips. Inhale sweeping front arm skyward opening side ribs smoothly. Return centered and step calmly back to start.",
                    formMistakes = listOf("Letting front knee roll inward past big toe", "Leaning torso forward over front thigh")
                ),
                ExerciseItem(
                    "Pigeon / Figure-4 Hip Release", 60, 2, "60s each side", 15, "beginner",
                    "Glutes, Piriformis", "Yoga Mat",
                    "Square hips gently over mat using a folded towel if needed for support. Lengthen spine on inhale before folding slightly forward on exhale. Breathe slowly into tight outer-hip muscles for 6 full breaths. Release calmly without forcing knee.",
                    formMistakes = listOf("Collapsing onto one hip side unevenly")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_stretching_unwind",
            title = "Full-Body Deep Stretch & Mobility",
            category = "stretching",
            difficulty = "beginner",
            durationMin = 15,
            caloriesEst = 55,
            equipment = "Mat",
            description = "Gentle static stretching sequence to ease post-workout tightness and calm the nervous system.",
            exercises = listOf(
                ExerciseItem(
                    "Kneeling Hip Flexor Stretch", 45, 2, "45s each side", 10, "beginner",
                    "Hip Flexors", "Mat",
                    "Kneel in a 90/90 lunge with rear knee padded on mat. Tuck tailbone gently under and squeeze back glute to lengthen front hip. Hold steady while breathing deeply through nose for 45 seconds. Switch legs smoothly.",
                    formMistakes = listOf("Arching lower back excessively instead of tucking pelvis")
                ),
                ExerciseItem(
                    "Seated Hamstring Reach", 45, 2, "45s each side", 10, "beginner",
                    "Hamstrings, Calves", "Mat",
                    "Sit tall with one leg extended and opposite sole tucked lightly inside thigh. Hinge forward from pelvis with a flat chest toward shin. Keep slow calming exhales as tension melts gently. Sit upright calmly before switching sides.",
                    formMistakes = listOf("Rounding upper back aggressively to grab toes")
                ),
                ExerciseItem(
                    "Cat-Cow & World's Greatest Stretch", 60, 2, "60s flow", 15, "beginner",
                    "Spine, Chest, Hips", "Mat",
                    "Start on all fours under shoulders and wave spine smoothly with each breath. Step into a deep lunge, drop inside elbow toward ankle, and rotate chest skyward. Return gently to kneeling feeling loose and mobile.",
                    formMistakes = listOf("Moving rapidly without synchronizing breath")
                )
            )
        ),
        WorkoutProgram(
            id = "wp_mobility_prep",
            title = "Joint Mobility Prime",
            category = "mobility",
            difficulty = "beginner",
            durationMin = 15,
            caloriesEst = 70,
            equipment = "Mat",
            description = "Controlled articular rotations and thoracic openers for pain-free lifting and posture.",
            exercises = listOf(
                ExerciseItem(
                    "90/90 Hip Rotations", 60, 3, "10 switches", 15, "beginner",
                    "Hip Rotators", "Mat",
                    "Sit tall with both knees bent 90 degrees. Keep chest lifted and core braced while rotating hips smoothly from left to right. Exhale softly at end range without forcing knee pinch. Return to upright seated rest.",
                    formMistakes = listOf("Slumping spine backward to compensate for tight hips")
                ),
                ExerciseItem(
                    "Thoracic Spine Openers", 60, 2, "10 each side", 15, "beginner",
                    "Upper Back, Shoulders", "Mat",
                    "Lie on side with top knee pinned to foam roller or floor. Sweep top arm across opening ribcage smoothly while inhaling deeply. Keep lower back quiet and neck relaxed. Close smoothly on exhale.",
                    formMistakes = listOf("Lifting top knee off floor instead of rotating upper back")
                )
            )
        )
    )

    val foodDatabase: List<FoodCatalogItem> = listOf(
        // Indian Foods
        FoodCatalogItem("f_masala_dosa", "Masala Dosa with Sambar", "South Indian", "Indian", true, true, "1 medium dosa + 1/2 cup sambar", 385, 9.5, 58.0, 12.0, 5.2),
        FoodCatalogItem("f_plain_dosa", "Plain Dosa (Crispy)", "South Indian", "Indian", true, true, "1 medium dosa", 195, 4.5, 32.0, 5.0, 2.0),
        FoodCatalogItem("f_idli_sambar", "Idli with Sambar (3 pcs)", "South Indian", "Indian", true, true, "3 steamed idlis + 1 cup sambar", 270, 9.0, 50.0, 3.2, 4.5),
        FoodCatalogItem("f_dal_tadka", "Yellow Dal Tadka", "Lentils & Dal", "Indian", true, true, "1 bowl (220g)", 210, 11.5, 28.0, 5.8, 6.2),
        FoodCatalogItem("f_roti", "Whole Wheat Roti / Chapati", "Grains & Bread", "Indian", true, true, "2 medium rotis", 210, 6.8, 42.0, 1.8, 5.5),
        FoodCatalogItem("f_steamed_rice", "Steamed Basmati Rice", "Grains & Bread", "Indian", true, true, "1 cooked cup (160g)", 205, 4.2, 44.5, 0.5, 0.8),
        FoodCatalogItem("f_paneer_bhurji", "Paneer Bhurji (Low Oil)", "High Protein Veg", "Indian", true, false, "150g paneer serving", 360, 24.0, 6.5, 26.0, 1.5),
        FoodCatalogItem("f_paneer_tikka", "Grilled Paneer Tikka", "High Protein Veg", "Indian", true, false, "150g cubes", 330, 23.0, 7.0, 22.0, 1.8),
        FoodCatalogItem("f_moong_chilla", "Moong Dal Chilla (2 pcs)", "High Protein Veg", "Indian", true, true, "2 savory crepes", 260, 14.5, 36.0, 6.0, 6.5),
        FoodCatalogItem("f_rajma_chawal", "Rajma Curry & Rice Bowl", "Comfort Protein", "Indian", true, true, "1 medium bowl", 420, 15.0, 72.0, 7.5, 11.0),
        FoodCatalogItem("f_sprouts_chaat", "Mixed Sprouts Chaat", "Snacks", "Indian", true, true, "1 bowl (150g)", 165, 11.0, 26.0, 1.5, 6.8),
        FoodCatalogItem("f_poha", "Vegetable Kanda Poha", "Breakfast", "Indian", true, true, "1 plate (180g)", 250, 5.2, 44.0, 6.2, 3.2),
        FoodCatalogItem("f_soy_chunks", "Spiced Soya Chunks Stir-Fry", "Vegan Protein", "Indian", true, true, "60g dry soya cooked", 230, 31.0, 18.0, 2.5, 7.0),
        // Non-Veg & International Foods
        FoodCatalogItem("f_boiled_eggs", "Boiled Eggs (2 large)", "Eggs", "Both", false, false, "2 whole eggs", 145, 12.6, 1.1, 10.0, 0.0),
        FoodCatalogItem("f_egg_omelette", "3-Egg Veggie Omelette", "Eggs", "Both", false, false, "3 eggs + veggies", 265, 19.5, 4.0, 18.5, 1.2),
        FoodCatalogItem("f_grilled_chicken", "Grilled Spiced Chicken Breast", "Poultry", "Both", false, false, "150g cooked", 245, 44.0, 1.0, 5.5, 0.0),
        FoodCatalogItem("f_chicken_curry", "Home-Style Chicken Curry", "Poultry", "Indian", false, false, "1 bowl (220g)", 330, 32.0, 8.0, 18.0, 2.0),
        FoodCatalogItem("f_fish_tikka", "Grilled Tandoori Fish Fillet", "Seafood", "Indian", false, false, "150g fillet", 215, 34.0, 3.0, 6.5, 0.5),
        FoodCatalogItem("f_greek_yogurt", "Greek Yogurt & Mixed Berries", "Dairy", "International", true, false, "170g cup + berries", 155, 16.0, 14.0, 3.5, 2.5),
        FoodCatalogItem("f_oats_banana", "Rolled Oats with Banana & Milk", "Breakfast", "International", true, false, "50g oats + 200ml milk + 1 banana", 390, 14.5, 64.0, 8.5, 7.2),
        FoodCatalogItem("f_pb_toast", "Peanut Butter Whole-Wheat Toast", "Snacks", "International", true, true, "2 slices + 1.5 tbsp PB", 340, 12.5, 38.0, 15.5, 5.5),
        FoodCatalogItem("f_mixed_fruits", "Fresh Seasonal Fruit Bowl", "Fruits", "Both", true, true, "1 bowl (200g)", 115, 1.5, 28.0, 0.4, 4.2),
        FoodCatalogItem("f_steamed_veggies", "Sauteed Broccoli, Beans & Carrots", "Vegetables", "Both", true, true, "1 large bowl (200g)", 110, 4.8, 16.0, 3.2, 6.0),
        FoodCatalogItem("f_tofu_scramble", "Turmeric Tofu Scramble", "Vegan Protein", "Both", true, true, "180g firm tofu", 220, 20.0, 6.0, 12.5, 2.2)
    )

    val shakeIngredients: List<ShakeIngredient> = listOf(
        ShakeIngredient("sh_milk", "Toned Milk (250ml)", "250 ml", 145, 8.2, 12.0, 7.5, "Unsweetened Soy Milk or Almond Milk", false),
        ShakeIngredient("sh_water", "Chilled Water (250ml)", "250 ml", 0, 0.0, 0.0, 0.0, "Coconut water for extra electrolytes", true),
        ShakeIngredient("sh_banana", "Ripe Banana", "1 medium", 105, 1.3, 27.0, 0.4, "1/2 cup mango or berries", true),
        ShakeIngredient("sh_pb", "Natural Peanut Butter", "1 tbsp (16g)", 95, 4.0, 3.2, 8.0, "Almond butter or roasted pumpkin seeds", true),
        ShakeIngredient("sh_oats", "Rolled Oats", "30g (1/3 cup)", 115, 4.0, 20.0, 2.1, "Roasted sattu flour (chana sattu)", true),
        ShakeIngredient("sh_almonds", "Soaked Almonds", "10 almonds", 70, 2.5, 2.4, 6.0, "Walnuts or chia seeds", true),
        ShakeIngredient("sh_yogurt", "Thick Curd / Greek Yogurt", "100g", 95, 9.0, 5.0, 4.0, "Silken tofu for vegan creaminess", false),
        ShakeIngredient("sh_whey", "Whey Protein Scoop", "1 scoop (30g)", 120, 24.0, 2.5, 1.5, "Soy or pea protein isolate", false),
        ShakeIngredient("sh_soy", "Soy Protein Isolate", "1 scoop (30g)", 115, 25.0, 1.5, 1.0, "Pea-rice blend protein", true),
        ShakeIngredient("sh_cocoa", "Unsweetened Cocoa Powder", "1 tbsp (5g)", 12, 1.0, 3.0, 0.7, "Cinnamon or instant espresso", true),
        ShakeIngredient("sh_dates", "Soft Dates (pitted)", "2 dates", 46, 0.4, 12.0, 0.0, "1 tsp honey or ripe banana", true)
    )

    val proteinRecipes: List<ProteinRecipe> = listOf(
        ProteinRecipe(
            id = "rec_grilled_chicken",
            title = "Herb & Lemon Grilled Chicken Breast",
            category = "Chicken",
            prepMin = 15,
            cookMin = 14,
            difficulty = "Beginner",
            proteinG = 46.0,
            calories = 340,
            carbsG = 4.0,
            fatG = 14.0,
            equipment = "Grill pan or non-stick skillet, meat thermometer",
            ingredients = listOf(
                "200g boneless skinless chicken breast (pounded even)",
                "1 tbsp olive oil",
                "1 tbsp lemon juice + 1 tsp minced garlic",
                "1/2 tsp smoked paprika, 1/2 tsp oregano, salt & black pepper"
            ),
            steps = listOf(
                "Pat chicken dry with paper towels on a dedicated raw-meat board; slice horizontally if thick so it cooks evenly.",
                "Whisk olive oil, lemon, garlic, paprika, oregano, salt, and pepper; coat chicken and marinate 15 minutes.",
                "Preheat skillet over medium heat for 2 minutes. Place chicken down and cook 6-7 minutes undisturbed until golden.",
                "Flip once and cook another 5-6 minutes until internal temperature reaches 74°C (165°F) with clear juices.",
                "Rest 5 minutes on a clean plate before slicing to lock in moisture."
            ),
            safetyNote = "Wash hands, knives, and boards with hot soapy water immediately after handling raw poultry. Cook to 74°C (165°F) internal temperature.",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_chicken_rice",
            title = "Spiced Chicken & Jeera Rice Power Bowl",
            category = "Post-Workout",
            prepMin = 10,
            cookMin = 20,
            difficulty = "Beginner",
            proteinG = 44.0,
            calories = 540,
            carbsG = 56.0,
            fatG = 13.0,
            equipment = "Non-stick pan, small pot",
            ingredients = listOf(
                "180g chicken breast diced into bite-size cubes",
                "1 cup cooked cumin (jeera) basmati rice",
                "1 tsp turmeric, 1 tsp garam masala, 1/2 tsp ginger-garlic paste",
                "1 cup steamed broccoli & bell peppers, 2 tsp oil"
            ),
            steps = listOf(
                "Season diced chicken with turmeric, garam masala, ginger-garlic paste, and salt.",
                "Heat oil in pan over medium-high heat; sear chicken 6-8 minutes turning frequently until browned and cooked through (74°C / 165°F).",
                "Toss in steamed broccoli and peppers for 2 minutes with a splash of water.",
                "Serve hot over fluffy cumin rice with fresh coriander and lime."
            ),
            safetyNote = "Keep raw chicken separated from cooked rice and vegetables; use clean tongs for serving.",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_lean_beef",
            title = "Lean Pepper Beef & Sweet Potato Skillet",
            category = "Meat",
            prepMin = 10,
            cookMin = 16,
            difficulty = "Intermediate",
            proteinG = 38.0,
            calories = 460,
            carbsG = 36.0,
            fatG = 16.0,
            equipment = "Cast iron or heavy skillet",
            ingredients = listOf(
                "160g extra-lean ground beef (93% lean)",
                "150g diced sweet potato (par-steamed 4 min)",
                "1 bell pepper sliced, 1 tsp soy sauce, 1/2 tsp cracked black pepper",
                "1 tsp olive oil, 2 cloves garlic minced"
            ),
            steps = listOf(
                "Steam diced sweet potato for 4 minutes until fork-tender.",
                "Heat oil in skillet over medium-high heat; add lean ground beef and break apart cleanly.",
                "Cook beef 7-8 minutes until fully browned with no pink remaining (71°C / 160°F); drain excess fat if any.",
                "Add garlic, sweet potato, bell pepper, soy sauce, and black pepper; stir-fry 4 minutes until caramelized."
            ),
            safetyNote = "Cook ground meat thoroughly to 71°C (160°F) internal temperature. Refrigerate leftovers within 2 hours.",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_grilled_fish",
            title = "Turmeric Mint Grilled Fish Fillet",
            category = "Fish",
            prepMin = 10,
            cookMin = 10,
            difficulty = "Beginner",
            proteinG = 36.0,
            calories = 285,
            carbsG = 5.0,
            fatG = 12.0,
            equipment = "Non-stick pan or air fryer",
            ingredients = listOf(
                "180g firm white fish fillet (rohu, tilapia, or cod)",
                "1 tbsp yogurt or 1 tsp olive oil, 1/2 tsp turmeric",
                "1 tbsp chopped mint & coriander, 1 tsp lemon juice, pinch of cumin"
            ),
            steps = listOf(
                "Pat fish dry and rub gently with turmeric, cumin, lemon, herbs, and salt.",
                "Preheat lightly oiled pan over medium heat (or air fryer at 190°C).",
                "Sear 4-5 minutes on the first side without moving so a crisp crust forms.",
                "Flip carefully with a wide spatula and cook 3-4 minutes until fish flakes easily at 63°C (145°F)."
            ),
            safetyNote = "Store fresh fish chilled below 4°C and cook within 1-2 days until opaque and flaky (63°C / 145°F).",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_egg_omelette",
            title = "High-Protein Spinach & Masala Egg Omelette",
            category = "Eggs",
            prepMin = 5,
            cookMin = 6,
            difficulty = "Beginner",
            proteinG = 24.0,
            calories = 290,
            carbsG = 6.0,
            fatG = 19.0,
            equipment = "Non-stick omelette pan",
            ingredients = listOf(
                "3 whole eggs + 1 extra egg white",
                "1/2 cup chopped spinach, 2 tbsp finely diced onion & tomato",
                "1/4 tsp turmeric, pinch of black pepper, 1 tsp butter or olive oil"
            ),
            steps = listOf(
                "Whisk eggs, egg white, turmeric, salt, and pepper vigorously for 20 seconds until airy.",
                "Heat oil in pan over medium-low heat; saute onion, tomato, and spinach for 2 minutes.",
                "Pour egg mixture evenly over veggies; gently pull edges inward as they set.",
                "Cook until center is completely set with no runny liquid, fold in half, and serve."
            ),
            safetyNote = "Wash hands after cracking raw eggs and cook eggs until both whites and yolks are firm.",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_paneer_bhurji",
            title = "Protein-Packed Home Paneer Bhurji",
            category = "Paneer",
            prepMin = 8,
            cookMin = 10,
            difficulty = "Beginner",
            proteinG = 28.0,
            calories = 370,
            carbsG = 10.0,
            fatG = 24.0,
            equipment = "Wide skillet",
            ingredients = listOf(
                "150g fresh low-fat paneer (crumbled)",
                "1 small onion & 1 tomato finely chopped, 1 green chili",
                "1/2 tsp cumin seeds, 1/4 tsp turmeric, 1/2 tsp pav bhaji or garam masala",
                "1.5 tsp oil, fresh coriander"
            ),
            steps = listOf(
                "Heat oil in skillet over medium heat; crackle cumin seeds, then saute onions until translucent.",
                "Add tomatoes, turmeric, and spices; cook 3 minutes until soft.",
                "Fold in crumbled paneer and 2 tbsp water; simmer 3-4 minutes so paneer stays tender and absorbs spices.",
                "Finish with coriander and serve with 2 whole-wheat rotis."
            ),
            safetyNote = "Use fresh, chilled paneer stored at 4°C or below; avoid overcooking paneer so it stays soft.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_soya_keema",
            title = "Soya Chunks High-Protein Keema Bowl",
            category = "Soy",
            prepMin = 10,
            cookMin = 12,
            difficulty = "Beginner",
            proteinG = 34.0,
            calories = 310,
            carbsG = 28.0,
            fatG = 6.5,
            equipment = "Pot & skillet",
            ingredients = listOf(
                "65g dry soya chunks or granules",
                "1/4 cup green peas, 1 diced tomato, 1 small onion",
                "1 tsp ginger-garlic paste, 1 tsp coriander powder, 1/2 tsp cumin, 1.5 tsp oil"
            ),
            steps = listOf(
                "Boil soya chunks in salted water for 5 minutes; drain, rinse with cold water, and squeeze dry.",
                "Pulse briefly or chop coarsely into keema texture.",
                "Saute onion and ginger-garlic in oil, add tomato and spices until fragrant.",
                "Toss in soya and peas with 1/4 cup water; cook 6 minutes until rich and coated."
            ),
            safetyNote = "Contains soy allergen. Thoroughly boiling and rinsing dry soya chunks improves digestibility and texture.",
            vegetarian = true,
            vegan = true
        ),
        ProteinRecipe(
            id = "rec_moong_dal",
            title = "Double-Lentil Spinach Dal & Quinoa",
            category = "Dal & Lentils",
            prepMin = 10,
            cookMin = 18,
            difficulty = "Beginner",
            proteinG = 22.0,
            calories = 390,
            carbsG = 58.0,
            fatG = 7.0,
            equipment = "Pressure cooker or saucepan",
            ingredients = listOf(
                "1/2 cup split yellow moong + red masoor dal (washed)",
                "1 cup baby spinach, 1/3 cup cooked quinoa",
                "1/2 tsp turmeric, 1 tsp cumin, 2 cloves garlic, 1 tsp ghee or olive oil"
            ),
            steps = listOf(
                "Rinse lentils thoroughly and simmer with 2 cups water and turmeric for 15 minutes until creamy.",
                "Stir in chopped spinach until wilted.",
                "In a small spoon/pan, warm oil with cumin and sliced garlic for 30 seconds; pour tadka over dal.",
                "Pair with quinoa or brown rice for a complete amino acid profile."
            ),
            safetyNote = "Rinse dry lentils thoroughly before cooking; store cooked dal refrigerated for up to 3 days.",
            vegetarian = true,
            vegan = true
        ),
        ProteinRecipe(
            id = "rec_vegan_chickpea",
            title = "Roasted Chickpea & Peanut Tofu Bowl",
            category = "Vegan",
            prepMin = 10,
            cookMin = 15,
            difficulty = "Beginner",
            proteinG = 29.0,
            calories = 455,
            carbsG = 42.0,
            fatG = 19.0,
            equipment = "Baking tray or skillet",
            ingredients = listOf(
                "150g firm tofu cubed, 1/2 cup boiled chickpeas",
                "1 tbsp peanut butter + 1 tbsp soy sauce + 1 tsp lime (whisked with warm water)",
                "1 cup shredded cabbage, cucumber, and grated carrot"
            ),
            steps = listOf(
                "Pat tofu dry and pan-sear with chickpeas and a pinch of paprika for 8-10 minutes until crisp.",
                "Whisk peanut butter, soy sauce, lime juice, and 2 tbsp warm water into a glossy dressing.",
                "Assemble crisp veggies, warm tofu, and chickpeas in a bowl; drizzle dressing on top."
            ),
            safetyNote = "Contains peanuts and soy allergens. Substitute sunflower seed butter if nut-allergic.",
            vegetarian = true,
            vegan = true
        ),
        ProteinRecipe(
            id = "rec_banana_whey_shake",
            title = "Classic Peanut Banana Recovery Shake",
            category = "Shakes",
            prepMin = 3,
            cookMin = 0,
            difficulty = "Beginner",
            proteinG = 34.0,
            calories = 385,
            carbsG = 41.0,
            fatG = 10.5,
            equipment = "Blender",
            ingredients = listOf(
                "250ml chilled milk (or soy milk)",
                "1 scoop whey or soy protein (30g)",
                "1 ripe banana, 1 tbsp natural peanut butter, pinch of cinnamon"
            ),
            steps = listOf(
                "Pour milk into blender first so powder does not stick to the blades.",
                "Add banana, peanut butter, protein powder, cinnamon, and 3 ice cubes.",
                "Blend 30 seconds on high until velvety smooth and serve immediately."
            ),
            safetyNote = "Contains dairy (unless using soy milk + plant protein) and peanuts. Consume fresh or refrigerate up to 12 hours.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_chicken_curry",
            title = "Home-Style Low-Oil Chicken Curry",
            category = "Chicken",
            prepMin = 15,
            cookMin = 25,
            difficulty = "Beginner",
            proteinG = 38.0,
            calories = 365,
            carbsG = 12.0,
            fatG = 14.0,
            equipment = "Deep heavy-bottom pot or pressure cooker",
            ingredients = listOf(
                "200g boneless chicken thigh/breast cut into 1.5-inch cubes",
                "1 medium onion finely chopped + 2 ripe tomatoes pureed",
                "1 tbsp ginger-garlic paste, 1 tsp cumin, 1/2 tsp turmeric, 1 tsp coriander powder, 1/2 tsp garam masala",
                "2 tsp cold-pressed oil, 1/2 cup warm water, fresh coriander leaves"
            ),
            steps = listOf(
                "Rinse chicken cleanly on a dedicated board, pat dry, and marinate 10 minutes with turmeric, salt, and half the ginger-garlic paste.",
                "Chop onions finely and puree fresh tomatoes; heat 2 tsp oil in pot over medium heat until shimmering.",
                "Saute onions 5-6 minutes until golden brown, stir in ginger-garlic paste and dry spices for 45 seconds.",
                "Add tomato puree and cook 5 minutes until glossy; add chicken and sear 4 minutes stirring evenly.",
                "Pour 1/2 cup warm water, cover on low-medium heat (~95°C simmer) for 12-14 minutes until chicken reaches 74°C (165°F). Garnish with coriander and serve."
            ),
            safetyNote = "Sanitize cutting board and knife immediately after cutting raw chicken. Ensure internal temperature reaches 74°C (165°F).",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_fish_curry",
            title = "Light Coastal Tomato & Coconut Fish Curry",
            category = "Fish",
            prepMin = 12,
            cookMin = 15,
            difficulty = "Beginner",
            proteinG = 34.0,
            calories = 310,
            carbsG = 9.0,
            fatG = 13.0,
            equipment = "Wide shallow pan",
            ingredients = listOf(
                "180g firm fish steaks or fillets cut into even pieces",
                "1 tbsp tamarind pulp or lemon juice, 1/2 tsp turmeric, 1 tsp red chili powder",
                "1 sliced onion, 1 diced tomato, 8 curry leaves, 1/4 cup light coconut milk",
                "1.5 tsp coconut or olive oil, 1/2 cup water"
            ),
            steps = listOf(
                "Rinse fish gently, pat dry, and rub lightly with turmeric, salt, and lemon juice for 10 minutes.",
                "Heat 1.5 tsp oil in wide pan over medium heat; splutter mustard seeds and curry leaves, then saute onion 4 minutes.",
                "Add tomato and chili powder; cook 3 minutes into a smooth masala base and add 1/2 cup water + light coconut milk.",
                "Simmer gently on medium-low (~85-90°C), lay fish fillets gently in a single layer, and poach 6-7 minutes without stirring roughly so pieces stay intact.",
                "Serve warm once fish flakes cleanly at 63°C (145°F) with steamed brown rice."
            ),
            safetyNote = "Do not boil vigorously once fish is added or fillets will break apart; ensure thickest part reaches 63°C (145°F).",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_boiled_eggs",
            title = "Perfect Boiled Eggs & Cracked Pepper Bowl",
            category = "Eggs",
            prepMin = 3,
            cookMin = 10,
            difficulty = "Beginner",
            proteinG = 19.0,
            calories = 225,
            carbsG = 3.0,
            fatG = 15.0,
            equipment = "Small saucepan & ice water bowl",
            ingredients = listOf(
                "3 large whole eggs",
                "1/4 cup cucumber & cherry tomato slices",
                "1/4 tsp roasted cumin, pinch of black pepper, pink salt, fresh herbs"
            ),
            steps = listOf(
                "Wash egg shells gently under cool water and place carefully in a single layer in saucepan.",
                "Cover eggs with 1 inch cold water; bring to a gentle boil (~100°C), then lower to medium simmer.",
                "Cook 9 minutes for jammy-firm yolks or 11 minutes for fully set hard-boiled eggs.",
                "Transfer eggs immediately into an ice-water bath for 4 minutes so shells peel effortlessly.",
                "Slice halves neatly over cucumber & tomatoes, dust with roasted cumin & cracked pepper, and serve."
            ),
            safetyNote = "Always chill boiled eggs immediately after cooking and consume within 5 days if stored peeled/unpeeled in fridge.",
            vegetarian = false,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_paneer_tikka",
            title = "Herb & Hung-Curd Grilled Paneer Tikka",
            category = "Paneer",
            prepMin = 15,
            cookMin = 12,
            difficulty = "Beginner",
            proteinG = 27.0,
            calories = 345,
            carbsG = 9.0,
            fatG = 22.0,
            equipment = "Grill pan, air fryer, or skillet",
            ingredients = listOf(
                "150g low-fat paneer cut into 1-inch cubes",
                "3 tbsp thick hung curd (Greek yogurt), 1 tsp ginger-garlic paste",
                "1/2 tsp turmeric, 1 tsp Kashmiri chili, 1/2 tsp chaat masala, 1 tsp oil",
                "1/2 bell pepper & 1/2 red onion cut into squares"
            ),
            steps = listOf(
                "Whisk hung curd, spices, ginger-garlic paste, salt, and 1 tsp oil in a bowl until creamy.",
                "Cut paneer, peppers, and onions into uniform cubes so all sides roast evenly; coat gently without breaking paneer.",
                "Rest marinated cubes 15 minutes to absorb seasoning.",
                "Preheat grill pan or air fryer (195°C). Sear paneer cubes 2-3 minutes per side until lightly charred.",
                "Plate hot with mint-coriander chutney and a squeeze of fresh lime."
            ),
            safetyNote = "Press excess moisture gently out of paneer before marinating; avoid burning spices over excessive heat.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_chickpea_salad",
            title = "Mediterranean High-Protein Chickpea Salad",
            category = "Salads",
            prepMin = 10,
            cookMin = 0,
            difficulty = "Beginner",
            proteinG = 22.0,
            calories = 340,
            carbsG = 38.0,
            fatG = 11.0,
            equipment = "Large mixing bowl & sharp knife",
            ingredients = listOf(
                "1 cup boiled chickpeas (rinsed & drained)",
                "75g diced low-fat paneer or feta",
                "1/2 cucumber, 1 tomato, 1/4 red onion, 1 tbsp roasted pumpkin seeds",
                "1 tsp extra-virgin olive oil, 1 tbsp lemon juice, oregano, black pepper"
            ),
            steps = listOf(
                "Wash cucumber, tomato, herbs, and rinse boiled chickpeas under cool water; drain thoroughly.",
                "Dice vegetables and paneer into even bite-sized cubes for balanced texture in every forkful.",
                "Whisk olive oil, fresh lemon juice, oregano, salt, and pepper in the bottom of the bowl.",
                "Toss chickpeas, diced veggies, paneer, and pumpkin seeds gently until coated and serve crisp."
            ),
            safetyNote = "Use chilled fresh produce and rinse canned or boiled legumes cleanly before tossing.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_moong_breakfast",
            title = "Moong Dal Chilla & Oats Protein Breakfast",
            category = "Breakfast",
            prepMin = 10,
            cookMin = 10,
            difficulty = "Beginner",
            proteinG = 24.0,
            calories = 315,
            carbsG = 39.0,
            fatG = 7.5,
            equipment = "Blender & flat non-stick tawa",
            ingredients = listOf(
                "1/2 cup soaked yellow moong dal (soaked 2 hrs & drained)",
                "2 tbsp rolled oats, 1 small green chili, 1/2 inch ginger",
                "50g grated paneer or chopped spinach filling, 1 tsp oil"
            ),
            steps = listOf(
                "Wash soaked moong dal and blend with rolled oats, ginger, chili, and 1/4 cup water into a smooth batter.",
                "Heat flat tawa on medium heat (175°C) and brush lightly with 1/2 tsp oil.",
                "Pour 1 ladle batter and spread in a thin circle; cook 2 minutes until golden crisp underneath.",
                "Sprinkle grated paneer & coriander over half, fold neatly, and cook 1 more minute. Serve hot with curd."
            ),
            safetyNote = "Rinse soaked lentils thoroughly before blending so chillas digest lightly and cook crisp.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_pb_choc_shake",
            title = "Peanut Butter & Cocoa Recovery Shake",
            category = "Shakes",
            prepMin = 4,
            cookMin = 0,
            difficulty = "Beginner",
            proteinG = 32.0,
            calories = 410,
            carbsG = 34.0,
            fatG = 16.0,
            equipment = "High-speed blender or shaker",
            ingredients = listOf(
                "250ml chilled milk (or unsweetened soy milk)",
                "1.5 tbsp natural unsweetened peanut butter",
                "1 scoop whey or soy protein (30g), 1 tbsp unsweetened cocoa, 2 soft dates"
            ),
            steps = listOf(
                "Pour chilled milk into blender first to prevent cocoa or powder from clumping at the bottom.",
                "Add peanut butter, protein scoop, cocoa powder, pitted dates, and 3 ice cubes.",
                "Blend 35 seconds until rich, frothy, and lump-free; pour into a tall chilled glass and enjoy."
            ),
            safetyNote = "Contains peanuts and dairy/soy depending on milk choice. Measure peanut butter with a level spoon.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_oats_shake",
            title = "Creamy Rolled Oats & Almond Protein Shake",
            category = "Shakes",
            prepMin = 5,
            cookMin = 0,
            difficulty = "Beginner",
            proteinG = 31.0,
            calories = 425,
            carbsG = 48.0,
            fatG = 11.0,
            equipment = "Blender",
            ingredients = listOf(
                "35g rolled oats (dry-blended into fine flour first)",
                "250ml milk or soy milk, 8 soaked almonds (peeled)",
                "1 scoop vanilla whey or plant protein, 1/2 banana, pinch of cardamom"
            ),
            steps = listOf(
                "Dry-blend rolled oats alone for 10 seconds first so the final shake drinks ultra-smooth without grit.",
                "Pour in milk, soaked almonds, banana, cardamom, and protein powder.",
                "Blend 30 seconds until silky thick and pour immediately for sustained workout fuel."
            ),
            safetyNote = "Contains tree nuts (almonds) and oats. Wash blender blade promptly after serving.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_whey_post_shake",
            title = "Clean Whey Protein Post-Workout Shake",
            category = "Shakes",
            prepMin = 2,
            cookMin = 0,
            difficulty = "Beginner",
            proteinG = 26.0,
            calories = 140,
            carbsG = 4.0,
            fatG = 2.0,
            equipment = "Shaker bottle with mixing ball",
            ingredients = listOf(
                "1 scoop whey protein isolate or concentrate (30g)",
                "250ml cold filtered water or light coconut water",
                "Optional: 3 ice cubes or pinch of instant coffee"
            ),
            steps = listOf(
                "Pour 250ml cold water into clean shaker bottle BEFORE adding powder so none sticks to the bottom.",
                "Add 1 level scoop whey protein and secure lid firmly with audible click.",
                "Shake briskly 15-20 seconds until completely dissolved; sip within 45 minutes post-training."
            ),
            safetyNote = "Supplements complement whole foods and are not medical treatments. Rinse shaker immediately to prevent odor.",
            vegetarian = true,
            vegan = false
        ),
        ProteinRecipe(
            id = "rec_plant_protein_shake",
            title = "Soy & Chia Plant-Based Protein Shake",
            category = "Shakes",
            prepMin = 4,
            cookMin = 0,
            difficulty = "Beginner",
            proteinG = 32.0,
            calories = 315,
            carbsG = 29.0,
            fatG = 8.0,
            equipment = "Blender",
            ingredients = listOf(
                "250ml unsweetened soy or almond milk",
                "1 scoop soy or pea-rice plant protein (30g)",
                "1/2 cup mixed berries or mango, 1 tsp chia seeds, 1 tsp cocoa"
            ),
            steps = listOf(
                "Pour plant milk into blender base first, then layer berries, chia seeds, cocoa, and protein scoop.",
                "Blend 30 seconds until vibrant, chilled, and completely smooth.",
                "Serve immediately topped with a light sprinkle of chia seeds for fiber and omega-3s."
            ),
            safetyNote = "100% dairy-free & vegan friendly. Contains soy if using soy milk/isolate; swap to pea protein + almond milk if needed.",
            vegetarian = true,
            vegan = true
        )
    )

    val recoveryRoutines: List<RecoveryRoutine> = listOf(
        RecoveryRoutine(
            id = "rec_478",
            title = "4-7-8 Nervous System Reset",
            type = "Breathing",
            durationMin = 4,
            description = "Slows elevated post-training heart rate and prepares your body for deep recovery or sleep.",
            steps = listOf(
                "Sit comfortably with shoulders relaxed or lie flat on your back.",
                "Inhale quietly through your nose for 4 seconds.",
                "Hold breath gently without straining for 7 seconds.",
                "Exhale smoothly through pursed lips for 8 seconds."
            ),
            inhaleSec = 4,
            holdSec = 7,
            exhaleSec = 8
        ),
        RecoveryRoutine(
            id = "rec_box",
            title = "Box Breathing Focus (4-4-4-4)",
            type = "Breathing",
            durationMin = 5,
            description = "Balances alertness and calm before workouts or during high-stress workdays.",
            steps = listOf(
                "Inhale steadily through nose for 4 seconds.",
                "Hold gently for 4 seconds.",
                "Exhale completely for 4 seconds.",
                "Pause empty for 4 seconds before next cycle."
            ),
            inhaleSec = 4,
            holdSec = 4,
            exhaleSec = 4
        ),
        RecoveryRoutine(
            id = "rec_spine_desk",
            title = "Neck, Chest & Spine Decompression",
            type = "Stretching",
            durationMin = 8,
            description = "Relieves upper-back stiffness from sitting and restores overhead shoulder range.",
            steps = listOf(
                "2 min: Slow seated neck tilts & chin tucks.",
                "2 min: Cat-cow spinal waves synchronizing with breath.",
                "2 min: Child's pose with lateral reach left and right.",
                "2 min: Supine knees-to-chest rock."
            )
        ),
        RecoveryRoutine(
            id = "rec_sleep_winddown",
            title = "Evening Sleep Hygiene Protocol",
            type = "Sleep Routine",
            durationMin = 10,
            description = "Consistent pre-sleep wind-down sequence to improve sleep latency and overnight recovery.",
            steps = listOf(
                "Dim overhead screens & lights 45 minutes before target bedtime.",
                "Sip warm herbal tea or water (keep heavy fluids minimal right before bed).",
                "Perform 3 minutes of gentle legs-up-the-wall or hamstring stretch.",
                "Run 4 cycles of 4-7-8 breathing once in bed."
            )
        )
    )

    val expertTips: List<ExpertTrainingTip> = listOf(
        ExpertTrainingTip(
            id = "tip_progressive_overload",
            title = "Progressive Overload Without Ego Lifting",
            category = "Strength Science",
            durationBadge = "2 min coach note",
            summary = "Earn heavier weights by mastering clean 3-second lowering tempo and full range of motion first.",
            takeaways = listOf(
                "Add 1-2 reps per set with strict posture before jumping dumbbell weight.",
                "Use Side View check-ins on squats and deadlifts to keep bar path vertical.",
                "Leave 1-2 clean reps in reserve so joints recover smoothly."
            )
        ),
        ExpertTrainingTip(
            id = "tip_juicy_chicken",
            title = "How Chefs Keep Chicken Breast Tender & Juicy",
            category = "Protein Cooking",
            durationBadge = "2 min kitchen tip",
            summary = "Even thickness + 74°C target + 5-minute resting locks natural moisture inside lean poultry.",
            takeaways = listOf(
                "Flatten thicker half gently or butterfly slice so it cooks uniformly.",
                "Avoid poking or pressing meat repeatedly with a spatula.",
                "Rest 5 minutes off the pan before slicing against the grain."
            )
        ),
        ExpertTrainingTip(
            id = "tip_low_oil_flavor",
            title = "High Flavor With Half the Cooking Oil",
            category = "Healthy Cooking",
            durationBadge = "2 min kitchen tip",
            summary = "Bloom dry spices in warm water splashes, tomato moisture, and measured teaspoons instead of free-pouring.",
            takeaways = listOf(
                "Pre-heat a quality non-stick pan before adding 1-2 measured teaspoons of oil.",
                "Use ginger-garlic, citrus, and roasted cumin at the end for fresh aroma.",
                "Saute onions with a 1-tbsp splash of water instead of extra fat."
            )
        ),
        ExpertTrainingTip(
            id = "tip_breathing_bracing",
            title = "360-Degree Core Bracing & Breathing Rhythm",
            category = "Injury Prevention",
            durationBadge = "2 min form tip",
            summary = "Breathe into your belly like tightening a soft belt before heavy squats, lunges, or deadlifts.",
            takeaways = listOf(
                "Inhale through nose at the top setup, hold core tension through the hardest bottom half.",
                "Exhale forcefully past the sticking point without losing ribcage alignment.",
                "Never hold breath on long planks or yoga holds—breathe steadily."
            )
        )
    )
}

data class ExpertTrainingTip(
    val id: String,
    val title: String,
    val category: String,
    val durationBadge: String,
    val summary: String,
    val takeaways: List<String>
)
