package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_days")
data class WorkoutDayEntity(
    @PrimaryKey val dayIndex: Int, // 0=Saturday .. 6=Friday
    val titleAr: String,
    val focusMusclesAr: String,
    val isRestDay: Boolean = false
)

@Entity(tableName = "exercise_catalog")
data class ExerciseCatalogEntity(
    @PrimaryKey val id: String,
    val nameAr: String,
    val muscleGroupAr: String,
    val altGroup: String,
    val equipmentAr: String,
    val difficultyAr: String,
    val illustrationKey: String, // "push", "pull", "legs"
    val stepsJoined: String, // separated by "||"
    val postureJoined: String,
    val mistakesJoined: String
)

@Entity(tableName = "workout_plan_exercises")
data class WorkoutPlanExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dayIndex: Int,
    val exerciseId: String,
    val orderIndex: Int,
    val targetSets: Int = 3,
    val targetReps: String = "10-12"
)

@Entity(
    tableName = "set_logs",
    primaryKeys = ["dateIso", "planExerciseId", "setNumber"]
)
data class SetLogEntity(
    val dateIso: String,
    val planExerciseId: Long,
    val setNumber: Int,
    val weightKg: String,
    val reps: String,
    val isCompleted: Boolean,
    val exerciseId: String = ""
)

@Entity(tableName = "meal_entries")
data class MealEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateIso: String,
    val nameAr: String,
    val mealType: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey val dateIso: String,
    val cups: Int
)

@Entity(tableName = "manual_health_logs")
data class ManualHealthLogEntity(
    @PrimaryKey val dateIso: String,
    val steps: Long,
    val caloriesBurned: Int,
    val heartRateBpm: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val role: String, // "user" or "model"
    val text: String,
    val isNotice: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "body_weight_logs")
data class BodyWeightLogEntity(
    @PrimaryKey val dateIso: String,
    val weightKg: Double
)
