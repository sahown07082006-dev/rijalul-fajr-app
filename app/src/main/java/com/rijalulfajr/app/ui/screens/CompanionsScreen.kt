package com.rijalulfajr.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rijalulfajr.app.data.BengaliFormat
import com.rijalulfajr.app.data.CompanionMember
import com.rijalulfajr.app.ui.components.DawnCard
import com.rijalulfajr.app.ui.components.ScreenHeader
import com.rijalulfajr.app.ui.components.StatBadge
import com.rijalulfajr.app.ui.theme.DarkDawnColors

@Composable
fun CompanionsScreen(
    companions: List<CompanionMember>,
    onAddCompanion: (name: String, relation: String) -> Unit,
    onAdjustCount: (id: String, delta: Int) -> Unit,
    onRemoveCompanion: (id: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var memberPendingDelete by remember { mutableStateOf<CompanionMember?>(null) }

    val totalGroupFajr = companions.sumOf { it.fajrCount }
    val topLeader = companions.firstOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            title = "ফজরের সাথী",
            subtitle = "পরিবার ও বন্ধুদের নিয়ে অনুপ্রেরণামূলক লিডারবোর্ড",
            trailing = {
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkDawnColors.GoldenAmber,
                        contentColor = DarkDawnColors.NightNavy
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("যোগ করুন", style = MaterialTheme.typography.labelLarge)
                }
            }
        )

        // Group Summary Card
        DawnCard(
            containerColor = DarkDawnColors.SurfaceElevated,
            borderColor = DarkDawnColors.GoldenAmber.copy(alpha = 0.4f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = DarkDawnColors.GoldenAmber,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "দলীয় অর্জন",
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkDawnColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatBadge(
                    label = "মোট সাথী",
                    value = "${BengaliFormat.toBengaliDigits(companions.size)} জন",
                    accentColor = DarkDawnColors.DawnGoldLight,
                    modifier = Modifier.weight(1f)
                )
                StatBadge(
                    label = "দলীয় ফজর",
                    value = "${BengaliFormat.toBengaliDigits(totalGroupFajr)} বার",
                    accentColor = DarkDawnColors.EmeraldGlow,
                    modifier = Modifier.weight(1f)
                )
            }
            if (topLeader != null && topLeader.fajrCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "শীর্ষে আছেন: ${topLeader.name} (${BengaliFormat.toBengaliDigits(topLeader.fajrCount)} বার ফজর)",
                    style = MaterialTheme.typography.labelLarge,
                    color = DarkDawnColors.DawnGoldLight
                )
            }
        }

        if (companions.isEmpty()) {
            DawnCard(contentPadding = 24.dp) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(DarkDawnColors.AmberTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = DarkDawnColors.GoldenAmber,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = "এখনও কোনো সাথী যোগ করা হয়নি",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkDawnColors.TextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "সন্তান, ভাই-বোন বা মসজিদের বন্ধুদের যোগ করে একসাথে ফজরের জামাতে উৎসাহ জোগান।",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DarkDawnColors.TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkDawnColors.GoldenAmber,
                            contentColor = DarkDawnColors.NightNavy
                        )
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("প্রথম সাথী যোগ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            companions.forEachIndexed { index, member ->
                CompanionLeaderboardCard(
                    rankPosition = index + 1,
                    member = member,
                    onIncrement = { onAdjustCount(member.id, 1) },
                    onDecrement = { onAdjustCount(member.id, -1) },
                    onRequestDelete = { memberPendingDelete = member }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showAddDialog) {
        AddCompanionDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, relation ->
                onAddCompanion(name, relation)
                showAddDialog = false
            }
        )
    }

    val pendingDelete = memberPendingDelete
    if (pendingDelete != null) {
        AlertDialog(
            onDismissRequest = { memberPendingDelete = null },
            containerColor = DarkDawnColors.SurfaceElevated,
            title = {
                Text("সাথীকে তালিকা থেকে বাদ দেবেন?", color = DarkDawnColors.TextPrimary)
            },
            text = {
                Text(
                    text = "“${pendingDelete.name}” এবং তার ফজর হিসাব তালিকা থেকে মুছে যাবে।",
                    color = DarkDawnColors.TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRemoveCompanion(pendingDelete.id)
                        memberPendingDelete = null
                    }
                ) {
                    Text("মুছে ফেলুন", color = DarkDawnColors.DangerRose)
                }
            },
            dismissButton = {
                TextButton(onClick = { memberPendingDelete = null }) {
                    Text("বাতিল", color = DarkDawnColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun CompanionLeaderboardCard(
    rankPosition: Int,
    member: CompanionMember,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val rankColor = when (rankPosition) {
        1 -> DarkDawnColors.DawnGoldLight
        2 -> Color(0xFFCBD5E1)
        3 -> Color(0xFFE09F67)
        else -> DarkDawnColors.TextSecondary
    }

    DawnCard(
        borderColor = if (rankPosition == 1 && member.fajrCount > 0) {
            DarkDawnColors.GoldenAmber.copy(alpha = 0.55f)
        } else {
            DarkDawnColors.BorderNavy
        },
        contentPadding = 14.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(rankColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = BengaliFormat.toBengaliDigits(rankPosition),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = rankColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkDawnColors.TextPrimary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DarkDawnColors.SurfaceElevated
                    ) {
                        Text(
                            text = member.relation,
                            style = MaterialTheme.typography.labelMedium,
                            color = DarkDawnColors.TextSecondary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${BengaliFormat.toBengaliDigits(member.fajrCount)} বার ফজর",
                        style = MaterialTheme.typography.labelLarge,
                        color = DarkDawnColors.DawnGoldLight
                    )
                }
            }

            IconButton(onClick = onRequestDelete) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "মুছুন",
                    tint = DarkDawnColors.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onDecrement,
                enabled = member.fajrCount > 0,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, DarkDawnColors.BorderNavy),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text("-১", color = DarkDawnColors.TextSecondary)
            }

            Button(
                onClick = onIncrement,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkDawnColors.AmberTint,
                    contentColor = DarkDawnColors.DawnGoldLight
                ),
                border = BorderStroke(1.dp, DarkDawnColors.GoldenAmber.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "১ ফজর যোগ করুন",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddCompanionDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, relation: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val relationOptions = listOf("সন্তান", "বন্ধু", "ভাই", "বোন", "পরিবার")
    var selectedRelation by remember { mutableStateOf(relationOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkDawnColors.SurfaceElevated,
        title = {
            Text("নতুন সাথী যোগ করুন", color = DarkDawnColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("নাম লিখুন") },
                    placeholder = { Text("যেমন: আব্দুল্লাহ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DarkDawnColors.GoldenAmber,
                        unfocusedBorderColor = DarkDawnColors.BorderNavy,
                        focusedLabelColor = DarkDawnColors.GoldenAmber,
                        unfocusedLabelColor = DarkDawnColors.TextSecondary,
                        focusedTextColor = DarkDawnColors.TextPrimary,
                        unfocusedTextColor = DarkDawnColors.TextPrimary
                    )
                )

                Text(
                    text = "সম্পর্ক নির্বাচন করুন",
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkDawnColors.TextSecondary
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    relationOptions.forEach { relation ->
                        val selected = relation == selectedRelation
                        FilterChip(
                            selected = selected,
                            onClick = { selectedRelation = relation },
                            label = { Text(relation) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DarkDawnColors.AmberTint,
                                selectedLabelColor = DarkDawnColors.DawnGoldLight,
                                containerColor = DarkDawnColors.NightNavy,
                                labelColor = DarkDawnColors.TextSecondary
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, selectedRelation) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkDawnColors.GoldenAmber,
                    contentColor = DarkDawnColors.NightNavy
                )
            ) {
                Text("যোগ করুন", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = DarkDawnColors.TextSecondary)
            }
        }
    )
}
