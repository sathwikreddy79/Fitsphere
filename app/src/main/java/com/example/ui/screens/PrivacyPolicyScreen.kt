package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.VioletQuest
import com.example.ui.theme.WellnessDisclaimerBanner

@Composable
fun PrivacyPolicyScreen(
    onBack: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("privacy_policy_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassCard(accentBorder = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PrivacyTip,
                                    contentDescription = "Privacy Policy",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FitSphere AI Privacy Policy",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Effective Date: November 24, 2026",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Your fitness, nutrition, and recovery records belong to you. FitSphere AI collects only the data needed to power your personal wellness dashboard, cloud sync, AI coaching, and store orders.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (onBack != null) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("privacy_policy_back_btn")
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Back")
                        }
                    }
                }
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.VerifiedUser,
                    tint = CyberCyan,
                    title = "1. Account & Authentication Data",
                    bullets = listOf(
                        "Google Sign-In (Credential Manager) & Firebase Authentication provide your display name, email address, unique user ID, and optional profile photo URL.",
                        "Anonymous access is disabled; your personal logs are always gated behind verified account authentication."
                    )
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.CloudDone,
                    tint = MaterialTheme.colorScheme.primary,
                    title = "2. Fitness, Nutrition & Wellness Records",
                    bullets = listOf(
                        "Onboarding preferences (fitness goal, age range, activity level, weight, dietary and cuisine preferences, equipment, and schedule notes).",
                        "Logged workouts, meal and macro entries, daily hydration, steps, readiness/sleep check-ins, habits, personal records, and saved recipes.",
                        "All wellness records are stored in Google Cloud Firestore and protected by zero-trust security rules scoped strictly to your user ID."
                    )
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.AutoAwesome,
                    tint = AmberEnergy,
                    title = "3. AI Coaching & Video Generation",
                    bullets = listOf(
                        "Prompts you submit to AI Coach, Protein Kitchen, Meal Estimator, My Blueprint, Video Learning Assistant, and AI Video Studio are processed via Firebase AI Logic (Gemini models) protected by Firebase App Check.",
                        "Relevant fitness/dietary context is sent only to generate the response or demonstration video you requested.",
                        "AI-generated workout and cooking demonstration videos created in AI Video Studio are saved locally in app-private storage on your device."
                    )
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.PhotoLibrary,
                    tint = EmeraldPulse,
                    title = "4. Media, Permissions & Local Storage",
                    bullets = listOf(
                        "FitSphere AI only declares network permissions (INTERNET and ACCESS_NETWORK_STATE).",
                        "When you attach a meal photo or pick a custom workout/cooking video, the app uses Android's zero-permission Photo Picker so we never scan or read your broader photo or file library.",
                        "Appearance theme preferences, favorite video IDs, and offline pack selections are stored locally via Jetpack DataStore."
                    )
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.ShoppingBag,
                    tint = VioletQuest,
                    title = "5. Arena Visibility & FitSphere Store",
                    bullets = listOf(
                        "Fitness Arena Leaderboard: Disabled by default. Only if you enable 'Social Fitness Arena Visibility' in Profile & Settings are your display name, level, XP, and streak shared; your meals, weight, and health logs remain private.",
                        "FitSphere Store: Cart items, delivery details, and order statuses are stored under your account. Payments are handled securely through Razorpay Checkout; FitSphere AI does not store raw card numbers."
                    )
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.DeleteForever,
                    tint = MaterialTheme.colorScheme.error,
                    title = "6. Your Privacy Rights & Data Deletion",
                    bullets = listOf(
                        "Access & Edit: Update your fitness profile, preferences, or Arena visibility anytime from Profile & Settings.",
                        "Full Erasure: Tap 'Delete All My Personal Data' in Profile & Settings to permanently remove your Firestore profile, workouts, meals, daily logs, habits, personal records, and saved recipes.",
                        "Children's Privacy: FitSphere AI is not directed to children under 13, and we do not knowingly collect personal information from children under 13."
                    )
                )
            }

            item {
                PolicySectionCard(
                    icon = Icons.Rounded.Lock,
                    tint = CyberCyan,
                    title = "7. Security & Policy Updates",
                    bullets = listOf(
                        "Data in transit is encrypted via HTTPS/TLS, and cloud storage access requires valid Firebase Auth tokens and App Check verification.",
                        "Material updates to this Privacy Policy will be reflected directly in this screen with an updated effective date."
                    )
                )
            }

            item {
                WellnessDisclaimerBanner(
                    text = "Wellness & Privacy Notice: FitSphere AI provides general fitness and nutrition guidance and is not a medical device. You control your cloud data and can delete it permanently at any time in Profile & Settings."
                )
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyModalDialog(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Privacy Policy",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_privacy_dialog_btn")
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close Privacy Policy")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                PrivacyPolicyScreen(onBack = onDismiss)
            }
        }
    }
}

@Composable
private fun PolicySectionCard(
    icon: ImageVector,
    tint: Color,
    title: String,
    bullets: List<String>
) {
    GlassCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = tint.copy(alpha = 0.15f),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(19.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            bullets.forEach { bullet ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tint,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = bullet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
