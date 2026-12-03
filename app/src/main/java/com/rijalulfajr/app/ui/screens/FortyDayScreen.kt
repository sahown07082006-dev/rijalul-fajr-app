package com.rijalulfajr.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rijalulfajr.app.data.BengaliFormat
import com.rijalulfajr.app.data.ChallengeState
import com.rijalulfajr.app.data.FajrInspirationsRepository
import com.rijalulfajr.app.data.RankTier
import com.rijalulfajr.app.ui.components.DawnCard
import com.rijalulfajr.app.ui.components.ScreenHeader
import com.rijalulfajr.app.ui.components.StatBadge
import com.rijalulfajr.app.ui.theme.DarkDawnColors

@Composable
fun FortyDayScreen(
    challenge: ChallengeState,
    inspirationIndex: Int,
    onToggleTodayCheckIn: () -> Unit,
    onNextInspiration: () -> Unit,
    onResetChallenge: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }
    val inspiration = FajrInspirationsRepository.items[
        inspirationIndex.coerceIn(0, FajrInspirationsRepository.items.lastIndex)
    ]

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader(
            title = "রিজালুল ফজর",
            subtitle = "৪০ দিনের ফজর জামাত চ্যালেঞ্জ",
            trailing = {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkDawnColors.AmberTint,
                    border = BorderStroke(1.dp, DarkDawnColors.GoldenAmber.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = DarkDawnColors.GoldenAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${BengaliFormat.toBengaliDigits(challenge.currentStreak)} দিন",
                            style = MaterialTheme.typography.labelLarge,
                            color = DarkDawnColors.DawnGoldLight
                        )
                    }
                }
            }
        )

        // Hero Rank & Progress Card
        HeroRankCard(challenge = challenge)

        // Prominent Check-in CTA
        CheckInActionCard(
            isCheckedInToday = challenge.isCheckedInToday,
            totalDays = challenge.totalDays,
            onToggleCheckIn = onToggleTodayCheckIn
        )

        // 40-Lamp Visual Path
        LampPathCard(
            litCount = challenge.litLampsCount,
            isCheckedInToday = challenge.isCheckedInToday
        )

        // Daily Inspiration Card
        DawnCard(
            containerColor = DarkDawnColors.SurfaceNavy,
            borderColor = DarkDawnColors.GoldenAmber.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = DarkDawnColors.GoldenAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ভোরের অনুপ্রেরণা • ${inspiration.sourceTypeBn}",
                        style = MaterialTheme.typography.labelLarge,
                        color = DarkDawnColors.DawnGoldLight
                    )
                }
                IconButton(
                    onClick = onNextInspiration,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "পরবর্তী বাণী",
                        tint = DarkDawnColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "“${inspiration.textBn}”",
                style = MaterialTheme.typography.bodyLarge,
                color = DarkDawnColors.TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "— ${inspiration.referenceBn}",
                style = MaterialTheme.typography.labelMedium,
                color = DarkDawnColors.GoldenAmber
            )
        }

        // Subtle Reset Option
        if (challenge.totalDays > 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = { showResetDialog = true }) {
                    Text(
                        text = "চ্যালেঞ্জ নতুন করে শুরু করুন",
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkDawnColors.TextMuted
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = DarkDawnColors.SurfaceElevated,
            title = {
                Text(
                    text = "নতুন করে শুরু করবেন?",
                    color = DarkDawnColors.TextPrimary
                )
            },
            text = {
                Text(
                    text = "এতে আপনার ৪০ দিনের প্রদীপ ও বর্তমান স্ট্রিক মুছে শূন্য থেকে শুরু হবে।",
                    color = DarkDawnColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetChallenge()
                    }
                ) {
                    Text("হ্যাঁ, রিসেট করুন", color = DarkDawnColors.DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("বাতিল", color = DarkDawnColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun HeroRankCard(challenge: ChallengeState) {
    val rank = challenge.rank
    val progress = (challenge.litLampsCount / 40f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        DarkDawnColors.SurfaceElevated,
                        Color(0xFF1A2A4A),
                        Color(0xFF232B45)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = DarkDawnColors.GoldenAmber.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(DarkDawnColors.AmberTint)
                            .border(1.5.dp, DarkDawnColors.GoldenAmber, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MilitaryTech,
                            contentDescription = null,
                            tint = DarkDawnColors.DawnGoldLight,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "বর্তমান মর্যাদা",
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkDawnColors.TextSecondary
                        )
                        Text(
                            text = rank.titleBn,
                            style = MaterialTheme.typography.titleLarge,
                            color = DarkDawnColors.DawnGoldLight
                        )
                        Text(
                            text = rank.subtitleBn,
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkDawnColors.TextSecondary
                        )
                    }
                }
            }

            // Rank Tier Ladder
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RankTier.entries.forEach { tier ->
                    val unlocked = challenge.totalDays >= tier.minDays
                    val isCurrent = tier == rank
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isCurrent -> DarkDawnColors.GoldenAmber.copy(alpha = 0.22f)
                            unlocked -> DarkDawnColors.EmeraldTint
                            else -> DarkDawnColors.NightNavy.copy(alpha = 0.6f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isCurrent -> DarkDawnColors.GoldenAmber
                                unlocked -> DarkDawnColors.EmeraldGlow.copy(alpha = 0.5f)
                                else -> DarkDawnColors.BorderNavy
                            }
                        )
                    ) {
                        Text(
                            text = tier.titleBn,
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.sp),
                            color = when {
                                isCurrent -> DarkDawnColors.DawnGoldLight
                                unlocked -> DarkDawnColors.EmeraldGlow
                                else -> DarkDawnColors.TextMuted
                            },
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Progress toward 40 days
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (rank.nextMilestone != null) {
                            val remaining = (rank.nextMilestone - challenge.totalDays).coerceAtLeast(1)
                            "পরবর্তী ধাপে আর ${BengaliFormat.toBengaliDigits(remaining)} দিন বাকি"
                        } else {
                            "মাশাআল্লাহ! ৪০ দিনের চ্যালেঞ্জ পূর্ণ হয়েছে"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkDawnColors.TextSecondary
                    )
                    Text(
                        text = "${BengaliFormat.toBengaliDigits(challenge.litLampsCount)} / ৪০",
                        style = MaterialTheme.typography.labelLarge,
                        color = DarkDawnColors.DawnGoldLight
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = DarkDawnColors.GoldenAmber,
                    trackColor = DarkDawnColors.NightNavy
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    label = "টানা স্ট্রিক",
                    value = "${BengaliFormat.toBengaliDigits(challenge.currentStreak)} দিন",
                    accentColor = DarkDawnColors.DawnGoldLight,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = "সর্বোচ্চ স্ট্রিক",
                    value = "${BengaliFormat.toBengaliDigits(challenge.bestStreak)} দিন",
                    accentColor = DarkDawnColors.EmeraldGlow,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CheckInActionCard(
    isCheckedInToday: Boolean,
    totalDays: Int,
    onToggleCheckIn: () -> Unit
) {
    if (!isCheckedInToday) {
        Button(
            onClick = onToggleCheckIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkDawnColors.GoldenAmber,
                contentColor = DarkDawnColors.NightNavy
            ),
            contentPadding = PaddingValues(horizontal = 20.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WbTwilight,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "আজ ফজর জামাতে পড়েছি",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        DawnCard(
            containerColor = DarkDawnColors.EmeraldTint,
            borderColor = DarkDawnColors.EmeraldGlow.copy(alpha = 0.6f),
            contentPadding = 16.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = DarkDawnColors.EmeraldGlow,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "আলহামদুলিল্লাহ! আজকের ফজর সম্পন্ন",
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkDawnColors.TextPrimary
                        )
                        Text(
                            text = "মোট ${BengaliFormat.toBengaliDigits(totalDays)} দিন পূর্ণ হয়েছে",
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkDawnColors.EmeraldGlow
                        )
                    }
                }
                OutlinedButton(
                    onClick = onToggleCheckIn,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DarkDawnColors.BorderNavy),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "বাতিল",
                        style = MaterialTheme.typography.labelMedium,
                        color = DarkDawnColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun LampPathCard(
    litCount: Int,
    isCheckedInToday: Boolean
) {
    DawnCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = DarkDawnColors.GoldenAmber,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "৪০ দিনের নূরানী প্রদীপ",
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkDawnColors.TextPrimary
                )
            }
            Text(
                text = "${BengaliFormat.toBengaliDigits(litCount)} / ৪০ জ্বলছে",
                style = MaterialTheme.typography.labelLarge,
                color = DarkDawnColors.DawnGoldLight
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 8 rows x 5 columns = 40 lamps
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            for (row in 0 until 8) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0 until 5) {
                        val index = row * 5 + col
                        val isLit = index < litCount
                        val isNextTarget = index == litCount && !isCheckedInToday

                        LampCell(
                            dayNumber = index + 1,
                            isLit = isLit,
                            isNextTarget = isNextTarget,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LampCell(
    dayNumber: Int,
    isLit: Boolean,
    isNextTarget: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            isLit -> Color(0xFF2D2212)
            isNextTarget -> DarkDawnColors.SurfaceElevated
            else -> DarkDawnColors.NightNavy.copy(alpha = 0.75f)
        },
        animationSpec = tween(durationMillis = 350),
        label = "lampBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isLit -> DarkDawnColors.GoldenAmber
            isNextTarget -> DarkDawnColors.GoldenAmber.copy(alpha = 0.45f)
            else -> DarkDawnColors.BorderNavy
        },
        animationSpec = tween(durationMillis = 350),
        label = "lampBorder"
    )

    Surface(
        modifier = modifier.aspectRatio(0.95f),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (isLit) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Lightbulb,
                contentDescription = "দিন ${BengaliFormat.toBengaliDigits(dayNumber)}",
                tint = when {
                    isLit -> DarkDawnColors.DawnGoldLight
                    isNextTarget -> DarkDawnColors.GoldenAmber.copy(alpha = 0.45f)
                    else -> DarkDawnColors.TextMuted.copy(alpha = 0.45f)
                },
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = BengaliFormat.toBengaliDigits(dayNumber),
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                fontWeight = if (isLit) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isLit -> DarkDawnColors.DawnGoldLight
                    isNextTarget -> DarkDawnColors.TextSecondary
                    else -> DarkDawnColors.TextMuted
                }
            )
        }
    }
}
