package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "AppCheckInit"

private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

@Volatile
private var appCheckProviderInstalled = false

@Volatile
private var receivedIntentDebugToken = false

data class AppCheckStatus(
    val isDebugBuild: Boolean,
    val providerInstalled: Boolean,
    val hasRecaptchaSiteKey: Boolean,
    val hasPersistedDebugToken: Boolean,
    val persistedTokenPreview: String,
    val receivedIntentToken: Boolean
)

private fun ensureFirebaseInitialized(context: Context) {
    if (FirebaseApp.getApps(context).isEmpty()) {
        FirebaseApp.initializeApp(context)
    }
}

private fun debugStorePrefs(context: Context) = context.getSharedPreferences(
    "$DEBUG_STORE_PREFIX${FirebaseApp.getInstance().persistenceKey}",
    Context.MODE_PRIVATE
)

private fun maskToken(token: String?): String {
    val clean = token?.trim().orEmpty()
    if (clean.isEmpty()) return "None"
    return if (clean.length <= 8) {
        "••••"
    } else {
        "${clean.take(4)}••••${clean.takeLast(4)}"
    }
}

private fun hasValidRecaptchaSiteKey(context: Context): Boolean {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) return false
    return runCatching { context.getString(resId).isNotBlank() }.getOrDefault(false)
}

fun getAppCheckStatus(context: Context): AppCheckStatus {
    val persisted = if (BuildConfig.DEBUG) readPersistedAppCheckDebugToken(context) else null
    return AppCheckStatus(
        isDebugBuild = BuildConfig.DEBUG,
        providerInstalled = appCheckProviderInstalled,
        hasRecaptchaSiteKey = hasValidRecaptchaSiteKey(context),
        hasPersistedDebugToken = !persisted.isNullOrBlank(),
        persistedTokenPreview = maskToken(persisted),
        receivedIntentToken = receivedIntentDebugToken
    )
}

fun readPersistedAppCheckDebugToken(context: Context): String? {
    if (!BuildConfig.DEBUG) return null
    return try {
        ensureFirebaseInitialized(context)
        debugStorePrefs(context).getString(DEBUG_SECRET_KEY, null)?.trim()?.takeIf { it.isNotEmpty() }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to read App Check debug secret", e)
        null
    }
}

fun saveAppCheckDebugToken(context: Context, rawToken: String): Result<String> {
    if (!BuildConfig.DEBUG) {
        return Result.failure(IllegalStateException("Debug tokens can only be set in debug builds."))
    }
    val cleaned = rawToken.trim()
    if (cleaned.isEmpty()) {
        return Result.failure(IllegalArgumentException("Enter a valid debug token ID first."))
    }
    if (cleaned.any { it.isWhitespace() }) {
        return Result.failure(IllegalArgumentException("Debug token ID cannot contain spaces or line breaks."))
    }
    if (cleaned.length < 8 || cleaned.length > 128) {
        return Result.failure(IllegalArgumentException("Debug token ID should be between 8 and 128 characters."))
    }
    return try {
        ensureFirebaseInitialized(context)
        val ok = debugStorePrefs(context)
            .edit()
            .putString(DEBUG_SECRET_KEY, cleaned)
            .commit()
        if (ok) {
            Log.d(TAG, "App Check debug secret saved from Developer Options.")
            Result.success(cleaned)
        } else {
            Result.failure(IllegalStateException("Could not save debug token to device storage."))
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to save App Check debug secret", e)
        Result.failure(e)
    }
}

fun clearAppCheckDebugToken(context: Context): Boolean {
    if (!BuildConfig.DEBUG) return false
    return try {
        ensureFirebaseInitialized(context)
        val ok = debugStorePrefs(context)
            .edit()
            .remove(DEBUG_SECRET_KEY)
            .commit()
        if (ok) {
            Log.d(TAG, "App Check debug secret cleared from Developer Options.")
        }
        ok
    } catch (e: Exception) {
        Log.e(TAG, "Failed to clear App Check debug secret", e)
        false
    }
}

fun testAppCheckToken(onResult: (ok: Boolean, detail: String) -> Unit) {
    try {
        FirebaseAppCheck.getInstance()
            .getAppCheckToken(true)
            .addOnSuccessListener { result ->
                val exp = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    .format(Date(result.expireTimeMillis))
                onResult(true, "Valid App Check token received (expires at $exp).")
            }
            .addOnFailureListener { error ->
                val msg = error.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Firebase rejected the App Check token."
                onResult(false, msg)
            }
    } catch (e: Exception) {
        onResult(false, e.localizedMessage ?: "App Check is not initialized.")
    }
}

private fun persistDebugTokenIfPresent(context: Context, intent: Intent?): Boolean {
    val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()
    if (debugToken.isNullOrEmpty()) {
        return false
    }
    receivedIntentDebugToken = true
    val prefs = debugStorePrefs(context)
    val existing = prefs.getString(DEBUG_SECRET_KEY, null)
    // Synchronous commit() ensures the debug secret is persisted before provider initialization
    val saved = prefs.edit()
        .putString(DEBUG_SECRET_KEY, debugToken)
        .commit()
    if (saved) {
        if (existing != debugToken) {
            Log.d(TAG, "App Check debug secret updated successfully.")
        } else {
            Log.d(TAG, "App Check debug secret confirmed.")
        }
    } else {
        Log.e(TAG, "Failed to persist App Check debug secret.")
    }
    return saved && existing != debugToken
}

fun refreshAppCheckDebugToken(context: Context, intent: Intent?): Boolean {
    if (!BuildConfig.DEBUG) return false
    return try {
        ensureFirebaseInitialized(context)
        persistDebugTokenIfPresent(context, intent)
    } catch (e: Exception) {
        Log.e(TAG, "Failed to refresh App Check debug secret", e)
        false
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        ensureFirebaseInitialized(context)

        if (BuildConfig.DEBUG) {
            val hadToken = !intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim().isNullOrEmpty()
            if (hadToken) {
                persistDebugTokenIfPresent(context, intent)
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            if (!appCheckProviderInstalled) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                appCheckProviderInstalled = true
                Log.d(TAG, "DebugAppCheckProviderFactory installed.")
            }
        } else {
            if (appCheckProviderInstalled) return
            val resId = context.resources.getIdentifier(
                RECAPTCHA_SITE_KEY_RES,
                "string",
                context.packageName
            )
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    appCheckProviderInstalled = true
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                } else {
                    Log.e(TAG, "recaptcha_site_key resource string is blank.")
                }
            } else {
                Log.e(TAG, "recaptcha_site_key string resource not found in package.")
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
