package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WorkoutDayEntity::class,
        ExerciseCatalogEntity::class,
        WorkoutPlanExerciseEntity::class,
        SetLogEntity::class,
        MealEntryEntity::class,
        WaterLogEntity::class,
        ManualHealthLogEntity::class,
        ChatMessageEntity::class,
        BodyWeightLogEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CoachGymDatabase : RoomDatabase() {
    abstract fun workoutDao(): WorkoutDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun chatDao(): ChatDao

    companion object {
        @Volatile
        private var INSTANCE: CoachGymDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE set_logs ADD COLUMN exerciseId TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    UPDATE set_logs
                    SET exerciseId = COALESCE(
                        (SELECT exerciseId FROM workout_plan_exercises WHERE id = set_logs.planExerciseId),
                        ''
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `body_weight_logs` (
                        `dateIso` TEXT NOT NULL,
                        `weightKg` REAL NOT NULL,
                        PRIMARY KEY(`dateIso`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): CoachGymDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CoachGymDatabase::class.java,
                    "coach_gym_offline.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
