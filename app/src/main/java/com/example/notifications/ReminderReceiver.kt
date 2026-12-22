package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

const val CHANNEL_WORKOUT = "coach_gym_workout"
const val CHANNEL_WATER = "coach_gym_water"
const val CHANNEL_MEALS = "coach_gym_meals"
const val CHANNEL_MOTIVATION = "coach_gym_motivation"

const val EXTRA_TITLE = "extra_title"
const val EXTRA_BODY = "extra_body"
const val EXTRA_CHANNEL = "extra_channel"
const val EXTRA_NOTIF_ID = "extra_notif_id"
const val EXTRA_IS_MOTIVATION = "extra_is_motivation"
const val EXTRA_IS_PRE_WORKOUT = "extra_is_pre_workout"
const val EXTRA_TODAY_TITLE = "extra_today_title"
const val EXTRA_IS_REST_DAY = "extra_is_rest_day"

fun ensureNotificationChannels(context: Context) {
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val channels = listOf(
        NotificationChannel(CHANNEL_WORKOUT, "مواعيد التمرين", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "تنبيهات يومية لموعد التمرين ونهاية وقت الراحة (تظهر على ساعة Oraimo)."
            enableVibration(true)
        },
        NotificationChannel(CHANNEL_WATER, "تذكير شرب الماء", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "تذكير دوري كل ساعتين لشرب كوب ماء."
            enableVibration(true)
        },
        NotificationChannel(CHANNEL_MEALS, "مواعيد الوجبات", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "تنبيهات مواعيد الفطار والغداء والعشاء."
            enableVibration(true)
        },
        NotificationChannel(CHANNEL_MOTIVATION, "رسائل تشجيعية من الكوتش", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "رسائل تحفيزية مصرية متجددة خلال اليوم وقبل الجيم."
            enableVibration(true)
        }
    )
    channels.forEach { manager.createNotificationChannel(it) }
}

fun showCoachNotification(
    context: Context,
    channelId: String,
    notifId: Int,
    title: String,
    body: String,
    highPriority: Boolean = channelId == CHANNEL_WORKOUT
) {
    ensureNotificationChannels(context)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return
    }

    val tapIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val pendingTap = PendingIntent.getActivity(
        context,
        notifId,
        tapIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle(title)
        .setContentText(body)
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(
            if (highPriority) NotificationCompat.PRIORITY_HIGH
            else NotificationCompat.PRIORITY_DEFAULT
        )
        .setAutoCancel(true)
        .setContentIntent(pendingTap)
        .build()

    runCatching {
        NotificationManagerCompat.from(context).notify(notifId, notification)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val channel = intent.getStringExtra(EXTRA_CHANNEL) ?: CHANNEL_WORKOUT
        val isMotivation = intent.getBooleanExtra(EXTRA_IS_MOTIVATION, false)
        val isPreWorkout = intent.getBooleanExtra(EXTRA_IS_PRE_WORKOUT, false)
        val todayTitle = intent.getStringExtra(EXTRA_TODAY_TITLE).orEmpty()
        val isRestDay = intent.getBooleanExtra(EXTRA_IS_REST_DAY, false)
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)

        if (channel == CHANNEL_WATER && (hour >= 23 || hour < 8)) {
            return
        }
        if (channel == CHANNEL_MOTIVATION && !isPreWorkout && (hour >= 23 || hour < 9)) {
            return
        }

        val (title, body) = when {
            isPreWorkout -> MotivationMessages.pickPreWorkout(context, todayTitle)
            isMotivation || channel == CHANNEL_MOTIVATION -> MotivationMessages.pickPeriodic(
                context = context,
                isRestDay = isRestDay,
                todayTitle = todayTitle
            )
            else -> {
                val t = intent.getStringExtra(EXTRA_TITLE) ?: "Nawar كوتش"
                val b = intent.getStringExtra(EXTRA_BODY) ?: "وقت المتابعة يا بطل!"
                t to b
            }
        }
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, 100)
        showCoachNotification(
            context = context,
            channelId = channel,
            notifId = notifId,
            title = title,
            body = body,
            highPriority = channel == CHANNEL_WORKOUT || isPreWorkout
        )
    }
}
