package com.rijalulfajr.app.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rijalulfajr.app.data.FajrPreferences

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (
            action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val settings = FajrPreferences(context).loadAlarmSettings()
            if (settings.enabled) {
                FajrAlarmScheduler.scheduleDailyAlarm(context, settings.hour, settings.minute)
            }
        }
    }
}
