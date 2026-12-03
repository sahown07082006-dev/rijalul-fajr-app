package com.rijalulfajr.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rijalulfajr.app.data.BengaliFormat
import com.rijalulfajr.app.data.DailyPrayersState
import com.rijalulfajr.app.data.PrayerStatus
import com.rijalulfajr.app.data.PrayerType
import com.rijalulfajr.app.ui.components.DawnCard
import com.rijalulfajr.app.ui.components.ScreenHeader
import com.rijalulfajr.app.ui.components.StatBadge
import com.rijalulfajr.app.ui.theme.DarkDawnColors

@Composable
fun FivePrayersScreen(
    dailyPrayers: DailyPrayersState,
    onUpdateStatus: (PrayerType, PrayerStatus) -> Unit,
    modifier: Modifier = Modifier
) {
    val completed = dailyPrayers.completedCount
    val jamaat = dailyPrayers.jamaatCount
    val progress = (completed / 5f).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            title = "দৈনিক ৫ ওয়াক্ত",
            subtitle = BengaliFormat.formatTodayBn()
        )

        // Daily Progress Summary
        DawnCard(
            containerColor = DarkDawnColors.SurfaceElevated,
            borderColor = DarkDawnColors.GoldenAmber.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = null,
                        tint = DarkDawnColors.GoldenAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "আজকের সালাত অগ্রগতি",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkDawnColors.TextPrimary
                    )
                }
                Text(
                    text = "${BengaliFormat.toBengaliDigits(completed)} / ৫ ওয়াক্ত",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (completed == 5) DarkDawnColors.EmeraldGlow else DarkDawnColors.DawnGoldLight
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = if (completed == 5) DarkDawnColors.EmeraldGlow else DarkDawnColors.GoldenAmber,
                trackColor = DarkDawnColors.NightNavy
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    label = "জামাতে আদায়",
                    value = "${BengaliFormat.toBengaliDigits(jamaat)} ওয়াক্ত",
                    accentColor = DarkDawnColors.EmeraldGlow,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = "বাকি আছে",
                    value = "${BengaliFormat.toBengaliDigits(5 - completed)} ওয়াক্ত",
                    accentColor = DarkDawnColors.TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 5 Prayer Cards
        PrayerType.entries.forEach { prayer ->
            val currentStatus = dailyPrayers.statuses[prayer] ?: PrayerStatus.PENDING
            PrayerRowCard(
                prayer = prayer,
                status = currentStatus,
                onSelectStatus = { newStatus -> onUpdateStatus(prayer, newStatus) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun PrayerRowCard(
    prayer: PrayerType,
    status: PrayerStatus,
    onSelectStatus: (PrayerStatus) -> Unit
) {
    val icon = prayerIcon(prayer)
    val accentColor = when (status) {
        PrayerStatus.JAMAAT -> DarkDawnColors.EmeraldGlow
        PrayerStatus.ALONE -> DarkDawnColors.SkyCalm
        PrayerStatus.PENDING -> DarkDawnColors.TextMuted
    }

    DawnCard(
        borderColor = when (status) {
            PrayerStatus.JAMAAT -> DarkDawnColors.EmeraldGlow.copy(alpha = 0.5f)
            PrayerStatus.ALONE -> DarkDawnColors.SkyCalm.copy(alpha = 0.45f)
            PrayerStatus.PENDING -> DarkDawnColors.BorderNavy
        },
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = prayer.nameBn,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prayer.nameBn,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkDawnColors.TextPrimary
                )
                Text(
                    text = prayer.subtitleBn,
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkDawnColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3-way segmented selector: জামাত / একাকী / বাকি
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DarkDawnColors.NightNavy)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrayerStatus.entries.forEach { option ->
                val isSelected = option == status
                val chipBg = when {
                    isSelected && option == PrayerStatus.JAMAAT -> DarkDawnColors.EmeraldTint
                    isSelected && option == PrayerStatus.ALONE -> DarkDawnColors.SkyTint
                    isSelected -> DarkDawnColors.SurfaceElevated
                    else -> Color.Transparent
                }
                val chipBorder = when {
                    isSelected && option == PrayerStatus.JAMAAT -> DarkDawnColors.EmeraldGlow
                    isSelected && option == PrayerStatus.ALONE -> DarkDawnColors.SkyCalm
                    isSelected -> DarkDawnColors.BorderNavy
                    else -> Color.Transparent
                }
                val chipText = when {
                    isSelected && option == PrayerStatus.JAMAAT -> DarkDawnColors.EmeraldGlow
                    isSelected && option == PrayerStatus.ALONE -> DarkDawnColors.SkyCalm
                    isSelected -> DarkDawnColors.TextPrimary
                    else -> DarkDawnColors.TextMuted
                }

                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSelectStatus(option) },
                    shape = RoundedCornerShape(9.dp),
                    color = chipBg,
                    border = if (isSelected) BorderStroke(1.dp, chipBorder) else null
                ) {
                    Text(
                        text = option.labelBn,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = chipText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
            }
        }
    }
}

private fun prayerIcon(prayer: PrayerType): ImageVector = when (prayer) {
    PrayerType.FAJR -> Icons.Rounded.WbTwilight
    PrayerType.DHUHR -> Icons.Rounded.WbSunny
    PrayerType.ASR -> Icons.Rounded.WbSunny
    PrayerType.MAGHRIB -> Icons.Rounded.Brightness3
    PrayerType.ISHA -> Icons.Rounded.NightsStay
}
