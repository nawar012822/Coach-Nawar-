package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.Gender
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val ISO_DATE_REGEX = Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$")

class UserProfileRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth?
) {
    constructor(context: Context) : this(
        db = if (runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)) {
            runCatching {
                FirebaseFirestore.getInstance(
                    context.applicationContext.getString(R.string.firestore_database_id)
                )
            }.getOrNull()
        } else null,
        auth = if (runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)) {
            runCatching { Firebase.auth }.getOrNull()
        } else null
    )

    fun observeProfile(userId: String): Flow<UserProfile?> {
        val firestore = db ?: return emptyFlow()
        return firestore.collection("users").document(userId)
            .snapshots()
            .map { snapshot -> snapshot.toUserProfile() }
    }

    suspend fun getProfile(userId: String): Result<UserProfile?> = try {
        val firestore = db ?: return Result.success(null)
        val snapshot = firestore.collection("users").document(userId).get().await()
        Result.success(snapshot.toUserProfile())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.GET, "users/$userId")
        Result.failure(e)
    }

    suspend fun upsertProfile(userId: String, profile: UserProfile): Result<Unit> = try {
        val firestore = db ?: return Result.failure(IllegalStateException("المزامنة السحابية غير مفعّلة في هذه النسخة."))
        val currentUid = auth?.currentUser?.uid
            ?: error("يجب تسجيل الدخول بحساب Google أولاً.")
        check(currentUid == userId) { "تغيّر الحساب النشط، أعد المحاولة." }

        val docRef = firestore.collection("users").document(userId)
        val existing = docRef.get().await()

        val safeName = profile.displayName.trim().take(80)
        val safeEmail = profile.email.trim().take(160)
        val safePhoto = profile.photoUrl?.trim()
            ?.takeIf { it.startsWith("https://") && it.length <= 512 }
        val safeBirthDate = profile.birthDateIso.trim()
            .takeIf { it.isEmpty() || ISO_DATE_REGEX.matches(it) } ?: ""

        val commonFields = buildMap<String, Any> {
            put("displayName", safeName)
            if (safeEmail.isNotEmpty()) put("email", safeEmail)
            if (safePhoto != null) put("photoUrl", safePhoto)
            put("birthDateIso", safeBirthDate)
            put("age", profile.effectiveAge.coerceIn(10, 120))
            put("weightKg", profile.weightKg.coerceIn(20.0, 300.0))
            put("heightCm", profile.heightCm.coerceIn(100.0, 250.0))
            put("gender", profile.gender.name)
            put("activityLevel", profile.activityLevel.name)
            put("goal", profile.goal.name)
            put("waterGoalCups", profile.waterGoalCups.coerceIn(1, 40))
            put("defaultRestSeconds", profile.defaultRestSeconds.coerceIn(30, 300))
            put("updatedAt", FieldValue.serverTimestamp())
        }

        if (existing.exists()) {
            docRef.update(commonFields).await()
        } else {
            val createPayload = commonFields.toMutableMap().apply {
                put("userId", userId)
                put("createdAt", FieldValue.serverTimestamp())
            }
            docRef.set(createPayload).await()
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, "users/$userId")
        Result.failure(e)
    }

    suspend fun deleteProfile(userId: String): Result<Unit> = try {
        val firestore = db ?: return Result.failure(IllegalStateException("المزامنة السحابية غير مفعّلة في هذه النسخة."))
        val currentUid = auth?.currentUser?.uid
            ?: error("يجب تسجيل الدخول أولاً.")
        check(currentUid == userId) { "تغيّر الحساب النشط، أعد المحاولة." }
        firestore.collection("users").document(userId).delete().await()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.DELETE, "users/$userId")
        Result.failure(e)
    }

    private fun DocumentSnapshot.toUserProfile(): UserProfile? {
        if (!exists()) return null
        val data = getData(DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: return null
        val genderRaw = data["gender"] as? String
        val activityRaw = data["activityLevel"] as? String
        val goalRaw = data["goal"] as? String
        return UserProfile(
            displayName = (data["displayName"] as? String).orEmpty(),
            email = (data["email"] as? String).orEmpty(),
            photoUrl = (data["photoUrl"] as? String)?.takeIf { it.startsWith("https://") },
            birthDateIso = (data["birthDateIso"] as? String).orEmpty(),
            age = ((data["age"] as? Number)?.toInt() ?: 25).coerceIn(10, 120),
            weightKg = ((data["weightKg"] as? Number)?.toDouble() ?: 75.0).coerceIn(20.0, 300.0),
            heightCm = ((data["heightCm"] as? Number)?.toDouble() ?: 175.0).coerceIn(100.0, 250.0),
            gender = enumValues<Gender>().firstOrNull { it.name == genderRaw } ?: Gender.MALE,
            activityLevel = enumValues<ActivityLevel>().firstOrNull { it.name == activityRaw }
                ?: ActivityLevel.MODERATE,
            goal = enumValues<FitnessGoal>().firstOrNull { it.name == goalRaw } ?: FitnessGoal.BULK,
            waterGoalCups = ((data["waterGoalCups"] as? Number)?.toInt() ?: 12).coerceIn(1, 40),
            defaultRestSeconds = ((data["defaultRestSeconds"] as? Number)?.toInt() ?: 90)
                .coerceIn(30, 300)
        )
    }
}
