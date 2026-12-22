package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import org.json.JSONObject

enum class OperationType {
    CREATE,
    UPDATE,
    DELETE,
    LIST,
    GET,
    WRITE
}

fun handleFirestoreError(
    error: Throwable,
    operationType: OperationType,
    path: String?
) {
    val sanitizedPath = path?.replace(Regex("users/[^/]+"), "users/{redacted}")
    if (BuildConfig.DEBUG) {
        val payload = JSONObject().apply {
            put("errorType", error::class.java.simpleName)
            put("error", error.message ?: error.toString())
            put("operationType", operationType.name.lowercase())
            put("path", sanitizedPath ?: JSONObject.NULL)
        }
        Log.e("FirestoreError", payload.toString())
    } else {
        Log.w("FirestoreError", "Operation ${operationType.name.lowercase()} failed (${error::class.java.simpleName})")
    }
}
