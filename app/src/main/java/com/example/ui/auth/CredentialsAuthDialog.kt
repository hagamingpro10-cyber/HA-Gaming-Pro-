package com.example.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.ui.theme.SuccessGreen
import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun CredentialsAuthDialog(
    isCreateAccount: Boolean,
    linkToCurrentUser: Boolean = false,
    onToggleMode: () -> Unit,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSwitchToGoogle: () -> Unit,
    onSwitchToFacebook: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLanguage = LocalAppLanguage.current

    var displayName by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var isBusy by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var localSuccess by remember { mutableStateOf<String?>(null) }

    val invalidMailMsg = tr("Adresse e-mail invalide.")
    val resetPromptMsg = tr("Saisissez d'abord une adresse e-mail valide pour recevoir le lien de réinitialisation.")
    val resetSentPrefix = tr("E-mail de réinitialisation envoyé à")
    val shortPwdMsg = tr("Le mot de passe doit contenir au moins 6 caractères.")
    val shortNameMsg = tr("Saisissez un pseudo joueur (min 2 caractères).")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    linkToCurrentUser -> tr("Lier une adresse e-mail")
                    isCreateAccount -> tr("Créer un compte")
                    else -> tr("Connexion")
                },
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isCreateAccount && !linkToCurrentUser) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text(tr("Pseudo joueur")) },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_auth_name_input")
                    )
                }
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = { Text(tr("Adresse e-mail")) },
                    placeholder = { Text("nom@exemple.com") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_auth_email_input")
                )
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = { passwordInput = it },
                    label = { Text(tr("Mot de passe (min 6 car.)")) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = tr("Afficher/Masquer le mot de passe")
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("email_auth_password_input")
                )
                if (!isCreateAccount && !linkToCurrentUser) {
                    TextButton(
                        onClick = {
                            val mail = emailInput.trim()
                            if (!isValidEmailAddress(mail)) {
                                localError = resetPromptMsg
                                return@TextButton
                            }
                            isBusy = true
                            localError = null
                            localSuccess = null
                            runCatching { Firebase.auth.setLanguageCode(appLanguage.code) }
                            scope.launch {
                                try {
                                    Firebase.auth.sendPasswordResetEmail(mail).await()
                                    localSuccess = "$resetSentPrefix $mail !"
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    localError = mapAuthExceptionToFrench(e, "E-mail")
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("forgot_password_button")
                    ) {
                        Text(tr("Mot de passe oublié ?"), style = MaterialTheme.typography.labelMedium)
                    }
                }

                if (localError != null) {
                    Text(
                        text = localError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (localSuccess != null) {
                    Text(
                        text = localSuccess ?: "",
                        color = SuccessGreen,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!linkToCurrentUser) {
                        TextButton(onClick = onToggleMode) {
                            Text(
                                if (isCreateAccount) tr("Déjà un compte ?") else tr("Créer un compte"),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    Row {
                        TextButton(onClick = onSwitchToGoogle) {
                            Text("Google", style = MaterialTheme.typography.labelMedium)
                        }
                        if (onSwitchToFacebook != null) {
                            TextButton(onClick = onSwitchToFacebook) {
                                Text("Facebook", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                modifier = Modifier.testTag("credentials_dialog_confirm_button"),
                onClick = {
                    localError = null
                    localSuccess = null

                    val cleanEmail = emailInput.trim()
                    val cleanPwd = passwordInput
                    if (!isValidEmailAddress(cleanEmail)) {
                        localError = invalidMailMsg
                        return@Button
                    }
                    if (cleanPwd.length < 6) {
                        localError = shortPwdMsg
                        return@Button
                    }
                    if (isCreateAccount && !linkToCurrentUser && displayName.trim().length < 2) {
                        localError = shortNameMsg
                        return@Button
                    }
                    isBusy = true
                    runCatching { Firebase.auth.setLanguageCode(appLanguage.code) }
                    scope.launch {
                        try {
                            val current = Firebase.auth.currentUser
                            if (linkToCurrentUser || (isCreateAccount && current != null && current.isAnonymous)) {
                                val user = linkOrSignInWithCredential(
                                    credential = EmailAuthProvider.getCredential(cleanEmail, cleanPwd),
                                    linkToCurrentUser = linkToCurrentUser
                                )
                                if (!linkToCurrentUser) {
                                    syncChosenDisplayNameIfProvided(context, user, displayName)
                                }
                                runCatching { user?.sendEmailVerification()?.await() }
                            } else if (isCreateAccount) {
                                val result = Firebase.auth
                                    .createUserWithEmailAndPassword(cleanEmail, cleanPwd)
                                    .await()
                                syncChosenDisplayNameIfProvided(context, result.user, displayName)
                                runCatching { result.user?.sendEmailVerification()?.await() }
                            } else {
                                Firebase.auth.signInWithEmailAndPassword(cleanEmail, cleanPwd).await()
                            }
                            isBusy = false
                            onAuthSuccess()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            isBusy = false
                            localError = mapAuthExceptionToFrench(e, "E-mail")
                        }
                    }
                }
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    val label = when {
                        linkToCurrentUser -> tr("Lier l'e-mail")
                        isCreateAccount -> tr("Créer le compte")
                        else -> tr("Se connecter")
                    }
                    Text(label, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("Annuler"))
            }
        }
    )
}
