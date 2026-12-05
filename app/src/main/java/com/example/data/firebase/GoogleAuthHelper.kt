package com.example.data.firebase

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "Auth"

private fun Context.findActivity(): Activity? {
    var ctx: Context? = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@SuppressLint("DiscouragedApi")
internal fun Context.getGoogleServicesString(name: String): String? {
    val resId = resources.getIdentifier(name, "string", packageName).takeIf { it != 0 }
        ?: resources.getIdentifier(name, "string", "com.example")
    if (resId == 0) return null
    return runCatching { getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
}

/**
 * Guarantees FirebaseApp is initialized using either standard auto-init resources
 * or explicit FirebaseOptions built from google-services generated resources.
 */
fun ensureFirebaseInitialized(context: Context): Boolean {
    val appContext = context.applicationContext
    if (FirebaseApp.getApps(appContext).isNotEmpty()) return true
    return try {
        val defaultApp = FirebaseApp.initializeApp(appContext)
        if (defaultApp != null || FirebaseApp.getApps(appContext).isNotEmpty()) {
            true
        } else {
            val appId = appContext.getGoogleServicesString("google_app_id")
            val apiKey = appContext.getGoogleServicesString("google_api_key")
            val projectId = appContext.getGoogleServicesString("project_id")
            if (appId != null && apiKey != null && projectId != null) {
                val optionsBuilder = FirebaseOptions.Builder()
                    .setApplicationId(appId)
                    .setApiKey(apiKey)
                    .setProjectId(projectId)
                appContext.getGoogleServicesString("gcm_defaultSenderId")?.let {
                    optionsBuilder.setGcmSenderId(it)
                }
                appContext.getGoogleServicesString("google_storage_bucket")?.let {
                    optionsBuilder.setStorageBucket(it)
                }
                FirebaseApp.initializeApp(appContext, optionsBuilder.build())
                FirebaseApp.getApps(appContext).isNotEmpty()
            } else {
                false
            }
        }
    } catch (e: Exception) {
        Log.e(AUTH_TAG, "Failed to initialize FirebaseApp", e)
        false
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (!ensureFirebaseInitialized(context)) {
        onUnauthenticated()
        return
    }
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = context.getGoogleServicesString("default_web_client_id")
    if (clientId == null) {
        onUnauthenticated()
        return
    }
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()
    scope.launch {
        try {
            val activityContext = context.findActivity() ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (!ensureFirebaseInitialized(context)) {
        onAuthError("Konfigurasi Firebase belum terpasang pada APK ini. Unduh APK dari AI Studio atau tambahkan secret GOOGLE_SERVICES_JSON di GitHub Actions agar Login Google aktif.")
        return
    }
    val clientId = context.getGoogleServicesString("default_web_client_id")
    if (clientId == null) {
        onAuthError("Konfigurasi Google Sign-In (default_web_client_id) tidak ditemukan pada APK ini.")
        return
    }
    scope.launch {
        try {
            val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInOption)
                .build()
            val activityContext = context.findActivity() ?: context
            val cred = credentialManager.getCredential(activityContext, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onAuthError("Jenis kredensial Google tidak dikenali.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(AUTH_TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: NoCredentialException) {
            Log.w(AUTH_TAG, "No Google account available on device: ${e.message}", e)
            onAuthError("Belum ada akun Google yang login di perangkat ini. Tambahkan akun Google di Pengaturan HP lalu coba lagi.")
        } catch (e: Throwable) {
            Log.e(AUTH_TAG, "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Gagal masuk dengan akun Google. Pastikan koneksi internet aktif.")
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w(AUTH_TAG, "Failed to clear credential state: ${e.message}")
            } finally {
                runCatching { Firebase.auth.signOut() }
                onSignOutComplete()
            }
        }
    }
}
