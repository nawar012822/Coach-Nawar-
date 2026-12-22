package com.example.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "AuthHelper"

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

sealed interface SignInResult {
    data class Success(val user: FirebaseUser) : SignInResult
    data class Cancelled(val detail: String? = null) : SignInResult
    data class Error(val messageAr: String) : SignInResult
}

private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

private fun isFirebaseInitialized(context: Context): Boolean =
    runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

suspend fun attemptSilentGoogleSignIn(context: Context): FirebaseUser? {
    if (!isFirebaseInitialized(context)) return null
    val auth = runCatching { Firebase.auth }.getOrNull() ?: return null
    if (auth.currentUser != null) return auth.currentUser
    val activity = context.findActivity() ?: return null
    val webClientId = resolveDefaultWebClientId(context)
    if (webClientId.isNullOrBlank()) return null

    return try {
        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            .setFilterByAuthorizedAccounts(true)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
        val result = credentialManager.getCredential(activity, request)
        val credential = result.credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val authResult = auth.signInWithCredential(
                GoogleAuthProvider.getCredential(googleIdToken, null)
            ).await()
            authResult.user
        } else null
    } catch (e: CancellationException) {
        throw e
    } catch (_: NoCredentialException) {
        null
    } catch (e: GetCredentialException) {
        Log.d(TAG, "Silent Google sign-in skipped: ${e.type} / ${e.message}")
        null
    } catch (e: Exception) {
        Log.w(TAG, "Silent Google sign-in failed", e)
        null
    }
}

suspend fun signInWithGoogleInteractive(context: Context): SignInResult {
    if (!isFirebaseInitialized(context)) {
        return SignInResult.Error("إعدادات Firebase غير مضمّنة في هذه النسخة.")
    }
    val activity = context.findActivity()
        ?: return SignInResult.Error("تعذّر فتح نافذة تسجيل الدخول الآن.")
    val webClientId = resolveDefaultWebClientId(context)
    if (webClientId.isNullOrBlank()) {
        return SignInResult.Error("إعدادات Google غير مكتملة بعد (default_web_client_id مفقود).")
    }

    val credentialManager = CredentialManager.create(activity)
    val primaryOption = GetSignInWithGoogleOption.Builder(webClientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(primaryOption)
        .build()

    val firstResult = try {
        completeCredentialSignIn(credentialManager, activity, primaryRequest)
    } catch (e: CancellationException) {
        throw e
    } catch (e: GetCredentialCancellationException) {
        val detail = extractDetail(e)
        Log.w(TAG, "Google Sign-In cancelled or dismissed: type=${e.type}, detail=$detail", e)
        return SignInResult.Cancelled(detail = detail)
    } catch (e: NoCredentialException) {
        Log.w(TAG, "No credential from GetSignInWithGoogleOption: ${e.message}", e)
        return SignInResult.Error("لا يوجد حساب Google مسجّل على الجهاز. أضف حسابك ثم أعد المحاولة.")
    } catch (e: GetCredentialException) {
        Log.w(TAG, "Primary Google sign-in option failed (${e.type}), trying GetGoogleIdOption fallback", e)
        val fallbackOption = GetGoogleIdOption.Builder()
            .setServerClientId(webClientId)
            .setFilterByAuthorizedAccounts(false)
            .build()
        val fallbackRequest = GetCredentialRequest.Builder()
            .addCredentialOption(fallbackOption)
            .build()
        return try {
            completeCredentialSignIn(credentialManager, activity, fallbackRequest)
        } catch (ce: CancellationException) {
            throw ce
        } catch (ce: GetCredentialCancellationException) {
            val detail = extractDetail(ce)
            Log.w(TAG, "Fallback Google Sign-In cancelled: type=${ce.type}, detail=$detail", ce)
            SignInResult.Cancelled(detail = detail)
        } catch (_: NoCredentialException) {
            SignInResult.Error(formatCredentialError(e))
        } catch (fe: GetCredentialException) {
            Log.e(TAG, "Fallback Google sign-in failed: type=${fe.type}", fe)
            SignInResult.Error(formatCredentialError(fe))
        } catch (fe: FirebaseAuthException) {
            Log.e(TAG, "FirebaseAuth failed after fallback: ${fe.errorCode}", fe)
            SignInResult.Error(formatFirebaseAuthError(fe))
        } catch (fe: Exception) {
            Log.e(TAG, "Unexpected error during fallback Google sign-in", fe)
            SignInResult.Error(fe.localizedMessage ?: "حدث خطأ أثناء تسجيل الدخول بحساب Google.")
        }
    } catch (e: FirebaseAuthException) {
        Log.e(TAG, "FirebaseAuth failed: ${e.errorCode}", e)
        return SignInResult.Error(formatFirebaseAuthError(e))
    } catch (e: Exception) {
        Log.e(TAG, "Google sign-in failed", e)
        return SignInResult.Error(e.localizedMessage ?: "حدث خطأ أثناء تسجيل الدخول بحساب Google.")
    }

    return firstResult
}

private suspend fun completeCredentialSignIn(
    credentialManager: CredentialManager,
    activity: Activity,
    request: GetCredentialRequest
): SignInResult {
    val result = credentialManager.getCredential(activity, request)
    val credential = result.credential
    return if (credential is CustomCredential &&
        credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
        val authResult = Firebase.auth
            .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
            .await()
        val user = authResult.user
        if (user != null) {
            Log.i(TAG, "Google sign-in succeeded: uid=${user.uid}")
            SignInResult.Success(user)
        } else {
            SignInResult.Error("لم يتم إرجاع بيانات الحساب من Firebase، حاول مجددًا.")
        }
    } else {
        SignInResult.Error("نوع بيانات الدخول غير مدعوم (${credential.type}).")
    }
}

private fun extractDetail(e: GetCredentialException): String? =
    e.errorMessage?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        ?: e.message?.trim()?.takeIf { it.isNotEmpty() }

private fun formatCredentialError(e: GetCredentialException): String {
    val detail = extractDetail(e).orEmpty()
    val lower = "${e.type} $detail".lowercase()
    return when {
        "28444" in lower || "developer console" in lower || "sha" in lower ||
            "caller" in lower || "10:" in lower || "reauth" in lower -> {
            "خدمات Google رفضت توقيع النسخة (SHA-1 غير مسجّل في Firebase). تأكد إنك مثبّت نسخة Debug مش Release." +
                if (detail.isNotBlank()) "\n($detail)" else ""
        }
        "network" in lower || "internet" in lower -> {
            "تأكد من اتصال الإنترنت وحاول تسجيل الدخول مرة أخرى."
        }
        else -> {
            val base = "تعذّر إكمال تسجيل الدخول بحساب Google."
            if (detail.isNotBlank()) "$base\n(${e.type.substringAfterLast('.')}: $detail)"
            else "$base\n(${e.type.substringAfterLast('.')})"
        }
    }
}

private fun formatFirebaseAuthError(e: FirebaseAuthException): String = when (e.errorCode) {
    "ERROR_OPERATION_NOT_ALLOWED" ->
        "تسجيل الدخول بحساب Google غير مفعّل في إعدادات Firebase (${e.errorCode})."
    "ERROR_INVALID_CREDENTIAL" ->
        "بيانات الدخول من Google غير صالحة أو غير مطابقة للمشروع (${e.errorCode})."
    "ERROR_NETWORK_REQUEST_FAILED" ->
        "تعذّر الاتصال بخدمة التحقق بسبب الشبكة. تأكد من الإنترنت وحاول مجددًا."
    "ERROR_USER_DISABLED" ->
        "هذا الحساب معطّل في Firebase."
    "ERROR_TOO_MANY_REQUESTS" ->
        "محاولات كثيرة متتالية. انتظر دقيقة وجرّب مرة أخرى."
    else ->
        "رفض Firebase تسجيل الدخول (${e.errorCode}): ${e.localizedMessage ?: "خطأ غير معروف"}"
}

suspend fun signOutGoogle(context: Context, onBeforeSignOut: suspend () -> Unit = {}) {
    withContext(NonCancellable) {
        runCatching { onBeforeSignOut() }
        if (isFirebaseInitialized(context)) {
            runCatching { Firebase.auth.signOut() }
        }
        runCatching {
            CredentialManager.create(context.applicationContext)
                .clearCredentialState(ClearCredentialStateRequest())
        }
    }
}
