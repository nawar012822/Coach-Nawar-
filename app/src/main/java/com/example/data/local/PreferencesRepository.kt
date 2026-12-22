package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.Gender
import com.example.data.model.ReminderSettings
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "coach_gym_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val WEIGHT_KG = doublePreferencesKey("weight_kg")
        val HEIGHT_CM = doublePreferencesKey("height_cm")
        val AGE = intPreferencesKey("age")
        val GENDER = stringPreferencesKey("gender")
        val ACTIVITY = stringPreferencesKey("activity")
        val GOAL = stringPreferencesKey("goal")
        val WATER_GOAL = intPreferencesKey("water_goal_cups")
        val REST_SECONDS = intPreferencesKey("default_rest_seconds")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val PHOTO_URL = stringPreferencesKey("photo_url")
        val LOCAL_AVATAR_PATH = stringPreferencesKey("local_avatar_path")
        val BIRTH_DATE_ISO = stringPreferencesKey("birth_date_iso")

        val REMIND_WORKOUT = booleanPreferencesKey("remind_workout")
        val WORKOUT_HOUR = intPreferencesKey("workout_hour")
        val WORKOUT_MINUTE = intPreferencesKey("workout_minute")
        val REMIND_WATER = booleanPreferencesKey("remind_water")
        val REMIND_MEAL = booleanPreferencesKey("remind_meal")
        val BREAKFAST_HOUR = intPreferencesKey("breakfast_hour")
        val LUNCH_HOUR = intPreferencesKey("lunch_hour")
        val DINNER_HOUR = intPreferencesKey("dinner_hour")
        val MOTIVATION_ENABLED = booleanPreferencesKey("motivation_enabled")
        val MOTIVATION_INTERVAL_HOURS = intPreferencesKey("motivation_interval_hours")
        val PRE_WORKOUT_MOTIVATION = booleanPreferencesKey("pre_workout_motivation")

        val SCHEDULE_VERSION = intPreferencesKey("schedule_version")
        val ACTIVE_SPLIT_LABEL = stringPreferencesKey("active_split_label")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val OVERRIDE_TODAY_DAY_INDEX = intPreferencesKey("override_today_day_index")
        val CYCLE_LENGTH = intPreferencesKey("schedule_cycle_length")
        val CYCLE_ANCHOR = stringPreferencesKey("schedule_cycle_anchor")
        val LAST_USER_UID = stringPreferencesKey("last_user_uid")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { p ->
        UserProfile(
            weightKg = p[Keys.WEIGHT_KG] ?: 75.0,
            heightCm = p[Keys.HEIGHT_CM] ?: 175.0,
            age = p[Keys.AGE] ?: 25,
            gender = runCatching { Gender.valueOf(p[Keys.GENDER] ?: Gender.MALE.name) }
                .getOrDefault(Gender.MALE),
            activityLevel = runCatching {
                ActivityLevel.valueOf(p[Keys.ACTIVITY] ?: ActivityLevel.MODERATE.name)
            }.getOrDefault(ActivityLevel.MODERATE),
            goal = runCatching { FitnessGoal.valueOf(p[Keys.GOAL] ?: FitnessGoal.BULK.name) }
                .getOrDefault(FitnessGoal.BULK),
            waterGoalCups = p[Keys.WATER_GOAL] ?: 12,
            defaultRestSeconds = p[Keys.REST_SECONDS] ?: 90,
            displayName = p[Keys.DISPLAY_NAME] ?: "",
            email = p[Keys.EMAIL] ?: "",
            photoUrl = p[Keys.PHOTO_URL]?.takeIf { it.isNotBlank() },
            localAvatarPath = p[Keys.LOCAL_AVATAR_PATH]?.takeIf { it.isNotBlank() },
            birthDateIso = p[Keys.BIRTH_DATE_ISO] ?: ""
        )
    }

    val reminderSettings: Flow<ReminderSettings> = context.dataStore.data.map { p ->
        ReminderSettings(
            workoutEnabled = p[Keys.REMIND_WORKOUT] ?: true,
            workoutHour = p[Keys.WORKOUT_HOUR] ?: 18,
            workoutMinute = p[Keys.WORKOUT_MINUTE] ?: 0,
            waterEnabled = p[Keys.REMIND_WATER] ?: true,
            mealEnabled = p[Keys.REMIND_MEAL] ?: true,
            breakfastHour = p[Keys.BREAKFAST_HOUR] ?: 9,
            lunchHour = p[Keys.LUNCH_HOUR] ?: 14,
            dinnerHour = p[Keys.DINNER_HOUR] ?: 21,
            motivationEnabled = p[Keys.MOTIVATION_ENABLED] ?: true,
            motivationIntervalHours = (p[Keys.MOTIVATION_INTERVAL_HOURS] ?: 4).coerceIn(2, 12),
            preWorkoutMotivationEnabled = p[Keys.PRE_WORKOUT_MOTIVATION] ?: true
        )
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        context.dataStore.edit { p ->
            p[Keys.WEIGHT_KG] = profile.weightKg
            p[Keys.HEIGHT_CM] = profile.heightCm
            p[Keys.AGE] = profile.effectiveAge
            p[Keys.GENDER] = profile.gender.name
            p[Keys.ACTIVITY] = profile.activityLevel.name
            p[Keys.GOAL] = profile.goal.name
            p[Keys.WATER_GOAL] = profile.waterGoalCups
            p[Keys.REST_SECONDS] = profile.defaultRestSeconds
            p[Keys.DISPLAY_NAME] = profile.displayName.trim().take(80)
            p[Keys.EMAIL] = profile.email.trim().take(160)
            val safePhoto = profile.photoUrl?.trim()
                ?.takeIf { it.startsWith("https://") && it.length <= 512 }
            if (safePhoto != null) p[Keys.PHOTO_URL] = safePhoto
            else p.remove(Keys.PHOTO_URL)
            if (!profile.localAvatarPath.isNullOrBlank()) p[Keys.LOCAL_AVATAR_PATH] = profile.localAvatarPath
            else p.remove(Keys.LOCAL_AVATAR_PATH)
            p[Keys.BIRTH_DATE_ISO] = profile.birthDateIso.trim().take(16)
        }
    }

    suspend fun getLastUserUid(): String =
        context.dataStore.data.map { it[Keys.LAST_USER_UID] ?: "" }.first()

    suspend fun saveLastUserUid(uid: String) {
        context.dataStore.edit { p ->
            p[Keys.LAST_USER_UID] = uid.trim().take(128)
        }
    }

    suspend fun clearAccountProfile() {
        context.dataStore.edit { p ->
            p.remove(Keys.DISPLAY_NAME)
            p.remove(Keys.EMAIL)
            p.remove(Keys.PHOTO_URL)
            p.remove(Keys.LOCAL_AVATAR_PATH)
            p.remove(Keys.BIRTH_DATE_ISO)
            p.remove(Keys.AGE)
            p.remove(Keys.WEIGHT_KG)
            p.remove(Keys.HEIGHT_CM)
            p.remove(Keys.GENDER)
            p.remove(Keys.ACTIVITY)
            p.remove(Keys.GOAL)
            p.remove(Keys.WATER_GOAL)
            p.remove(Keys.REST_SECONDS)
            p.remove(Keys.ONBOARDING_COMPLETED)
        }
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { p ->
        p[Keys.ONBOARDING_COMPLETED] ?: false
    }

    suspend fun saveOnboardingCompleted(done: Boolean) {
        context.dataStore.edit { p ->
            p[Keys.ONBOARDING_COMPLETED] = done
        }
    }

    suspend fun saveDefaultRestSeconds(seconds: Int) {
        context.dataStore.edit { p ->
            p[Keys.REST_SECONDS] = seconds.coerceIn(30, 300)
        }
    }

    suspend fun saveReminderSettings(settings: ReminderSettings) {
        context.dataStore.edit { p ->
            p[Keys.REMIND_WORKOUT] = settings.workoutEnabled
            p[Keys.WORKOUT_HOUR] = settings.workoutHour
            p[Keys.WORKOUT_MINUTE] = settings.workoutMinute
            p[Keys.REMIND_WATER] = settings.waterEnabled
            p[Keys.REMIND_MEAL] = settings.mealEnabled
            p[Keys.BREAKFAST_HOUR] = settings.breakfastHour
            p[Keys.LUNCH_HOUR] = settings.lunchHour
            p[Keys.DINNER_HOUR] = settings.dinnerHour
            p[Keys.MOTIVATION_ENABLED] = settings.motivationEnabled
            p[Keys.MOTIVATION_INTERVAL_HOURS] = settings.motivationIntervalHours.coerceIn(2, 12)
            p[Keys.PRE_WORKOUT_MOTIVATION] = settings.preWorkoutMotivationEnabled
        }
    }

    val activeSplitLabel: Flow<String> = context.dataStore.data.map { p ->
        p[Keys.ACTIVE_SPLIT_LABEL] ?: "يومين لعب ويوم راحة"
    }

    suspend fun getScheduleVersion(): Int =
        context.dataStore.data.map { it[Keys.SCHEDULE_VERSION] ?: 0 }.first()

    suspend fun saveScheduleMeta(version: Int, label: String) {
        context.dataStore.edit { p ->
            p[Keys.SCHEDULE_VERSION] = version
            p[Keys.ACTIVE_SPLIT_LABEL] = label
        }
    }

    suspend fun saveActiveSplitLabel(label: String) {
        context.dataStore.edit { p ->
            p[Keys.ACTIVE_SPLIT_LABEL] = label
        }
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { p ->
        runCatching { ThemeMode.valueOf(p[Keys.THEME_MODE] ?: ThemeMode.DARK.name) }
            .getOrDefault(ThemeMode.DARK)
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.dataStore.edit { p ->
            p[Keys.THEME_MODE] = mode.name
        }
    }

    /** Returns -1 for automatic calendar day, or 0..6 when user manually pins today's workout. */
    val overrideTodayDayIndex: Flow<Int> = context.dataStore.data.map { p ->
        p[Keys.OVERRIDE_TODAY_DAY_INDEX] ?: -1
    }

    suspend fun saveOverrideTodayDayIndex(dayIndex: Int) {
        context.dataStore.edit { p ->
            p[Keys.OVERRIDE_TODAY_DAY_INDEX] = if (dayIndex in 0..6) dayIndex else -1
        }
    }

    /** 7 = جدول أسبوعي، أي رقم تاني = دورة متحركة بتبدأ من تاريخ المرساة. */
    val cycleLength: Flow<Int> = context.dataStore.data.map { p -> p[Keys.CYCLE_LENGTH] ?: 7 }
    val cycleAnchor: Flow<String> = context.dataStore.data.map { p -> p[Keys.CYCLE_ANCHOR] ?: "" }

    suspend fun saveCycle(length: Int, anchorIso: String) {
        context.dataStore.edit { p ->
            p[Keys.CYCLE_LENGTH] = length
            p[Keys.CYCLE_ANCHOR] = anchorIso
        }
    }
}
