package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.tr

private data class TourStep(
    val title: String,
    val message: String,
    val badge: String,
    val icon: ImageVector,
    val accent: Color,
    val targetAlignment: Alignment
)

@Composable
fun OnboardingTourOverlay(
    onNavigateHint: (Int) -> Unit,
    onFinish: () -> Unit
) {
    val steps = remember {
        listOf(
            TourStep(
                title = "Bienvenue sur Accueil",
                message = "Retrouve les jeux mis en avant, le Top 10, les dernières sorties, le Labo Compatibilité et les raccourcis rapides.",
                badge = "Étape 1 • Accueil",
                icon = Icons.Rounded.Home,
                accent = Color(0xFF1D78FF),
                targetAlignment = Alignment.TopCenter
            ),
            TourStep(
                title = "Roue Cadeaux & Store Apps",
                message = "Tourne la roue chaque jour pour gagner des points ou des jours VIP, et télécharge les émulateurs officiels dans le Store.",
                badge = "Étape 2 • Bonus",
                icon = Icons.Rounded.Casino,
                accent = Color(0xFFF5B700),
                targetAlignment = Alignment.Center
            ),
            TourStep(
                title = "Jeux & Catalogues",
                message = "Explore toutes les plateformes (Android, PSP, PS2, Dolphin, Winlator, PC, Vita…) avec fiches complètes et liens.",
                badge = "Étape 3 • Jeux",
                icon = Icons.Rounded.SportsEsports,
                accent = Color(0xFF06B6D4),
                targetAlignment = Alignment.BottomStart
            ),
            TourStep(
                title = "Forum & Chat Live (VIP)",
                message = "Échange avec la communauté. Le Chat Live et le Contact direct avec l'administrateur sont réservés aux membres VIP.",
                badge = "Étape 4 • Forum",
                icon = Icons.Rounded.Forum,
                accent = Color(0xFF10B981),
                targetAlignment = Alignment.BottomCenter
            ),
            TourStep(
                title = "Tutoriels vidéo intégrés",
                message = "Regarde les vidéos YouTube des guides 60 FPS directement dans l'application, sans quitter H.A Gaming Pro !",
                badge = "Étape 5 • Tutoriels",
                icon = Icons.Rounded.Movie,
                accent = Color(0xFFEF4444),
                targetAlignment = Alignment.BottomCenter
            ),
            TourStep(
                title = "Actualités & Notifications",
                message = "Suis les news gaming et reçois les messages de l'administrateur, les activations VIP et les sorties dans ta cloche.",
                badge = "Étape 6 • Actualités",
                icon = Icons.Rounded.Newspaper,
                accent = Color(0xFF8B5CF6),
                targetAlignment = Alignment.TopEnd
            ),
            TourStep(
                title = "Mise à jour de l'application",
                message = "Vérifie depuis la barre de navigation si ta version correspond à la version recommandée par l'administrateur.",
                badge = "Étape 7 • Mise à jour",
                icon = Icons.Rounded.SystemUpdate,
                accent = Color(0xFFF97316),
                targetAlignment = Alignment.BottomEnd
            ),
            TourStep(
                title = "Paramètres, Mini-jeux & VIP",
                message = "Personnalise les thèmes, les sonneries, la langue (VIP), joue au Quiz 5 questions/jour et accède à l'espace VIP.",
                badge = "Étape 8 • Paramètres",
                icon = Icons.Rounded.Settings,
                accent = Color(0xFF3B82F6),
                targetAlignment = Alignment.BottomEnd
            ),
            TourStep(
                title = "Assistant IA Pro (VIP)",
                message = "Le bouton IA flottant analyse ton téléphone et t'aide à régler PPSSPP, NetherSX2, Winlator et tes erreurs (réservé VIP).",
                badge = "Étape 9 • IA Pro",
                icon = Icons.Rounded.AutoAwesome,
                accent = Color(0xFFEC4899),
                targetAlignment = Alignment.BottomEnd
            )
        )
    }

    var stepIndex by remember { mutableIntStateOf(0) }
    val step = steps[stepIndex]
    val isLast = stepIndex == steps.lastIndex

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.68f))
            .clickable(enabled = true, onClick = {})
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 72.dp)
            .testTag("onboarding_tour_overlay")
    ) {
        Column(
            modifier = Modifier
                .align(step.targetAlignment)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = Color(0xFF0E172A),
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.8.dp, step.accent.copy(alpha = 0.85f)),
                    shadowElevation = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = step.accent.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Icon(
                                        imageVector = step.icon,
                                        contentDescription = null,
                                        tint = step.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = tr(step.badge),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = step.accent
                                    )
                                }
                            }
                            IconButton(
                                onClick = onFinish,
                                modifier = Modifier.testTag("onboarding_skip_icon")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = tr("Fermer le guide"),
                                    tint = Color.White.copy(alpha = 0.72f)
                                )
                            }
                        }

                        Text(
                            text = tr(step.title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = tr(step.message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            steps.indices.forEach { idx ->
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (idx == stepIndex) 20.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (idx == stepIndex) step.accent
                                            else Color.White.copy(alpha = 0.25f)
                                        )
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (stepIndex > 0) {
                                OutlinedButton(
                                    onClick = {
                                        stepIndex--
                                        onNavigateHint(stepIndex)
                                    },
                                    modifier = Modifier.testTag("onboarding_prev_button")
                                ) {
                                    Text(tr("Précédent"))
                                }
                            } else {
                                TextButton(
                                    onClick = onFinish,
                                    modifier = Modifier.testTag("onboarding_skip_button")
                                ) {
                                    Text(tr("Passer"), color = Color(0xFF94A3B8))
                                }
                            }

                            Button(
                                onClick = {
                                    if (isLast) {
                                        onFinish()
                                    } else {
                                        stepIndex++
                                        onNavigateHint(stepIndex)
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = step.accent,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("onboarding_next_button")
                            ) {
                                Text(
                                    text = if (isLast) tr("C'est parti !") else tr("Suivant"),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Speech bubble pointer tail
            Canvas(
                modifier = Modifier
                    .width(26.dp)
                    .height(14.dp)
            ) {
                val p = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width / 2f, size.height)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(p, color = Color(0xFF0E172A))
                drawPath(
                    p,
                    color = step.accent.copy(alpha = 0.85f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}
