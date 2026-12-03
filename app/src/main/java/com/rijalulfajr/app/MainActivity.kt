package com.rijalulfajr.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.rijalulfajr.app.alarm.NotificationHelper
import com.rijalulfajr.app.data.RijalulFajrStore
import com.rijalulfajr.app.ui.screens.AlarmScreen
import com.rijalulfajr.app.ui.screens.CompanionsScreen
import com.rijalulfajr.app.ui.screens.FivePrayersScreen
import com.rijalulfajr.app.ui.screens.FortyDayScreen
import com.rijalulfajr.app.ui.theme.DarkDawnColors
import com.rijalulfajr.app.ui.theme.RijalulFajrTheme

enum class AppTab(
    val labelBn: String,
    val icon: ImageVector
) {
    FORTY_DAYS("৪০ দিন", Icons.Rounded.WbTwilight),
    FIVE_PRAYERS("৫ ওয়াক্ত", Icons.Rounded.Mosque),
    COMPANIONS("সাথী", Icons.Rounded.Groups),
    ALARM("অ্যালার্ম", Icons.Rounded.Alarm)
}

class MainActivity : ComponentActivity() {

    private lateinit var store: RijalulFajrStore
    private var resumeTick by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#070D19")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#0B1324"))
        )

        NotificationHelper.ensureChannel(this)
        store = RijalulFajrStore(applicationContext)

        setContent {
            RijalulFajrTheme {
                RijalulFajrApp(store = store, resumeTick = resumeTick)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::store.isInitialized) {
            store.refreshForToday()
            resumeTick++
        }
    }
}

@Composable
fun RijalulFajrApp(
    store: RijalulFajrStore,
    resumeTick: Int
) {
    val uiState by store.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.FORTY_DAYS) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DarkDawnColors.NightNavy,
        bottomBar = {
            NavigationBar(
                containerColor = DarkDawnColors.NavBarNavy,
                tonalElevation = 0.dp
            ) {
                AppTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.labelBn
                            )
                        },
                        label = {
                            Text(text = tab.labelBn)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DarkDawnColors.GoldenAmber,
                            selectedTextColor = DarkDawnColors.DawnGoldLight,
                            indicatorColor = DarkDawnColors.AmberTint,
                            unselectedIconColor = DarkDawnColors.TextMuted,
                            unselectedTextColor = DarkDawnColors.TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (selectedTab) {
            AppTab.FORTY_DAYS -> FortyDayScreen(
                challenge = uiState.challenge,
                inspirationIndex = uiState.inspirationIndex,
                onToggleTodayCheckIn = store::toggleTodayFajrCheckIn,
                onNextInspiration = store::nextInspiration,
                onResetChallenge = store::resetChallenge,
                modifier = contentModifier
            )

            AppTab.FIVE_PRAYERS -> FivePrayersScreen(
                dailyPrayers = uiState.dailyPrayers,
                onUpdateStatus = store::updatePrayerStatus,
                modifier = contentModifier
            )

            AppTab.COMPANIONS -> CompanionsScreen(
                companions = uiState.companions,
                onAddCompanion = store::addCompanion,
                onAdjustCount = store::adjustCompanionCount,
                onRemoveCompanion = store::removeCompanion,
                modifier = contentModifier
            )

            AppTab.ALARM -> AlarmScreen(
                alarmSettings = uiState.alarmSettings,
                resumeTick = resumeTick,
                onToggleAlarm = store::setAlarmEnabled,
                onSetAlarmTime = { hour, minute -> store.setAlarmTime(hour, minute, autoEnable = true) },
                modifier = contentModifier
            )
        }
    }
}
