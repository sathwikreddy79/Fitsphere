const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";
const ADMIN_UID = "admin_uid_001";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 5000) {
  return new Date(Date.now() - msOffset);
}

function validUserProfile(uid) {
  const ts = pastDate(10000);
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    fitnessGoal: "build_muscle",
    ageRange: "25-34",
    activityLevel: "intermediate",
    dietPreference: "non_veg",
    cuisinePreference: "indian",
    equipment: ["Dumbbells", "Pull-up Bar"],
    workoutPreferences: ["Strength", "HIIT"],
    weightKg: 72.5,
    dailyCalorieTarget: 2450,
    dailyProteinTargetG: 145,
    dailyWaterTargetMl: 3000,
    sleepTargetHours: 7.5,
    dailyScheduleNote: "Morning workouts at 7 AM",
    sleepRoutineNote: "10:30 PM to 6:00 AM",
    blueprintSummary: "4-day hypertrophy split with balanced Indian protein meals.",
    xp: 250,
    level: 2,
    streakDays: 3,
    profilePublic: true,
    onboardingDone: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are blocked from all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID)));
  await assertFails(
    unauthDb.collection("arena_profiles").where("arenaVisible", "==", true).get()
  );
  await assertFails(unauthDb.collection("store_products").get());
  await assertFails(unauthDb.collection("store_orders").get());
});

test("User profile: owner create, partial updates, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserProfile(ALICE_UID))
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 350,
      level: 3,
      streakDays: 4,
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 999,
      isAdmin: true,
      updatedAt: pastDate(1000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      xp: 0,
      updatedAt: pastDate(1000),
    })
  );
});

test("Workouts, meals, dailyLogs, habits, personalRecords, savedRecipes enforce ownership and schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("w_1").set({
      userId: ALICE_UID,
      title: "Upper Body Hypertrophy",
      category: "strength",
      durationMin: 45,
      caloriesBurned: 320,
      difficulty: "intermediate",
      exercisesCount: 6,
      notes: "Focused on controlled eccentric",
      completed: true,
      dateKey: "2026-11-23",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("workouts").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("meals").doc("m_1").set({
      userId: ALICE_UID,
      name: "Paneer Bhurji & 2 Roti",
      mealType: "lunch",
      calories: 540,
      proteinG: 28.5,
      carbsG: 52.0,
      fatG: 22.0,
      fiberG: 6.5,
      servingDesc: "1 bowl + 2 whole wheat rotis",
      aiEstimated: false,
      dateKey: "2026-11-23",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("meals").doc("m_2").set({
      id: "m_2",
      userId: ALICE_UID,
      name: "2 Boiled Eggs",
      mealType: "snack",
      calories: 140,
      proteinG: 12.0,
      carbsG: 1.0,
      fatG: 10.0,
      fiberG: 0.0,
      servingDesc: "2 large eggs",
      aiEstimated: false,
      dateKey: "2026-11-23",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-11-23").set({
      userId: ALICE_UID,
      dateKey: "2026-11-23",
      waterMl: 1250,
      stepsCount: 5400,
      sleepQuality: 4,
      energyLevel: 4,
      moodScore: 5,
      sorenessLevel: 2,
      stressLevel: 2,
      readinessScore: 84,
      readinessLabel: "High Energy",
      completedHabits: ["h_1"],
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyLogs").doc("2026-11-23").update({
      waterMl: 1500,
      stepsCount: 5400,
      updatedAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedRecipes").doc("r_1").set({
      userId: ALICE_UID,
      title: "Spiced Grilled Chicken & Quinoa",
      category: "Chicken",
      prepMin: 15,
      cookMin: 20,
      proteinG: 46.0,
      calories: 490,
      carbsG: 42.0,
      fatG: 12.0,
      ingredients: ["200g chicken breast", "100g cooked quinoa", "1 tsp olive oil"],
      steps: ["Marinate chicken", "Grill until internal temp reaches 74C"],
      safetyNote: "Wash hands after handling raw poultry.",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Arena profiles: filtered public query succeeds; unfiltered query fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(5000);

  await assertSucceeds(
    aliceDb.collection("arena_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aarav S.",
      fitnessGoal: "build_muscle",
      xp: 450,
      level: 3,
      streakDays: 5,
      workoutsCount: 12,
      latestMilestone: "Completed 7-Day Protein Streak",
      arenaVisible: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    bobDb.collection("arena_profiles").where("arenaVisible", "==", true).get()
  );
  await assertFails(bobDb.collection("arena_profiles").get());
  await assertFails(
    bobDb.collection("arena_profiles").doc(ALICE_UID).update({
      xp: 0,
      updatedAt: pastDate(1000),
    })
  );
});

test("FitSphere Store: admin & vendor catalog management, email spoof defense, reviews", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "sathwikreddy2017@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: "sathwikreddy2017@gmail.com",
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  // Unverified email spoof cannot create verified vendor
  await assertFails(
    spoofAdminDb.collection("store_vendors").doc("v_spoof").set({
      ownerUid: "spoof_uid",
      name: "Spoof Vendor",
      description: "Attempt",
      specialty: "Supplements",
      deliveryEstimate: "2 days",
      verified: true,
      ratingAvg: 5.0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Verified admin creates official verified vendor
  await assertSucceeds(
    adminDb.collection("store_vendors").doc("v_puremacro").set({
      ownerUid: ADMIN_UID,
      name: "PureMacro Labs",
      description: "Lab-tested protein and fitness staples",
      specialty: "Supplements",
      deliveryEstimate: "1-2 days",
      verified: true,
      ratingAvg: 4.8,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular user registers own vendor (verified must be false)
  await assertSucceeds(
    bobDb.collection("store_vendors").doc("v_bob").set({
      ownerUid: BOB_UID,
      name: "Bob Healthy Kitchen",
      description: "Fresh grilled bowls",
      specialty: "Meals",
      deliveryEstimate: "30-40 mins",
      verified: false,
      ratingAvg: 4.5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Vendor creates product under their own vendor
  await assertSucceeds(
    bobDb.collection("store_products").doc("p_bob_bar").set({
      vendorId: "v_bob",
      vendorOwnerUid: BOB_UID,
      vendorName: "Bob Healthy Kitchen",
      vendorVerified: false,
      name: "Roasted Almond Protein Bar",
      brand: "Bob Fuel",
      category: "protein_bars",
      description: "Balanced whole-food protein bar.",
      priceInr: 120,
      mrpInr: 140,
      servingSize: "50g bar",
      proteinPerServingG: 20.0,
      caloriesPerServing: 210,
      ingredients: ["Almonds", "Whey crisp", "Dates"],
      allergens: ["Tree Nuts", "Dairy"],
      availableSizes: ["Single Bar", "Box of 6"],
      vegetarian: true,
      vegan: false,
      safetyNotice: "Food supplement; check nut allergen.",
      foodAlternativeTip: "Or pair roasted almonds with Greek yogurt.",
      imageKey: "creatine_bars",
      stockCount: 50,
      available: true,
      ratingAvg: 4.6,
      reviewCount: 4,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice cannot hijack Bob's product details
  await assertFails(
    aliceDb.collection("store_products").doc("p_bob_bar").update({
      priceInr: 1,
      updatedAt: pastDate(1000),
    })
  );

  // Alice can write a product review
  await assertSucceeds(
    aliceDb.collection("store_products").doc("p_bob_bar").collection("reviews").doc("rev_1").set({
      userId: ALICE_UID,
      userName: "Aarav",
      targetId: "p_bob_bar",
      targetType: "product",
      rating: 5,
      comment: "Great crunch and clean ingredient list!",
      verifiedBuyer: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("FitSphere Store: Cart, PII addresses, subscriptions, orders & tracking isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  // Cart & Address owner-only PII
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      userId: ALICE_UID,
      label: "Home",
      fullName: "Aarav Sharma",
      phone: "9876543210",
      streetLine: "42 MG Road, Indiranagar",
      city: "Bengaluru",
      pincode: "560038",
      defaultAddress: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").get());

  // Subscription requires confirmedConsent == true
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("sub_1").set({
      userId: ALICE_UID,
      title: "7-Day Muscle Pack",
      itemId: "bundle_muscle_7d",
      itemType: "bundle",
      variantLabel: "Weekly",
      vendorId: "v_kitchen",
      vendorName: "FitSphere Kitchen",
      frequency: "weekly",
      quantity: 1,
      pricePerDeliveryInr: 1999,
      status: "active",
      nextDeliveryDateKey: "2026-11-30",
      confirmedConsent: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("subscriptions").doc("sub_1").set({
      userId: ALICE_UID,
      title: "7-Day Muscle Pack",
      itemId: "bundle_muscle_7d",
      itemType: "bundle",
      variantLabel: "Weekly",
      vendorId: "v_kitchen",
      vendorName: "FitSphere Kitchen",
      frequency: "weekly",
      quantity: 1,
      pricePerDeliveryInr: 1999,
      status: "active",
      nextDeliveryDateKey: "2026-11-30",
      confirmedConsent: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // StoreOrder: Alice places order assigned to Bob's vendor
  await assertSucceeds(
    aliceDb.collection("store_orders").doc("ord_101").set({
      userId: ALICE_UID,
      customerName: "Aarav Sharma",
      vendorId: "v_bob",
      vendorOwnerUid: BOB_UID,
      vendorName: "Bob Healthy Kitchen",
      items: [{ itemId: "p_bob_bar", title: "Protein Bar", quantity: 2, unitPriceInr: 120 }],
      subtotalInr: 240,
      discountInr: 0,
      deliveryFeeInr: 49,
      totalInr: 289,
      addressSummary: "42 MG Road, Indiranagar",
      city: "Bengaluru",
      pincode: "560038",
      paymentMethod: "cod",
      paymentStatus: "pending_cod",
      status: "placed",
      dateKey: "2026-11-23",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Razorpay order without paymentReference is rejected (no simulated paid orders)
  await assertFails(
    aliceDb.collection("store_orders").doc("ord_fake_pay").set({
      userId: ALICE_UID,
      customerName: "Aarav Sharma",
      vendorId: "v_bob",
      vendorOwnerUid: BOB_UID,
      vendorName: "Bob Healthy Kitchen",
      items: [{ itemId: "p_bob_bar", title: "Protein Bar", quantity: 1, unitPriceInr: 120 }],
      subtotalInr: 120,
      discountInr: 0,
      deliveryFeeInr: 49,
      totalInr: 169,
      addressSummary: "42 MG Road",
      city: "Bengaluru",
      pincode: "560038",
      paymentMethod: "razorpay",
      paymentStatus: "paid",
      status: "placed",
      dateKey: "2026-11-23",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Alice queries own orders; unfiltered query rejected
  await assertSucceeds(aliceDb.collection("store_orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("store_orders").get());

  // Buyer cannot mark own order delivered
  await assertFails(
    aliceDb.collection("store_orders").doc("ord_101").update({
      status: "delivered",
      updatedAt: pastDate(1000),
    })
  );

  // Vendor Bob updates status & real seller tracking info
  await assertSucceeds(
    bobDb.collection("store_orders").doc("ord_101").update({
      status: "dispatched",
      carrierName: "FitSphere Express",
      trackingCode: "FSE992104",
      trackingNote: "Picked up from kitchen hub",
      estimatedDelivery: "Today, 7:30 PM",
      updatedAt: pastDate(1000),
    })
  );

  // Buyer Alice cancels order only when placed/confirmed (should fail now that it is dispatched)
  await assertFails(
    aliceDb.collection("store_orders").doc("ord_101").update({
      status: "cancelled",
      updatedAt: pastDate(500),
    })
  );
});
