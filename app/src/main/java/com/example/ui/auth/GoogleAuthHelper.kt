package com.example.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.core.AppLanguage
import com.example.core.LocalAppLanguage
import com.example.core.tr
import com.example.core.trDynamic

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    showGuestButton: Boolean = true,
    onExploreAsGuest: () -> Unit = {},
    onSelectLanguage: ((AppLanguage) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentLanguage = LocalAppLanguage.current

    var isLoading by remember { mutableStateOf(false) }
    var isCheckingAuto by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showLangMenu by remember { mutableStateOf(false) }

    var showCredentialsDialog by remember { mutableStateOf(false) }
    var isCreateAccountMode by remember { mutableStateOf(false) }
    var showPhoneDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        consumePendingOAuthResult(
            onAuthSuccess = {
                isCheckingAuto = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isCheckingAuto = false
                errorMessage = msg
            },
            scope = scope
        )
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingAuto = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingAuto = false
            },
            scope = scope
        )
    }

    // Light Theme Auth Palette — crisp daylight readability + vivid provider logos
    val lightCanvasTop = Color(0xFFEAF1FC)
    val lightCanvasBottom = Color(0xFFF8FAFC)
    val cardSurface = Color.White
    val primaryBlue = Color(0xFF1D78FF)
    val darkText = Color(0xFF0F172A)
    val mutedText = Color(0xFF475569)
    val cleanBorder = Color(0xFFD6E0EE)
    val whiteButtonFill = Color(0xFFFFFFFF)

    fun launchGoogle() {
        errorMessage = null
        isLoading = true
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = { isLoading = false }
        )
    }

    fun launchFacebook() {
        errorMessage = null
        isLoading = true
        onFacebookSignInClicked(
            context = context,
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope
        )
    }

    fun launchGitHub() {
        errorMessage = null
        isLoading = true
        onOAuthProviderSignInClicked(
            context = context,
            providerId = "github.com",
            providerLabel = "GitHub",
            scopes = listOf("user:email"),
            onAuthSuccess = {
                isLoading = false
                onAuthSuccess()
            },
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(lightCanvasTop, lightCanvasBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (onSelectLanguage != null) {
                Row(
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box {
                        Surface(
                            color = cardSurface,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, cleanBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showLangMenu = true }
                                .testTag("auth_language_picker")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Language,
                                    contentDescription = tr("Langue sélectionnée"),
                                    tint = primaryBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${currentLanguage.flag} ${currentLanguage.nativeName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = darkText
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = mutedText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showLangMenu,
                            onDismissRequest = { showLangMenu = false }
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text("${lang.flag} ${lang.nativeName}") },
                                    onClick = {
                                        showLangMenu = false
                                        onSelectLanguage(lang)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Surface(
                color = cardSurface,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, cleanBorder),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(primaryBlue)
                            .border(2.dp, Color(0xFFDBEAFE), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ha_gaming_icon),
                            contentDescription = "Logo H.A Gaming Pro",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = tr("Bienvenue sur HA Gaming Pro"),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 22.sp
                        ),
                        color = darkText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = tr("Choisissez votre méthode de connexion préférée pour synchroniser vos favoris, points VIP et alertes."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = mutedText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    if (errorMessage != null) {
                        val localizedErr = trDynamic(errorMessage ?: "")
                        Surface(
                            color = Color(0xFFFEF2F2),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            Text(
                                text = localizedErr,
                                color = Color(0xFFB91C1C),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // 1. Primary Row: Se connecter / Créer un compte
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                errorMessage = null
                                isCreateAccountMode = false
                                showCredentialsDialog = true
                            },
                            enabled = !isLoading && !isCheckingAuto,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("sign_in_email_primary_button")
                        ) {
                            if (isCheckingAuto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(tr("Se connecter"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                errorMessage = null
                                isCreateAccountMode = true
                                showCredentialsDialog = true
                            },
                            enabled = !isLoading && !isCheckingAuto,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = whiteButtonFill,
                                contentColor = darkText
                            ),
                            border = BorderStroke(1.2.dp, cleanBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("create_account_button")
                        ) {
                            Text(tr("Créer un compte"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. Direct Email & Password Button
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            isCreateAccountMode = false
                            showCredentialsDialog = true
                        },
                        enabled = !isLoading && !isCheckingAuto,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteButtonFill,
                            contentColor = darkText
                        ),
                        border = BorderStroke(1.2.dp, cleanBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("email_sign_in_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = primaryBlue,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tr("Continuer avec E-mail"),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = darkText
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2b. Phone (SMS) Sign-In Button
                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            showPhoneDialog = true
                        },
                        enabled = !isLoading && !isCheckingAuto,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFECFDF5),
                            contentColor = Color(0xFF065F46)
                        ),
                        border = BorderStroke(1.3.dp, Color(0xFF6EE7B7)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("phone_sign_in_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10B981)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Phone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tr("Continuer avec Téléphone (SMS)"),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Color(0xFF065F46)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Google Sign-In Button
                    OutlinedButton(
                        onClick = { launchGoogle() },
                        enabled = !isLoading && !isCheckingAuto,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = whiteButtonFill,
                            contentColor = darkText
                        ),
                        border = BorderStroke(1.2.dp, cleanBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_sign_in_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = primaryBlue,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(tr("Connexion en cours..."), fontWeight = FontWeight.SemiBold, color = darkText)
                        } else {
                            GoogleGMark(modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = tr("Continuer avec Google"),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = darkText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 4. Facebook Sign-In Button
                    OutlinedButton(
                        onClick = { launchFacebook() },
                        enabled = !isLoading && !isCheckingAuto,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFEFF6FF),
                            contentColor = Color(0xFF1E3A8A)
                        ),
                        border = BorderStroke(1.3.dp, Color(0xFF93C5FD)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("facebook_sign_in_button")
                    ) {
                        Surface(
                            color = Color(0xFF1877F2),
                            shape = CircleShape,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "f",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = tr("Continuer avec Facebook"),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = Color(0xFF1E3A8A)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. Divider + GitHub Option
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = cleanBorder)
                        Text(
                            text = tr("Autres méthodes"),
                            style = MaterialTheme.typography.labelSmall,
                            color = mutedText,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = cleanBorder)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { launchGitHub() },
                        enabled = !isLoading && !isCheckingAuto,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color(0xFFF8FAFC),
                            contentColor = darkText
                        ),
                        border = BorderStroke(1.2.dp, cleanBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("github_sign_in_button")
                    ) {
                        GitHubMark(modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = tr("Continuer avec GitHub"),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = darkText
                        )
                    }

                }
            }
        }
    }

    if (showCredentialsDialog) {
        CredentialsAuthDialog(
            isCreateAccount = isCreateAccountMode,
            linkToCurrentUser = false,
            onToggleMode = { isCreateAccountMode = !isCreateAccountMode },
            onDismiss = { showCredentialsDialog = false },
            onAuthSuccess = {
                showCredentialsDialog = false
                onAuthSuccess()
            },
            onSwitchToGoogle = {
                showCredentialsDialog = false
                launchGoogle()
            },
            onSwitchToFacebook = {
                showCredentialsDialog = false
                launchFacebook()
            }
        )
    }

    if (showPhoneDialog) {
        PhoneAuthDialog(
            linkToCurrentUser = false,
            onDismiss = { showPhoneDialog = false },
            onAuthSuccess = {
                showPhoneDialog = false
                onAuthSuccess()
            }
        )
    }
}

@Composable
private fun GoogleGMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.22f
        val pad = stroke / 2f
        val arcSize = Size(size.width - stroke, size.height - stroke)
        val topLeft = Offset(pad, pad)

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -145f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 140f,
            sweepAngle = 75f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 95f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -10f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Butt)
        )
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(size.width * 0.52f, size.height * 0.5f),
            end = Offset(size.width - pad * 0.4f, size.height * 0.5f),
            strokeWidth = stroke,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
private fun GitHubMark(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val dark = Color(0xFF181717)
        // Outer circle badge
        drawCircle(color = dark, radius = w * 0.5f)
        // Simplified crisp Octocat silhouette in white inside the dark circle
        val headPath = Path().apply {
            moveTo(w * 0.28f, h * 0.42f)
            lineTo(w * 0.27f, h * 0.24f) // left ear
            lineTo(w * 0.40f, h * 0.33f)
            lineTo(w * 0.60f, h * 0.33f)
            lineTo(w * 0.73f, h * 0.24f) // right ear
            lineTo(w * 0.72f, h * 0.42f)
            cubicTo(w * 0.78f, h * 0.54f, w * 0.73f, h * 0.70f, w * 0.60f, h * 0.74f)
            lineTo(w * 0.60f, h * 0.94f)
            lineTo(w * 0.40f, h * 0.94f)
            lineTo(w * 0.40f, h * 0.74f)
            cubicTo(w * 0.27f, h * 0.70f, w * 0.22f, h * 0.54f, w * 0.28f, h * 0.42f)
            close()
        }
        drawPath(path = headPath, color = Color.White)
    }
}
