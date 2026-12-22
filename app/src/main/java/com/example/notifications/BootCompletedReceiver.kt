package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.CoachGymDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.local.SeedData
import com.example.data.model.cycleSlotFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Restores local workout, motivational, water, and meal reminders automatically after device reboot or app update,
 * preserving today's actual workout title and rest-day status from Room.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED && action != Intent.ACTION_MY_PACKAGE_REPLACED) {
            return
        }
        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = PreferencesRepository(appContext)
                val settings = prefs.reminderSettings.first()
                val overrideIdx = prefs.overrideTodayDayIndex.first()
                val activeIdx = if (overrideIdx in 0..6) overrideIdx else cycleSlotFor(
                    java.time.LocalDate.now(), prefs.cycleLength.first(), prefs.cycleAnchor.first()
                )
                val day = runCatching {
                    CoachGymDatabase.getInstance(appContext).workoutDao().getAllDaysOnce()
                        .firstOrNull { it.dayIndex == activeIdx }
                }.getOrNull() ?: SeedData.twoOnOneOffDays.firstOrNull { it.dayIndex == activeIdx }
                NotificationScheduler(appContext).applySchedule(
                    settings = settings,
                    todayTitle = day?.titleAr.orEmpty(),
                    isRestDay = day?.isRestDay == true
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
