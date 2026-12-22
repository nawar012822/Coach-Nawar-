package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Query("SELECT * FROM workout_days ORDER BY dayIndex ASC")
    fun observeDays(): Flow<List<WorkoutDayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDays(days: List<WorkoutDayEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(day: WorkoutDayEntity)

    @Query("DELETE FROM workout_days WHERE dayIndex >= :from")
    suspend fun deleteDaysFrom(from: Int)

    @Query("SELECT * FROM exercise_catalog ORDER BY muscleGroupAr ASC, nameAr ASC")
    fun observeCatalog(): Flow<List<ExerciseCatalogEntity>>

    @Query("SELECT COUNT(*) FROM exercise_catalog")
    suspend fun catalogCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalog(exercises: List<ExerciseCatalogEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCatalogItem(exercise: ExerciseCatalogEntity)

    @Query("SELECT * FROM workout_plan_exercises ORDER BY dayIndex ASC, orderIndex ASC")
    fun observeAllPlanExercises(): Flow<List<WorkoutPlanExerciseEntity>>

    @Query("SELECT COUNT(*) FROM workout_plan_exercises")
    suspend fun planCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanExercises(items: List<WorkoutPlanExerciseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlanExercise(item: WorkoutPlanExerciseEntity): Long

    @Query("UPDATE workout_plan_exercises SET exerciseId = :newExerciseId WHERE id = :planId")
    suspend fun swapPlanExercise(planId: Long, newExerciseId: String)

    @Query("UPDATE workout_plan_exercises SET targetSets = :targetSets, targetReps = :targetReps WHERE id = :planId")
    suspend fun updatePlanTarget(planId: Long, targetSets: Int, targetReps: String)

    @Query("DELETE FROM workout_plan_exercises WHERE id = :planId")
    suspend fun deletePlanExercise(planId: Long)

    @Query("DELETE FROM workout_plan_exercises WHERE dayIndex = :dayIndex")
    suspend fun clearDayExercises(dayIndex: Int)

    @Query("DELETE FROM workout_plan_exercises")
    suspend fun clearAllPlanExercises()

    @Query("SELECT * FROM set_logs WHERE dateIso = :dateIso")
    fun observeSetLogsForDate(dateIso: String): Flow<List<SetLogEntity>>

    @Query("SELECT * FROM set_logs ORDER BY dateIso ASC")
    fun observeAllSetLogs(): Flow<List<SetLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSetLog(log: SetLogEntity)

    @Query("DELETE FROM set_logs WHERE dateIso = :dateIso AND planExerciseId = :planId")
    suspend fun clearSetLogsForExercise(dateIso: String, planId: Long)

    @Query("DELETE FROM set_logs WHERE dateIso = :dateIso")
    suspend fun clearAllSetLogsForDate(dateIso: String)

    @Query("SELECT * FROM workout_days ORDER BY dayIndex ASC")
    suspend fun getAllDaysOnce(): List<WorkoutDayEntity>

    @Query("SELECT * FROM exercise_catalog ORDER BY id ASC")
    suspend fun getAllCatalogOnce(): List<ExerciseCatalogEntity>

    @Query("SELECT * FROM workout_plan_exercises ORDER BY dayIndex ASC, orderIndex ASC")
    suspend fun getAllPlanExercisesOnce(): List<WorkoutPlanExerciseEntity>

    @Query("SELECT * FROM set_logs ORDER BY dateIso ASC, planExerciseId ASC, setNumber ASC")
    suspend fun getAllSetLogsOnce(): List<SetLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetLogs(logs: List<SetLogEntity>)

    @Query("DELETE FROM set_logs")
    suspend fun clearAllSetLogs()
}

@Dao
interface NutritionDao {
    @Query("SELECT * FROM meal_entries WHERE dateIso = :dateIso ORDER BY timestamp DESC")
    fun observeMealsForDate(dateIso: String): Flow<List<MealEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeal(meal: MealEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealReturningId(meal: MealEntryEntity): Long

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealById(id: Long)

    @Query("SELECT * FROM water_logs WHERE dateIso = :dateIso")
    fun observeWaterForDate(dateIso: String): Flow<WaterLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWater(water: WaterLogEntity)

    @Query("SELECT * FROM manual_health_logs WHERE dateIso = :dateIso")
    fun observeManualHealthForDate(dateIso: String): Flow<ManualHealthLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManualHealth(log: ManualHealthLogEntity)

    @Query("SELECT * FROM meal_entries ORDER BY dateIso ASC, timestamp ASC")
    suspend fun getAllMealsOnce(): List<MealEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeals(meals: List<MealEntryEntity>)

    @Query("DELETE FROM meal_entries")
    suspend fun clearAllMeals()

    @Query("DELETE FROM meal_entries WHERE id = :id")
    suspend fun deleteMealAndReturn(id: Long): Int

    @Query("SELECT * FROM water_logs ORDER BY dateIso ASC")
    suspend fun getAllWaterLogsOnce(): List<WaterLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLogs(logs: List<WaterLogEntity>)

    @Query("DELETE FROM water_logs")
    suspend fun clearAllWaterLogs()

    @Query("SELECT * FROM manual_health_logs ORDER BY dateIso ASC")
    suspend fun getAllManualHealthLogsOnce(): List<ManualHealthLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertManualHealthLogs(logs: List<ManualHealthLogEntity>)

    @Query("DELETE FROM manual_health_logs")
    suspend fun clearAllManualHealthLogs()

    @Query("SELECT * FROM body_weight_logs ORDER BY dateIso ASC")
    fun observeWeightLogs(): Flow<List<BodyWeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeightLog(log: BodyWeightLogEntity)

    @Query("SELECT * FROM body_weight_logs ORDER BY dateIso ASC")
    suspend fun getAllWeightLogsOnce(): List<BodyWeightLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWeightLogs(logs: List<BodyWeightLogEntity>)

    @Query("DELETE FROM body_weight_logs")
    suspend fun clearAllWeightLogs()

    @Query("SELECT * FROM meal_entries ORDER BY dateIso DESC, timestamp DESC")
    fun observeAllMeals(): Flow<List<MealEntryEntity>>

    @Query("SELECT * FROM water_logs ORDER BY dateIso DESC")
    fun observeAllWaterLogs(): Flow<List<WaterLogEntity>>
}

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(msg: ChatMessageEntity): Long

    @Query("UPDATE chat_messages SET text = :text, isNotice = :isNotice WHERE id = :id")
    suspend fun updateMessage(id: Long, text: String, isNotice: Boolean = false)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()

    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    suspend fun getAllMessagesOnce(): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)
}
