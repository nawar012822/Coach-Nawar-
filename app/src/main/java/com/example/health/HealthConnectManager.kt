package com.example.health

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.ActiveCaloriesBurnedRecord
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.records.TotalCaloriesBurnedRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.data.model.HealthMetrics
import com.example.data.model.HealthSyncStatus
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val TAG = "HealthConnectMgr"

class HealthConnectManager(private val context: Context) {

    val requiredPermissions: Set<String> = setOf(
        HealthPermission.getReadPermission(StepsRecord::class),
        HealthPermission.getReadPermission(TotalCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(ActiveCaloriesBurnedRecord::class),
        HealthPermission.getReadPermission(HeartRateRecord::class)
    )

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun getSdkStatus(): Int {
        return try {
            HealthConnectClient.getSdkStatus(context)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to query Health Connect SDK status", e)
            HealthConnectClient.SDK_UNAVAILABLE
        }
    }

    private fun getClientOrNull(): HealthConnectClient? {
        return if (getSdkStatus() == HealthConnectClient.SDK_AVAILABLE) {
            runCatching { HealthConnectClient.getOrCreate(context) }.getOrNull()
        } else {
            null
        }
    }

    suspend fun hasAllPermissions(): Boolean {
        val client = getClientOrNull() ?: return false
        return try {
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(requiredPermissions)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to read Health Connect permissions", e)
            false
        }
    }

    suspend fun readTodayMetrics(): HealthMetrics {
        val sdkStatus = getSdkStatus()
        if (sdkStatus == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
            return HealthMetrics(
                status = HealthSyncStatus.UNAVAILABLE_UPDATE_REQUIRED,
                lastSyncedLabel = "يتطلب تحديث Health Connect",
                statusMessageAr = "يرجى تحديث تطبيق Health Connect من المتجر لمزامنة Oraimo Watch 6 (OSW-807) تلقائيًا، أو استخدم الإدخال اليدوي."
            )
        }
        if (sdkStatus != HealthConnectClient.SDK_AVAILABLE) {
            return HealthMetrics(
                status = HealthSyncStatus.UNAVAILABLE_NOT_INSTALLED,
                lastSyncedLabel = "غير متوفر على هذا الجهاز",
                statusMessageAr = "تطبيق Health Connect غير متاح حاليًا على هذا الجهاز. يمكنك تسجيل قراءات Oraimo Watch 6 (OSW-807) يدويًا."
            )
        }

        val client = getClientOrNull() ?: return HealthMetrics(
            status = HealthSyncStatus.UNAVAILABLE_NOT_INSTALLED,
            statusMessageAr = "تعذّر الاتصال بـ Health Connect."
        )

        if (!hasAllPermissions()) {
            return HealthMetrics(
                status = HealthSyncStatus.NEEDS_PERMISSION,
                lastSyncedLabel = "في انتظار الصلاحية",
                statusMessageAr = "امنح صلاحية القراءة لسحب الخطوات والسعرات والنبض تلقائيًا من Oraimo Watch 6 (OSW-807) عبر Health Connect."
            )
        }

        return try {
            val zone = ZoneId.systemDefault()
            val startOfDay: Instant = LocalDate.now().atStartOfDay(zone).toInstant()
            val now: Instant = Instant.now()
            val range = TimeRangeFilter.between(startOfDay, now)

            val aggregate = client.aggregate(
                AggregateRequest(
                    metrics = setOf(
                        StepsRecord.COUNT_TOTAL,
                        TotalCaloriesBurnedRecord.ENERGY_TOTAL,
                        ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL
                    ),
                    timeRangeFilter = range
                )
            )

            val steps = aggregate[StepsRecord.COUNT_TOTAL] ?: 0L
            val totalKcal = aggregate[TotalCaloriesBurnedRecord.ENERGY_TOTAL]?.inKilocalories ?: 0.0
            val activeKcal = aggregate[ActiveCaloriesBurnedRecord.ACTIVE_CALORIES_TOTAL]?.inKilocalories ?: 0.0
            val caloriesBurned = if (totalKcal > 0.0) totalKcal.toInt() else activeKcal.toInt()

            val allSamples = mutableListOf<HeartRateRecord.Sample>()
            var pageToken: String? = null
            var pagesRead = 0
            do {
                val hrResponse = client.readRecords(
                    ReadRecordsRequest(
                        recordType = HeartRateRecord::class,
                        timeRangeFilter = range,
                        pageToken = pageToken
                    )
                )
                hrResponse.records.forEach { record ->
                    allSamples.addAll(record.samples)
                }
                pageToken = hrResponse.pageToken
                pagesRead++
            } while (!pageToken.isNullOrEmpty() && pagesRead < 50)
            val latestBpm = allSamples.maxByOrNull { it.time }?.beatsPerMinute?.toInt() ?: 0

            val hasData = steps > 0L || caloriesBurned > 0 || latestBpm > 0
            val syncTime = LocalTime.now().format(timeFormatter)

            HealthMetrics(
                steps = steps,
                caloriesBurned = caloriesBurned,
                heartRateBpm = latestBpm,
                isManual = false,
                status = if (hasData) HealthSyncStatus.CONNECTED_SYNCED else HealthSyncStatus.CONNECTED_NO_DATA,
                lastSyncedLabel = "آخر مزامنة $syncTime",
                statusMessageAr = if (hasData) {
                    "متصل ومحدّث تلقائيًا من Health Connect (Oraimo Watch 6 • OSW-807)."
                } else {
                    "تم الاتصال بـ Health Connect بنجاح، لكن لا توجد قراءات مسجلة لليوم بعد. تأكد من مزامنة oraimo health أو أدخل القيم يدويًا."
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error reading today Health Connect metrics", e)
            HealthMetrics(
                status = HealthSyncStatus.CONNECTED_NO_DATA,
                lastSyncedLabel = "تعذّرت القراءة",
                statusMessageAr = "تعذّرت قراءة البيانات الصحية الآن: ${e.localizedMessage ?: "خطأ غير متوقع"}"
            )
        }
    }

    fun openHealthConnectStoreOrSettings() {
        val intent = if (getSdkStatus() == HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED) {
            Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("market://details?id=com.google.android.apps.healthdata&url=healthconnect%3A%2F%2Fonboarding")
                setPackage("com.android.vending")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent("androidx.health.ACTION_HEALTH_CONNECT_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching { context.startActivity(intent) }.onFailure {
            Log.w(TAG, "Could not launch Health Connect settings/store", it)
        }
    }
}
