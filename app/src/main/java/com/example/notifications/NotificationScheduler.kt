package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.model.ReminderSettings
import java.util.Calendar

class NotificationScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun applySchedule(
        settings: ReminderSettings,
        todayTitle: String = "",
        isRestDay: Boolean = false
    ) {
        ensureNotificationChannels(context)

        // Workout daily reminder
        if (settings.workoutEnabled) {
            val workoutBody = when {
                isRestDay -> "النهاردة يوم راحة واستشفاء — اعمل مشي خفيف واسترتشات خفيفة يا بطل!"
                todayTitle.isNotBlank() -> "حان وقت تمرين اليوم: «$todayTitle». افتح Nawar كوتش وابدأ التسخين!"
                else -> "حان وقت تمرين اليوم في الجيم. افتح Nawar كوتش وابدأ التسخين!"
            }
            scheduleDaily(
                requestCode = 1001,
                hour = settings.workoutHour,
                minute = settings.workoutMinute,
                channelId = CHANNEL_WORKOUT,
                title = if (isRestDay) "يوم استشفاء وراحة نشطة" else "جاهز للتمرين يا بطل؟",
                body = workoutBody
            )
        } else {
            cancel(1001)
        }

        // Water every 2 hours
        if (settings.waterEnabled) {
            scheduleRepeatingInterval(
                requestCode = 1002,
                intervalMillis = AlarmManager.INTERVAL_HOUR * 2,
                channelId = CHANNEL_WATER,
                title = "وقت شرب الماء",
                body = "اشرب كوب ماء الآن للحفاظ على طاقتك وتركيزك طوال اليوم."
            )
        } else {
            cancel(1002)
        }

        // Meal reminders
        if (settings.mealEnabled) {
            scheduleDaily(
                requestCode = 1003,
                hour = settings.breakfastHour,
                minute = 0,
                channelId = CHANNEL_MEALS,
                title = "موعد الفطار",
                body = "لا تنسَ تسجيل وجبة الفطار والبدء ببروتين كافٍ ليومك."
            )
            scheduleDaily(
                requestCode = 1004,
                hour = settings.lunchHour,
                minute = 0,
                channelId = CHANNEL_MEALS,
                title = "موعد الغداء",
                body = "وقت الغداء! حافظ على البروتين والكربوهيدرات لدعم عضلاتك."
            )
            scheduleDaily(
                requestCode = 1005,
                hour = settings.dinnerHour,
                minute = 0,
                channelId = CHANNEL_MEALS,
                title = "موعد العشاء",
                body = "وجبة خفيفة غنية بالبروتين تساعد جسمك على الاستشفاء أثناء النوم."
            )
        } else {
            cancel(1003)
            cancel(1004)
            cancel(1005)
        }

        // Periodic Egyptian motivational messages (fresh message chosen at fire time, waking hours 9..22)
        if (settings.motivationEnabled) {
            val intervalHours = settings.motivationIntervalHours.coerceIn(2, 12)
            scheduleRepeatingInterval(
                requestCode = 1006,
                intervalMillis = AlarmManager.INTERVAL_HOUR * intervalHours,
                channelId = CHANNEL_MOTIVATION,
                title = "",
                body = "",
                isMotivation = true,
                todayTitle = todayTitle,
                isRestDay = isRestDay
            )
        } else {
            cancel(1006)
        }

        // Pre-workout motivational hype 45 minutes before workout time (safe midnight wrap-around)
        if (settings.workoutEnabled && settings.preWorkoutMotivationEnabled && !isRestDay) {
            val totalMinutes = (settings.workoutHour.coerceIn(0, 23) * 60 + settings.workoutMinute.coerceIn(0, 59) - 45 + 1440) % 1440
            val preHour = totalMinutes / 60
            val preMinute = totalMinutes % 60
            scheduleDaily(
                requestCode = 1007,
                hour = preHour,
                minute = preMinute,
                channelId = CHANNEL_MOTIVATION,
                title = "",
                body = "",
                isPreWorkout = true,
                todayTitle = todayTitle,
                isRestDay = false
            )
        } else {
            cancel(1007)
        }
    }

    fun sendMotivationNow(
        todayTitle: String = "",
        isRestDay: Boolean = false,
        customNote: String? = null
    ) {
        val (title, body) = if (!customNote.isNullOrBlank()) {
            "رسالة من Nawar كوتش" to customNote
        } else {
            MotivationMessages.pickPeriodic(context, isRestDay, todayTitle)
        }
        showCoachNotification(
            context = context,
            channelId = CHANNEL_MOTIVATION,
            notifId = 9998,
            title = title,
            body = body,
            highPriority = true
        )
    }

    fun sendTestNotification() {
        showCoachNotification(
            context = context,
            channelId = CHANNEL_WORKOUT,
            notifId = 9999,
            title = "اختبار تنبيه Nawar كوتش",
            body = "الإشعارات المحلية شغالة بنجاح! ستظهر تنبيهات التمرين والتشجيع والماء والوجبات على ساعة Oraimo."
        )
    }

    private fun buildPendingIntent(
        requestCode: Int,
        channelId: String,
        title: String,
        body: String,
        isMotivation: Boolean = false,
        isPreWorkout: Boolean = false,
        todayTitle: String = "",
        isRestDay: Boolean = false
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_CHANNEL, channelId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIF_ID, requestCode)
            putExtra(EXTRA_IS_MOTIVATION, isMotivation)
            putExtra(EXTRA_IS_PRE_WORKOUT, isPreWorkout)
            putExtra(EXTRA_TODAY_TITLE, todayTitle)
            putExtra(EXTRA_IS_REST_DAY, isRestDay)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleDaily(
        requestCode: Int,
        hour: Int,
        minute: Int,
        channelId: String,
        title: String,
        body: String,
        isPreWorkout: Boolean = false,
        todayTitle: String = "",
        isRestDay: Boolean = false
    ) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val pi = buildPendingIntent(
            requestCode = requestCode,
            channelId = channelId,
            title = title,
            body = body,
            isPreWorkout = isPreWorkout,
            todayTitle = todayTitle,
            isRestDay = isRestDay
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    private fun scheduleRepeatingInterval(
        requestCode: Int,
        intervalMillis: Long,
        channelId: String,
        title: String,
        body: String,
        isMotivation: Boolean = false,
        todayTitle: String = "",
        isRestDay: Boolean = false
    ) {
        val triggerAt = System.currentTimeMillis() + intervalMillis
        val pi = buildPendingIntent(
            requestCode = requestCode,
            channelId = channelId,
            title = title,
            body = body,
            isMotivation = isMotivation,
            todayTitle = todayTitle,
            isRestDay = isRestDay
        )
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            triggerAt,
            intervalMillis,
            pi
        )
    }

    private fun cancel(requestCode: Int) {
        val intent = Intent(context, ReminderReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }
}
