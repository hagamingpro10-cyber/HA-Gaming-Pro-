package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import android.util.Patterns
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseAuthWebException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

internal tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal fun isValidEmailAddress(raw: String): Boolean {
    val clean = raw.trim()
    if (clean.length < 5 || !clean.contains("@")) return false
    return runCatching { Patterns.EMAIL_ADDRESS.matcher(clean).matches() }
        .getOrElse { clean.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) }
}

internal const val PHONE_SYNTHETIC_PREFIX = "tel."
internal const val PHONE_SYNTHETIC_DOMAIN = "@phone.hagamingpro.app"

internal data class PhoneAuthIdentity(
    val displayPhone: String,
    val syntheticEmail: String
)

internal fun buildPhoneAuthIdentity(prefix: String, rawNumber: String): PhoneAuthIdentity? {
    val trimmedRaw = rawNumber.trim()
    val combined = if (trimmedRaw.startsWith("+")) trimmedRaw else "${prefix.trim()}$trimmedRaw"
    val digits = combined.filter { it.isDigit() }
    if (digits.length !in 8..15) return null
    return PhoneAuthIdentity(
        displayPhone = "+$digits",
        syntheticEmail = "$PHONE_SYNTHETIC_PREFIX$digits$PHONE_SYNTHETIC_DOMAIN"
    )
}

fun parseSyntheticPhoneFromEmail(email: String?): String? {
    val clean = email?.trim()?.lowercase().orEmpty()
    if (!clean.startsWith(PHONE_SYNTHETIC_PREFIX) || !clean.endsWith(PHONE_SYNTHETIC_DOMAIN)) {
        return null
    }
    val digits = clean.removePrefix(PHONE_SYNTHETIC_PREFIX).removeSuffix(PHONE_SYNTHETIC_DOMAIN)
    return if (digits.length in 8..15 && digits.all { it.isDigit() }) "+$digits" else null
}

internal fun normalizeE164Phone(raw: String): String {
    var cleaned = raw.trim().replace(Regex("[^+0-9]"), "")
    if (cleaned.startsWith("00")) {
        cleaned = "+" + cleaned.drop(2)
    }
    return cleaned
}

internal suspend fun syncChosenDisplayNameIfProvided(
    context: Context,
    user: FirebaseUser?,
    chosenName: String
) {
    val cleanName = chosenName.trim().take(60)
    if (user == null || cleanName.isBlank()) return
    runCatching {
        user.updateProfile(
            com.google.firebase.auth.UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()
        ).await()
    }
    runCatching {
        val db = FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))
        db.collection("users").document(user.uid).update(
            mapOf(
                "displayName" to cleanName,
                "updatedAt" to FieldValue.serverTimestamp()
            )
        ).await()
    }
}

internal fun mapAuthExceptionToFrench(
    error: Throwable,
    providerLabel: String = "Connexion"
): String {
    val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
    val rawMsg = error.localizedMessage.orEmpty()
    val isPhonePwd = providerLabel == "Téléphone"

    return when {
        error is FirebaseAuthWeakPasswordException || code == "ERROR_WEAK_PASSWORD" ->
            "Mot de passe trop faible : utilisez au moins 6 caractères."

        error is FirebaseAuthInvalidUserException ||
            code == "ERROR_USER_NOT_FOUND" ||
            code == "ERROR_USER_DISABLED" ->
            if (isPhonePwd) "Aucun compte actif trouvé pour ce numéro de téléphone."
            else "Aucun compte actif trouvé pour cet identifiant."

        error is FirebaseAuthInvalidCredentialsException ||
            code == "ERROR_WRONG_PASSWORD" ||
            code == "ERROR_INVALID_CREDENTIAL" ->
            if (isPhonePwd) "Numéro de téléphone ou mot de passe incorrect."
            else "Identifiants incorrects ou expirés. Vérifiez vos informations et réessayez."

        code == "ERROR_INVALID_EMAIL" ->
            if (isPhonePwd) "Numéro de téléphone invalide. Vérifiez l'indicatif pays."
            else "Adresse e-mail invalide. Vérifiez le format (ex : joueur@exemple.com)."

        code == "ERROR_EMAIL_ALREADY_IN_USE" ||
            code == "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" ||
            code == "ERROR_CREDENTIAL_ALREADY_IN_USE" ||
            error is FirebaseAuthUserCollisionException ->
            if (isPhonePwd) "Ce numéro possède déjà un compte. Appuyez sur « Déjà un compte ? » pour vous connecter."
            else "Un compte existe déjà avec cet e-mail ou ce numéro via une autre méthode. Connectez-vous avec cette méthode puis liez $providerLabel dans Paramètres > Sécurité."

        code == "ERROR_PROVIDER_ALREADY_LINKED" ->
            "$providerLabel est déjà associé à votre compte."

        code == "ERROR_INVALID_PHONE_NUMBER" ->
            "Numéro de téléphone invalide. Vérifiez l'indicatif pays (ex : +2250700000000)."

        code == "ERROR_INVALID_VERIFICATION_CODE" ->
            "Code SMS incorrect. Vérifiez les 6 chiffres reçus."

        code == "ERROR_SESSION_EXPIRED" ->
            "Le code SMS a expiré. Appuyez sur « Renvoyer le code »."

        error is FirebaseTooManyRequestsException ||
            code == "ERROR_TOO_MANY_REQUESTS" ||
            code == "ERROR_QUOTA_EXCEEDED" ->
            "Trop de tentatives pour le moment. Patientez quelques minutes avant de réessayer."

        code == "ERROR_OPERATION_NOT_ALLOWED" ->
            "$providerLabel n'est pas encore activé dans Firebase Console (Authentication > Sign-in method)."

        code == "ERROR_MISSING_CLIENT_IDENTIFIER" ||
            code == "ERROR_APP_NOT_AUTHORIZED" ||
            code == "ERROR_CAPTCHA_CHECK_FAILED" ||
            rawMsg.contains("Play Integrity", ignoreCase = true) ||
            rawMsg.contains("reCAPTCHA", ignoreCase = true) ->
            "Vérification de sécurité SMS requise : vérifiez votre connexion Internet, l'empreinte SHA-1/SHA-256 dans Firebase Console et autorisez le navigateur."

        error is FirebaseAuthWebException ||
            code == "ERROR_WEB_CONTEXT_CANCELED" ||
            code == "ERROR_WEB_CONTEXT_ALREADY_PRESENTED" ||
            rawMsg.contains("canceled", ignoreCase = true) ->
            "Connexion $providerLabel annulée ou fenêtre fermée avant la fin."

        error is FirebaseNetworkException ->
            "Connexion Internet requise pour utiliser $providerLabel."

        rawMsg.contains("redirect_uri", ignoreCase = true) ||
            rawMsg.contains("App ID", ignoreCase = true) ||
            rawMsg.contains("invalid_client", ignoreCase = true) ->
            "$providerLabel nécessite la configuration App ID / URI de redirection Firebase dans son portail développeur."

        rawMsg.isNotBlank() -> rawMsg
        else -> "Échec de la connexion $providerLabel."
    }
}

internal suspend fun linkOrSignInWithCredential(
    credential: AuthCredential,
    linkToCurrentUser: Boolean
): FirebaseUser? {
    val current = Firebase.auth.currentUser
    if (current != null && (current.isAnonymous || linkToCurrentUser)) {
        return try {
            current.linkWithCredential(credential).await().user
        } catch (collision: FirebaseAuthUserCollisionException) {
            if (current.isAnonymous) {
                Firebase.auth.signInWithCredential(credential).await().user
            } else {
                throw collision
            }
        } catch (e: FirebaseAuthException) {
            if (current.isAnonymous &&
                (e.errorCode == "ERROR_CREDENTIAL_ALREADY_IN_USE" ||
                    e.errorCode == "ERROR_EMAIL_ALREADY_IN_USE")
            ) {
                Firebase.auth.signInWithCredential(credential).await().user
            } else {
                throw e
            }
        }
    }
    return Firebase.auth.signInWithCredential(credential).await().user
}

fun consumePendingOAuthResult(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val pending = Firebase.auth.pendingAuthResult ?: return
    scope.launch {
        try {
            pending.await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Pending OAuth result failed", e)
            onAuthError(mapAuthExceptionToFrench(e, "OAuth"))
        }
    }
}

private fun resolveDefaultWebClientId(context: Context): String? = runCatching {
    val resId = context.resources.getIdentifier(
        "default_web_client_id",
        "string",
        context.packageName
    )
    if (resId == 0) {
        null
    } else {
        context.getString(resId).trim().takeIf { it.isNotEmpty() }
    }
}.getOrNull()

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val activity = context.findActivity() ?: run {
        onUnauthenticated()
        return
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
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
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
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
    onAuthCancelled: () -> Unit = {},
    linkToCurrentAnonymousUser: Boolean = false,
    linkToCurrentUser: Boolean = false
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Impossible de lancer Google Sign-In sans Activity.")
        return
    }
    val clientId = resolveDefaultWebClientId(context) ?: run {
        onAuthError("Configuration Google Sign-In absente (default_web_client_id).")
        return
    }
    val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(signInOption)
        .build()

    scope.launch {
        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val firebaseCred = GoogleAuthProvider.getCredential(token, null)
                val shouldLink = linkToCurrentUser || linkToCurrentAnonymousUser
                linkOrSignInWithCredential(firebaseCred, linkToCurrentUser = shouldLink)
                onAuthSuccess()
            } else {
                onAuthError("Type d'identifiant Google inattendu.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(mapAuthExceptionToFrench(e, "Google"))
        }
    }
}

fun onOAuthProviderSignInClicked(
    context: Context,
    providerId: String,
    providerLabel: String,
    scopes: List<String> = emptyList(),
    customParameters: Map<String, String> = emptyMap(),
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    linkToCurrentAnonymousUser: Boolean = false,
    linkToCurrentUser: Boolean = false
) {
    val activity = context.findActivity() ?: run {
        onAuthError("Impossible de lancer $providerLabel sans Activity.")
        return
    }
    runCatching { Firebase.auth.setLanguageCode("fr") }

    val provider = OAuthProvider.newBuilder(providerId).apply {
        if (scopes.isNotEmpty()) {
            setScopes(scopes)
        }
        customParameters.forEach { (key, value) ->
            addCustomParameter(key, value)
        }
    }.build()

    scope.launch {
        try {
            val pending = Firebase.auth.pendingAuthResult
            if (pending != null) {
                pending.await()
                onAuthSuccess()
                return@launch
            }

            val current = Firebase.auth.currentUser
            val shouldLink = current != null && (current.isAnonymous || linkToCurrentUser || linkToCurrentAnonymousUser)
            if (shouldLink && current != null) {
                try {
                    current.startActivityForLinkWithProvider(activity, provider).await()
                } catch (collision: FirebaseAuthUserCollisionException) {
                    if (current.isAnonymous) {
                        Firebase.auth.startActivityForSignInWithProvider(activity, provider).await()
                    } else {
                        throw collision
                    }
                } catch (e: FirebaseAuthException) {
                    if (current.isAnonymous &&
                        (e.errorCode == "ERROR_CREDENTIAL_ALREADY_IN_USE" ||
                            e.errorCode == "ERROR_EMAIL_ALREADY_IN_USE")
                    ) {
                        Firebase.auth.startActivityForSignInWithProvider(activity, provider).await()
                    } else {
                        throw e
                    }
                }
            } else {
                Firebase.auth.startActivityForSignInWithProvider(activity, provider).await()
            }
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Auth", "$providerLabel Sign-In failed", e)
            onAuthError(mapAuthExceptionToFrench(e, providerLabel))
        }
    }
}

fun onAnonymousSignInClicked(
    onAuthSuccess: () -> Unit,
    onFallbackLocalGuest: () -> Unit,
    scope: CoroutineScope
) {
    scope.launch {
        try {
            Firebase.auth.signInAnonymously().await()
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("Auth", "Firebase Anonymous sign-in failed, using local guest fallback: ${e.message}")
            onFallbackLocalGuest()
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
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
