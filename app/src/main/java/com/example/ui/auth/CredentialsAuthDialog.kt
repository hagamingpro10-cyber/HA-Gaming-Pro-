package com.example.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

private val PhoneCountryPrefixes = listOf(
    "+225" to "+225 CI",
    "+221" to "+221 SN",
    "+223" to "+223 ML",
    "+226" to "+226 BF",
    "+228" to "+228 TG",
    "+229" to "+229 BJ",
    "+224" to "+224 GN",
    "+237" to "+237 CM",
    "+243" to "+243 CD",
    "+242" to "+242 CG",
    "+241" to "+241 GA",
    "+212" to "+212 MA",
    "+213" to "+213 DZ",
    "+216" to "+216 TN",
    "+33" to "+33 FR",
    "+1" to "+1 US/CA",
    "+" to "Autre"
)

@Composable
fun CredentialsAuthDialog(
    isCreateAccount: Boolean,
    linkToCurrentUser: Boolean = false,
    initialPhoneMode: Boolean = false,
    onToggleMode: () -> Unit,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit,
    onSwitchToGoogle: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLanguage = LocalAppLanguage.current

    var usePhoneMode by remember(initialPhoneMode) { mutableStateOf(initialPhoneMode) }
    var displayName by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var selectedPrefix by remember { mutableStateOf("+225") }
    var showPrefixMenu by remember { mutableStateOf(false) }
    var phoneInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var isBusy by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var localSuccess by remember { mutableStateOf<String?>(null) }

    val invalidMailMsg = tr("Adresse e-mail invalide.")
    val invalidPhoneMsg = tr("Numéro invalide (8 à 15 chiffres avec indicatif pays).")
    val resetPromptMsg = tr("Saisissez d'abord une adresse e-mail valide pour recevoir le lien de réinitialisation.")
    val resetSentPrefix = tr("E-mail de réinitialisation envoyé à")
    val shortPwdMsg = tr("Le mot de passe doit contenir au moins 6 caractères.")
    val shortNameMsg = tr("Saisissez votre nom et prénom (min 2 caractères).")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    linkToCurrentUser && usePhoneMode -> tr("Lier un numéro (sans SMS)")
                    linkToCurrentUser -> tr("Lier une adresse e-mail")
                    isCreateAccount && usePhoneMode -> tr("Inscription par téléphone")
                    isCreateAccount -> tr("Créer un compte")
                    usePhoneMode -> tr("Connexion par téléphone")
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !usePhoneMode,
                        onClick = {
                            usePhoneMode = false
                            localError = null
                            localSuccess = null
                        },
                        label = { Text(tr("E-mail")) },
                        leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auth_mode_email_chip")
                    )
                    FilterChip(
                        selected = usePhoneMode,
                        onClick = {
                            usePhoneMode = true
                            localError = null
                            localSuccess = null
                        },
                        label = { Text(tr("Téléphone")) },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("auth_mode_phone_chip")
                    )
                }

                if (isCreateAccount && !linkToCurrentUser) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = {
                            Text(if (usePhoneMode) tr("Nom et prénom") else tr("Pseudo joueur"))
                        },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("email_auth_name_input")
                    )
                }

                if (usePhoneMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            OutlinedButton(
                                onClick = { showPrefixMenu = true },
                                modifier = Modifier.testTag("phone_prefix_dropdown_button")
                            ) {
                                Text(selectedPrefix, fontWeight = FontWeight.SemiBold)
                                Icon(
                                    Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = tr("Choisir l'indicatif pays"),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            DropdownMenu(
                                expanded = showPrefixMenu,
                                onDismissRequest = { showPrefixMenu = false }
                            ) {
                                PhoneCountryPrefixes.forEach { (prefix, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            selectedPrefix = prefix
                                            showPrefixMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { value ->
                                phoneInput = value.filter { it.isDigit() || it == '+' || it == ' ' }.take(18)
                            },
                            label = { Text(tr("Numéro")) },
                            placeholder = { Text("0701020304") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("phone_password_number_input")
                        )
                    }
                } else {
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
                }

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

                if (usePhoneMode) {
                    Text(
                        text = tr("Aucun code SMS requis. Notez bien votre mot de passe : sans vérification SMS ni e-mail réel, la récupération automatique n'est pas disponible."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (!isCreateAccount && !linkToCurrentUser) {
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
                    TextButton(onClick = onSwitchToGoogle) {
                        Text("Google", style = MaterialTheme.typography.labelMedium)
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

                    val cleanPwd = passwordInput
                    val authEmail: String
                    val providerLabel: String

                    if (usePhoneMode) {
                        val identity = buildPhoneAuthIdentity(selectedPrefix, phoneInput)
                        if (identity == null) {
                            localError = invalidPhoneMsg
                            return@Button
                        }
                        authEmail = identity.syntheticEmail
                        providerLabel = "Téléphone"
                    } else {
                        val cleanEmail = emailInput.trim()
                        if (!isValidEmailAddress(cleanEmail)) {
                            localError = invalidMailMsg
                            return@Button
                        }
                        authEmail = cleanEmail
                        providerLabel = "E-mail"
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
                                    credential = EmailAuthProvider.getCredential(authEmail, cleanPwd),
                                    linkToCurrentUser = linkToCurrentUser
                                )
                                if (!linkToCurrentUser) {
                                    syncChosenDisplayNameIfProvided(context, user, displayName)
                                }
                                if (!usePhoneMode) {
                                    runCatching { user?.sendEmailVerification()?.await() }
                                }
                            } else if (isCreateAccount) {
                                val result = Firebase.auth
                                    .createUserWithEmailAndPassword(authEmail, cleanPwd)
                                    .await()
                                syncChosenDisplayNameIfProvided(context, result.user, displayName)
                                if (!usePhoneMode) {
                                    runCatching { result.user?.sendEmailVerification()?.await() }
                                }
                            } else {
                                Firebase.auth.signInWithEmailAndPassword(authEmail, cleanPwd).await()
                            }
                            isBusy = false
                            onAuthSuccess()
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            isBusy = false
                            localError = mapAuthExceptionToFrench(e, providerLabel)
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
                        linkToCurrentUser && usePhoneMode -> tr("Lier le numéro")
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
