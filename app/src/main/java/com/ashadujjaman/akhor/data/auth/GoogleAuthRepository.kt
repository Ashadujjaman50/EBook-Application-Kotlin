package com.ashadujjaman.akhor.data.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.ashadujjaman.akhor.BuildConfig
import com.ashadujjaman.akhor.data.repository.AuthRepository
import com.ashadujjaman.akhor.data.repository.GoogleSignInResult
import com.ashadujjaman.akhor.domain.model.AuthUser
import com.google.android.gms.tasks.Task
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class GoogleAuthRepository(context: Context) : AuthRepository {

    private val appContext = context.applicationContext

    override fun isGoogleSignInConfigured(): Boolean = !resolveWebClientId().isNullOrBlank()

    override fun currentSignedInUser(): AuthUser? {
        if (FirebaseApp.getApps(appContext).isEmpty()) return null
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull() ?: return null
        return AuthUser(
            uid = user.uid,
            displayName = user.displayName,
            email = user.email,
            photoUrl = user.photoUrl?.toString(),
            isSignedIn = true,
        )
    }

    override suspend fun getIdToken(forceRefresh: Boolean): String? {
        if (FirebaseApp.getApps(appContext).isEmpty()) return null
        val user = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull() ?: return null
        return runCatching { user.getIdToken(forceRefresh).awaitResult().token }.getOrNull()
    }

    override suspend fun signInWithGoogle(activityContext: Context): GoogleSignInResult {
        val webClientId = resolveWebClientId()
        if (webClientId.isNullOrBlank()) {
            return GoogleSignInResult.Error(
                message = "Google Sign-In is not linked yet. Add app/google-services.json from Firebase Console (or set GOOGLE_WEB_CLIENT_ID in .env).",
                needsConfig = true,
            )
        }

        val credentialManager = CredentialManager.create(activityContext)
        val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val response = credentialManager.getCredential(
                context = activityContext,
                request = request,
            )
            val credential = response.credential
            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val authUser = completeWithFirebaseOrGoogleProfile(googleIdCredential)
                GoogleSignInResult.Success(authUser)
            } else {
                GoogleSignInResult.Error("Unexpected credential type returned by Google Sign-In.")
            }
        } catch (_: GetCredentialCancellationException) {
            GoogleSignInResult.Cancelled
        } catch (_: NoCredentialException) {
            GoogleSignInResult.Error(
                "No Google account is signed in on this device yet. Add one in Android Settings or continue as Guest.",
            )
        } catch (e: GoogleIdTokenParsingException) {
            GoogleSignInResult.Error("Could not read Google ID token (${e.localizedMessage ?: "invalid token"}). Please try again.")
        } catch (e: GetCredentialException) {
            val detail = e.errorMessage?.toString().orEmpty()
            val needsConfig = detail.contains("Developer", ignoreCase = true) ||
                detail.contains("10", ignoreCase = true) ||
                detail.contains("28444")
            GoogleSignInResult.Error(
                message = if (needsConfig) {
                    "Google Sign-In configuration mismatch (verify SHA-1 fingerprint and OAuth Web Client ID in Firebase Console)."
                } else {
                    detail.ifBlank { "Google Sign-In could not be completed. You can continue writing without an account." }
                },
                needsConfig = needsConfig,
            )
        } catch (e: Exception) {
            GoogleSignInResult.Error(
                e.localizedMessage ?: "Sign-In failed. You can continue using AKHOR without signing in.",
            )
        }
    }

    override suspend fun signOut() {
        runCatching {
            CredentialManager.create(appContext).clearCredentialState(ClearCredentialStateRequest())
        }
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            runCatching { FirebaseAuth.getInstance().signOut() }
        }
    }

    private suspend fun completeWithFirebaseOrGoogleProfile(
        googleCred: GoogleIdTokenCredential,
    ): AuthUser {
        if (FirebaseApp.getApps(appContext).isNotEmpty()) {
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val result = FirebaseAuth.getInstance().signInWithCredential(firebaseCred).awaitResult()
            val fbUser = result.user
            if (fbUser != null) {
                return AuthUser(
                    uid = fbUser.uid,
                    displayName = fbUser.displayName ?: googleCred.displayName,
                    email = fbUser.email ?: googleCred.id,
                    photoUrl = (fbUser.photoUrl ?: googleCred.profilePictureUri)?.toString(),
                    isSignedIn = true,
                )
            }
        }

        return AuthUser(
            uid = googleCred.id,
            displayName = googleCred.displayName,
            email = googleCred.id,
            photoUrl = googleCred.profilePictureUri?.toString(),
            isSignedIn = true,
        )
    }

    private fun resolveWebClientId(): String? {
        val packageName = appContext.packageName
        val candidateNames = listOf("default_web_client_id", "google_web_client_id")
        for (resName in candidateNames) {
            val resId = appContext.resources.getIdentifier(resName, "string", packageName)
            if (resId != 0) {
                val value = runCatching { appContext.getString(resId) }.getOrNull()?.trim().orEmpty()
                if (isValidClientId(value)) return value
            }
        }
        val buildConfigValue = runCatching {
            BuildConfig::class.java.getField("GOOGLE_WEB_CLIENT_ID").get(null) as? String
        }.getOrNull()?.trim().orEmpty()
        if (isValidClientId(buildConfigValue)) return buildConfigValue

        return null
    }

    private fun isValidClientId(value: String): Boolean {
        return value.isNotBlank() &&
            !value.startsWith("your-", ignoreCase = true) &&
            !value.startsWith("MY_", ignoreCase = true) &&
            value.contains(".apps.googleusercontent.com")
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { exception ->
        if (cont.isActive) cont.resumeWithException(exception)
    }
    addOnCanceledListener {
        cont.cancel()
    }
}
