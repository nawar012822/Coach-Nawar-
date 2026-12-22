package com.example.ai

import android.util.Log
import com.example.data.model.ActivityLevel
import com.example.data.model.AppTab
import com.example.data.model.FitnessGoal
import com.example.data.model.MealType
import org.json.JSONArray
import org.json.JSONObject

sealed interface CoachAction {
    data class SetTodayWorkout(val dayIndex: Int) : CoachAction
    data class AddWater(val cups: Int) : CoachAction
    data class UpdateGoal(val goal: FitnessGoal) : CoachAction
    data class UpdateRestSeconds(val seconds: Int) : CoachAction
    data class StartRestTimer(val seconds: Int, val label: String) : CoachAction
    data class LogMeal(
        val nameAr: String,
        val mealType: MealType,
        val calories: Int,
        val proteinG: Int,
        val carbsG: Int,
        val fatG: Int
    ) : CoachAction
    data class UpdateWeight(val weightKg: Double) : CoachAction
    data class UpdateHeight(val heightCm: Double) : CoachAction
    data class UpdateActivityLevel(val level: ActivityLevel) : CoachAction
    data class SendMotivationNow(val customNote: String? = null) : CoachAction
    data class OpenTab(val tab: AppTab) : CoachAction
    data object OpenPlanBuilder : CoachAction
}

data class ParsedCoachReply(
    val cleanText: String,
    val actions: List<CoachAction>
)

object CoachActionParser {

    private val ACTION_BLOCK_REGEX = Regex("```action\\s*([\\s\\S]*?)```", RegexOption.IGNORE_CASE)
    private val PARTIAL_BLOCK_REGEX = Regex("```action[\\s\\S]*$", RegexOption.IGNORE_CASE)

    /** Strips raw action JSON during live streaming so users only see natural Egyptian Arabic. */
    fun stripForStreamingPreview(raw: String): String {
        return raw
            .replace(ACTION_BLOCK_REGEX, "")
            .replace(PARTIAL_BLOCK_REGEX, "")
            .trim()
    }

    /** Extracts and strictly validates safe app-control actions returned by the AI Coach. */
    fun extract(raw: String): ParsedCoachReply {
        val actions = mutableListOf<CoachAction>()
        ACTION_BLOCK_REGEX.findAll(raw).forEach { match ->
            val jsonRaw = match.groupValues.getOrNull(1)?.trim().orEmpty()
            if (jsonRaw.isBlank()) return@forEach
            runCatching {
                if (jsonRaw.startsWith("[")) {
                    val arr = JSONArray(jsonRaw)
                    for (i in 0 until minOf(arr.length(), 6)) {
                        arr.optJSONObject(i)?.let { obj ->
                            parseSingle(obj)?.let(actions::add)
                        }
                    }
                } else {
                    parseSingle(JSONObject(jsonRaw))?.let(actions::add)
                }
            }.onFailure { e ->
                Log.w("CoachActionParser", "Ignoring malformed action JSON block", e)
            }
        }
        val clean = raw
            .replace(ACTION_BLOCK_REGEX, "")
            .replace(PARTIAL_BLOCK_REGEX, "")
            .trim()
        return ParsedCoachReply(cleanText = clean, actions = actions)
    }

    private fun parseSingle(obj: JSONObject): CoachAction? {
        return when (obj.optString("type").trim().lowercase()) {
            "set_today_workout" -> {
                val idx = obj.optInt("dayIndex", -1)
                if (idx in 0..6) CoachAction.SetTodayWorkout(idx) else null
            }
            "add_water" -> {
                val cups = obj.optInt("cups", 1).coerceIn(1, 10)
                CoachAction.AddWater(cups)
            }
            "update_goal" -> {
                val goal = when (obj.optString("goal").trim().uppercase()) {
                    "BULK" -> FitnessGoal.BULK
                    "MAINTAIN" -> FitnessGoal.MAINTAIN
                    "CUT" -> FitnessGoal.CUT
                    else -> null
                }
                goal?.let { CoachAction.UpdateGoal(it) }
            }
            "update_rest_seconds" -> {
                val sec = obj.optInt("seconds", -1)
                if (sec in 30..300) CoachAction.UpdateRestSeconds(sec) else null
            }
            "start_rest_timer" -> {
                val sec = obj.optInt("seconds", 90).coerceIn(15, 300)
                val label = obj.optString("label").trim().take(48).ifBlank { "راحة بين المجموعات" }
                CoachAction.StartRestTimer(sec, label)
            }
            "log_meal" -> {
                val name = obj.optString("name").trim().take(80)
                val calories = obj.optInt("calories", 0)
                if (name.isBlank() || calories !in 1..3000) return null
                val protein = obj.optInt("proteinG", 0).coerceIn(0, 250)
                val carbs = obj.optInt("carbsG", 0).coerceIn(0, 400)
                val fat = obj.optInt("fatG", 0).coerceIn(0, 200)
                val mealType = when (obj.optString("mealType").trim().uppercase()) {
                    "BREAKFAST" -> MealType.BREAKFAST
                    "LUNCH" -> MealType.LUNCH
                    "DINNER" -> MealType.DINNER
                    "SNACK" -> MealType.SNACK
                    else -> MealType.LUNCH
                }
                CoachAction.LogMeal(name, mealType, calories, protein, carbs, fat)
            }
            "update_weight" -> {
                val w = obj.optDouble("weightKg", Double.NaN)
                if (!w.isNaN() && w in 30.0..250.0) CoachAction.UpdateWeight(w) else null
            }
            "update_height" -> {
                val h = obj.optDouble("heightCm", Double.NaN)
                if (!h.isNaN() && h in 120.0..230.0) CoachAction.UpdateHeight(h) else null
            }
            "update_activity" -> {
                val rawLevel = obj.optString("level").trim().uppercase()
                val level = when (rawLevel) {
                    "VERY_ACTIVE" -> ActivityLevel.ATHLETE
                    else -> runCatching { ActivityLevel.valueOf(rawLevel) }.getOrNull()
                }
                level?.let { CoachAction.UpdateActivityLevel(it) }
            }
            "send_motivation" -> {
                val note = obj.optString("message").trim().take(180).takeIf { it.isNotBlank() }
                CoachAction.SendMotivationNow(note)
            }
            "open_tab" -> {
                val tab = when (obj.optString("tab").trim().lowercase()) {
                    "home" -> AppTab.HOME
                    "workout" -> AppTab.WORKOUT
                    "progress" -> AppTab.PROGRESS
                    "nutrition" -> AppTab.NUTRITION
                    else -> null
                }
                tab?.let { CoachAction.OpenTab(it) }
            }
            "open_plan_builder" -> CoachAction.OpenPlanBuilder
            else -> null
        }
    }
}
