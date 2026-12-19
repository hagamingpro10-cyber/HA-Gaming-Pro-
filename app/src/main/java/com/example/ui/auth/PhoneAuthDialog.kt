package com.example.ui.auth

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.ui.theme.SuccessGreen
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private val PHONE_COUNTRY_PREFIXES = listOf(
    "+225" to "CI",
    "+221" to "SN",
    "+237" to "CM",
    "+223" to "ML",
    "+226" to "BF",
    "+229" to "BJ",
    "+228" to "TG",
    "+227" to "NE",
    "+224" to "GN",
    "+33" to "FR"
)

@Composable
fun PhoneAuthDialog(
    linkToCurrentUser: Boolean = false,
    onDismiss: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val appLanguage = LocalAppLanguage.current

    var phoneInput by remember { mutableStateOf("+225") }
    var smsCodeInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var infoMessage by remember { mutableStateOf<String?>(null) }

    val invalidPhoneMsg = tr("Saisissez un numéro valide au format international (ex : +2250700000000).")
    val missingActivityMsg = tr("Impossible de lancer la vérification SMS sans Activity.")
    val codeSentMsg = tr("Code SMS envoyé ! Vérifiez vos messages et saisissez les 6 chiffres.")
    val invalidCodeMsg = tr("Saisissez le code SMS à 6 chiffres reçu.")

    fun completeWithCredential(credential: PhoneAuthCredential) {
        scope.launch {
            isBusy = true
            errorMessage = null
            try {
                linkOrSignInWithCredential(
                    credential = credential,
                    linkToCurrentUser = linkToCurrentUser
                )
                isBusy = false
                onAuthSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                isBusy = false
                errorMessage = mapAuthExceptionToFrench(e, "Téléphone")
            }
        }
    }

    fun sendVerificationSms(isResend: Boolean) {
        val normalized = normalizeE164Phone(phoneInput)
        if (!normalized.matches(Regex("^\\+[1-9][0-9]{7,14}$"))) {
            errorMessage = invalidPhoneMsg
            return
        }
        val activity = context.findActivity()
        if (activity == null) {
            errorMessage = missingActivityMsg
            return
        }

        errorMessage = null
        infoMessage = null
        isBusy = true
        runCatching { Firebase.auth.setLanguageCode(appLanguage.code) }

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                completeWithCredential(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                isBusy = false
                errorMessage = mapAuthExceptionToFrench(e, "Téléphone")
            }

            override fun onCodeSent(
                newVerificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                verificationId = newVerificationId
                resendToken = token
                isBusy = false
                infoMessage = "$codeSentMsg ($normalized)"
            }
        }

        try {
            val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
                .setPhoneNumber(normalized)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
            if (isResend && resendToken != null) {
                builder.setForceResendingToken(resendToken!!)
            }
            PhoneAuthProvider.verifyPhoneNumber(builder.build())
        } catch (e: Exception) {
            isBusy = false
            errorMessage = mapAuthExceptionToFrench(e, "Téléphone")
        }
    }

    val isCodeStep = verificationId != null

    AlertDialog(
        onDismissRequest = { if (!isBusy) onDismiss() },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Phone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (linkToCurrentUser) tr("Lier un numéro de téléphone")
                    else tr("Connexion par téléphone"),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isCodeStep) {
                    Text(
                        text = tr("Choisissez l'indicatif de votre pays puis entrez votre numéro pour recevoir un code de vérification SMS."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PHONE_COUNTRY_PREFIXES.forEach { (prefix, label) ->
                            FilterChip(
                                selected = phoneInput.startsWith(prefix),
                                onClick = {
                                    val digitsOnly = phoneInput.trim()
                                    val existingPrefix = PHONE_COUNTRY_PREFIXES
                                        .map { it.first }
                                        .sortedByDescending { it.length }
                                        .firstOrNull { digitsOnly.startsWith(it) }
                                    val localPart = if (existingPrefix != null) {
                                        digitsOnly.removePrefix(existingPrefix)
                                    } else {
                                        digitsOnly.replace("+", "")
                                    }
                                    phoneInput = prefix + localPart
                                },
                                label = { Text("$label $prefix", style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("phone_prefix_${label.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { value ->
                            phoneInput = value.filter { it.isDigit() || it == '+' || it == ' ' }.take(20)
                        },
                        label = { Text(tr("Numéro de téléphone")) },
                        placeholder = { Text("+2250700000000") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_number_input")
                    )
                } else {
                    Text(
                        text = "${tr("Saisissez le code SMS envoyé au")} ${normalizeE164Phone(phoneInput)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = smsCodeInput,
                        onValueChange = { value ->
                            smsCodeInput = value.filter { it.isDigit() }.take(6)
                        },
                        label = { Text(tr("Code SMS (6 chiffres)")) },
                        placeholder = { Text("123456") },
                        leadingIcon = { Icon(Icons.Rounded.Sms, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("phone_otp_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            enabled = !isBusy,
                            onClick = {
                                verificationId = null
                                smsCodeInput = ""
                                infoMessage = null
                                errorMessage = null
                            }
                        ) {
                            Text(tr("Changer de numéro"), style = MaterialTheme.typography.labelMedium)
                        }
                        TextButton(
                            enabled = !isBusy,
                            onClick = { sendVerificationSms(isResend = true) },
                            modifier = Modifier.testTag("phone_resend_code_button")
                        ) {
                            Text(tr("Renvoyer le code"), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                if (infoMessage != null) {
                    Text(
                        text = infoMessage ?: "",
                        color = SuccessGreen,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isBusy,
                modifier = Modifier.testTag("phone_auth_confirm_button"),
                onClick = {
                    if (!isCodeStep) {
                        sendVerificationSms(isResend = false)
                    } else {
                        val code = smsCodeInput.trim()
                        val vId = verificationId
                        if (vId.isNullOrBlank() || code.length < 6) {
                            errorMessage = invalidCodeMsg
                            return@Button
                        }
                        val credential = PhoneAuthProvider.getCredential(vId, code)
                        completeWithCredential(credential)
                    }
                }
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Vérification..."))
                } else {
                    Text(
                        text = if (isCodeStep) tr("Vérifier et se connecter")
                        else tr("Envoyer le code SMS"),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                enabled = !isBusy,
                onClick = onDismiss
            ) {
                Text(tr("Annuler"))
            }
        }
    )
}
