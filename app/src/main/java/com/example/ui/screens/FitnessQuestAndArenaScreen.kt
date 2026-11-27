package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ArenaProfile
import com.example.data.model.QuestChallenge
import com.example.data.model.UserProfile
import com.example.ui.theme.AmberEnergy
import com.example.ui.theme.EmeraldPulse
import com.example.ui.theme.GlassCard
import com.example.ui.theme.ProgressRingCanvas
import com.example.ui.theme.SectionHeader
import com.example.ui.theme.VioletQuest

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun FitnessQuestScreen(
    profile: UserProfile,
    quests: List<QuestChallenge>,
    arenaLeaderboard: List<ArenaProfile>,
    onTogglePublicProfile: (Boolean) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Fitness Quest", "Social Arena")

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        if (selectedTab == 0) {
            val levelXpBase = (profile.level - 1L) * 500L
            val xpInLevel = (profile.xp - levelXpBase).coerceIn(0L, 500L)
            val unlockedBadges = quests.filter { it.current >= it.target }.map { it.badgeName }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlassCard(accentBorder = true) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            ProgressRingCanvas(
                                progress = xpInLevel / 500f,
                                ringColor = VioletQuest,
                                size = 90.dp,
                                centerLabel = "Lvl ${profile.level}",
                                centerSubLabel = "${profile.xp} XP"
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Fitness Quest Progression", style = MaterialTheme.typography.titleMedium)
                                Text("${500L - xpInLevel} XP to Level ${profile.level + 1}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AmberEnergy, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("${profile.streakDays} Day Active Streak", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }

                item {
                    GlassCard {
                        Text("Achievement Badges", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            quests.forEach { q ->
                                val earned = q.badgeName in unlockedBadges
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (earned) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                ) {
                                    Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.MilitaryTech,
                                            contentDescription = q.badgeName,
                                            tint = if (earned) AmberEnergy else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            q.badgeName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (earned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    SectionHeader(title = "Daily & Weekly Challenges", subtitle = "Complete workouts, hydration, walking & habits to earn XP")
                }

                items(quests.size) { idx ->
                    val q = quests[idx]
                    val done = q.current >= q.target
                    GlassCard(accentBorder = done) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (done) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                contentDescription = q.title,
                                tint = if (done) MaterialTheme.colorScheme.primary else VioletQuest
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${q.title} ${if (q.weekly) "(Weekly)" else "(Daily)"}", style = MaterialTheme.typography.titleSmall)
                                Text(q.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("+${q.xpReward} XP", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { (q.current.toFloat() / q.target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                            color = if (done) MaterialTheme.colorScheme.primary else VioletQuest
                        )
                        Spacer(Modifier.height(4.dp))
                        Text("${q.current} / ${q.target}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    GlassCard(accentBorder = true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Social Fitness Arena", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    if (profile.profilePublic) "Public Profile: Sharing XP, Level, Streak & Milestones (no private health data)."
                                    else "Private Mode: Only you can see your stats. Toggle on to join the weekly leaderboard.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = profile.profilePublic,
                                onCheckedChange = onTogglePublicProfile
                            )
                        }
                    }
                }

                item {
                    SectionHeader(
                        title = "Arena Leaderboard",
                        subtitle = "${arenaLeaderboard.size} active opt-in athletes"
                    )
                }

                if (arenaLeaderboard.isEmpty()) {
                    item {
                        GlassCard {
                            Text(
                                "No public athletes in the Arena yet. Toggle Public Profile ON above to post your milestone and start the weekly competition!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    itemsIndexed(arenaLeaderboard, key = { _, item -> item.userId }) { rank, entry ->
                        val isMe = entry.userId == profile.userId
                        GlassCard(accentBorder = isMe) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "#${rank + 1}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (rank == 0) AmberEnergy else MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${entry.displayName}${if (isMe) " (You)" else ""}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        "Lvl ${entry.level} • ${entry.streakDays}d streak • ${entry.workoutsCount} workouts",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(entry.latestMilestone, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text("${entry.xp} XP", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
