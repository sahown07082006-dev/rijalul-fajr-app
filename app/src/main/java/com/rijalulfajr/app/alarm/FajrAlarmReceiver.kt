package com.rijalulfajr.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rijalulfajr.app.data.FajrPreferences

class FajrAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        NotificationHelper.showFajrReminder(context)

        val settings = FajrPreferences(context).loadAlarmSettings()
        if (settings.enabled) {
            FajrAlarmScheduler.scheduleDailyAlarm(context, settings.hour, settings.minute)
        }
    }
}
