package com.rijalulfajr.app.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rijalulfajr.app.alarm.FajrAlarmScheduler
import com.rijalulfajr.app.alarm.NotificationHelper
import com.rijalulfajr.app.data.AlarmSettings
import com.rijalulfajr.app.data.BengaliFormat
import com.rijalulfajr.app.ui.components.DawnCard
import com.rijalulfajr.app.ui.components.ScreenHeader
import com.rijalulfajr.app.ui.theme.DarkDawnColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmScreen(
    alarmSettings: AlarmSettings,
    resumeTick: Int,
    onToggleAlarm: (Boolean) -> Unit,
    onSetAlarmTime: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var hasNotifPermission by remember {
        mutableStateOf(NotificationHelper.hasNotificationPermission(context))
    }
    var canExactAlarm by remember {
        mutableStateOf(FajrAlarmScheduler.canScheduleExactAlarms(context))
    }
    var showTimePicker by remember { mutableStateOf(false) }
    var testSentMessage by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            onToggleAlarm(true)
        }
    }

    // Re-check permissions whenever activity resumes (e.g., returning from system settings)
    LaunchedEffect(resumeTick) {
        hasNotifPermission = NotificationHelper.hasNotificationPermission(context)
        canExactAlarm = FajrAlarmScheduler.canScheduleExactAlarms(context)
    }

    val formattedTime = BengaliFormat.formatTimeBn(alarmSettings.hour, alarmSettings.minute)
    val nextDayLabel = if (FajrAlarmScheduler.isNextTriggerToday(alarmSettings.hour, alarmSettings.minute)) {
        "আজ $formattedTime"
    } else {
        "আগামীকাল $formattedTime"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader(
            title = "ফজর অ্যালার্ম",
            subtitle = "প্রতিদিন নির্ধারিত সময়ে জাগিয়ে তোলার রিমাইন্ডার"
        )

        // Android 13+ Notification Permission Card
        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            DawnCard(
                containerColor = DarkDawnColors.DangerTint,
                borderColor = DarkDawnColors.DangerRose.copy(alpha = 0.55f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = DarkDawnColors.DangerRose,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "নোটিফিকেশন অনুমতি প্রয়োজন",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkDawnColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ফজরের সময় অ্যালার্ম নোটিফিকেশন দেখানোর জন্য অ্যান্ড্রয়েড ১৩+ ডিভাইসে নোটিফিকেশনের অনুমতি দেওয়া জরুরি।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkDawnColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DarkDawnColors.GoldenAmber,
                            contentColor = DarkDawnColors.NightNavy
                        )
                    ) {
                        Text("অনুমতি দিন", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DarkDawnColors.BorderNavy)
                    ) {
                        Text("সেটিংস", color = DarkDawnColors.TextPrimary)
                    }
                }
            }
        }

        // Main Digital Dawn Clock Card
        DawnCard(
            containerColor = DarkDawnColors.SurfaceElevated,
            borderColor = if (alarmSettings.enabled) {
                DarkDawnColors.GoldenAmber.copy(alpha = 0.6f)
            } else {
                DarkDawnColors.BorderNavy
            }
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (alarmSettings.enabled) DarkDawnColors.AmberTint else DarkDawnColors.NightNavy
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = if (alarmSettings.enabled) {
                                DarkDawnColors.GoldenAmber
                            } else {
                                DarkDawnColors.TextMuted
                            },
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "দৈনিক ফজর রিমাইন্ডার",
                            style = MaterialTheme.typography.titleMedium,
                            color = DarkDawnColors.TextPrimary
                        )
                        Text(
                            text = if (alarmSettings.enabled) "সক্রিয় আছে" else "বন্ধ আছে",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (alarmSettings.enabled) {
                                DarkDawnColors.EmeraldGlow
                            } else {
                                DarkDawnColors.TextMuted
                            }
                        )
                    }
                }

                Switch(
                    checked = alarmSettings.enabled,
                    onCheckedChange = { checked ->
                        if (checked && !hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onToggleAlarm(checked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = DarkDawnColors.NightNavy,
                        checkedTrackColor = DarkDawnColors.GoldenAmber,
                        uncheckedThumbColor = DarkDawnColors.TextSecondary,
                        uncheckedTrackColor = DarkDawnColors.NightNavy
                    )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = formattedTime,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (alarmSettings.enabled) {
                        DarkDawnColors.DawnGoldLight
                    } else {
                        DarkDawnColors.TextSecondary
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (alarmSettings.enabled) {
                        "পরবর্তী রিমাইন্ডার: $nextDayLabel"
                    } else {
                        "সময় নির্বাচন করে অ্যালার্ম চালু করুন"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkDawnColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = { showTimePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkDawnColors.GoldenAmber,
                    contentColor = DarkDawnColors.NightNavy
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccessTime,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "সময় পরিবর্তন করুন",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Exact Alarm Notice on Android 12+ if not granted
        if (!canExactAlarm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            DawnCard(
                borderColor = DarkDawnColors.GoldenAmber.copy(alpha = 0.4f)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = DarkDawnColors.GoldenAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "সঠিক সময়ে অ্যালার্মের অনুমতি",
                        style = MaterialTheme.typography.titleMedium,
                        color = DarkDawnColors.TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "ঠিক নির্ধারিত মিনিটে অ্যালার্ম পেতে চাইলে সেটিংস থেকে “Alarms & reminders” অনুমতি চালু করুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DarkDawnColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        val intent = Intent(
                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                            Uri.parse("package:${context.packageName}")
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DarkDawnColors.GoldenAmber.copy(alpha = 0.6f))
                ) {
                    Text("অ্যালার্ম সেটিংস খুলুন", color = DarkDawnColors.DawnGoldLight)
                }
            }
        }

        // Test Notification Card
        DawnCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = DarkDawnColors.EmeraldGlow,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "অ্যালার্ম যাচাই করুন",
                    style = MaterialTheme.typography.titleMedium,
                    color = DarkDawnColors.TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "সাউন্ড ও নোটিফিকেশন ঠিকমতো কাজ করছে কিনা দেখতে একটি টেস্ট রিমাইন্ডার পাঠাতে পারেন।",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkDawnColors.TextSecondary
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = {
                    if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        NotificationHelper.showFajrReminder(context, isTest = true)
                        testSentMessage = "টেস্ট নোটিফিকেশন পাঠানো হয়েছে!"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DarkDawnColors.EmeraldGlow.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "টেস্ট নোটিফিকেশন পাঠান",
                    color = DarkDawnColors.EmeraldGlow,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (testSentMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = testSentMessage!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = DarkDawnColors.EmeraldGlow
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showTimePicker) {
        val timePickerState = rememberTimePickerState(
            initialHour = alarmSettings.hour,
            initialMinute = alarmSettings.minute,
            is24Hour = false
        )

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = DarkDawnColors.SurfaceElevated,
            title = {
                Text("ফজর অ্যালার্মের সময় নির্বাচন", color = DarkDawnColors.TextPrimary)
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            clockDialColor = DarkDawnColors.NightNavy,
                            clockDialSelectedContentColor = DarkDawnColors.NightNavy,
                            clockDialUnselectedContentColor = DarkDawnColors.TextPrimary,
                            selectorColor = DarkDawnColors.GoldenAmber,
                            periodSelectorBorderColor = DarkDawnColors.BorderNavy,
                            periodSelectorSelectedContainerColor = DarkDawnColors.AmberTint,
                            periodSelectorSelectedContentColor = DarkDawnColors.DawnGoldLight,
                            periodSelectorUnselectedContainerColor = DarkDawnColors.NightNavy,
                            periodSelectorUnselectedContentColor = DarkDawnColors.TextSecondary,
                            timeSelectorSelectedContainerColor = DarkDawnColors.AmberTint,
                            timeSelectorSelectedContentColor = DarkDawnColors.DawnGoldLight,
                            timeSelectorUnselectedContainerColor = DarkDawnColors.NightNavy,
                            timeSelectorUnselectedContentColor = DarkDawnColors.TextPrimary
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showTimePicker = false
                        if (!hasNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            onSetAlarmTime(timePickerState.hour, timePickerState.minute)
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSetAlarmTime(timePickerState.hour, timePickerState.minute)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DarkDawnColors.GoldenAmber,
                        contentColor = DarkDawnColors.NightNavy
                    )
                ) {
                    Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("বাতিল", color = DarkDawnColors.TextSecondary)
                }
            }
        )
    }
}
