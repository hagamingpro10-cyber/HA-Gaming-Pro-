package com.example.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.core.tr

enum class LegalDocumentType(
    val title: String,
    val subtitle: String,
    val testTag: String,
    val icon: ImageVector
) {
    PRIVACY_POLICY(
        title = "Politique de confidentialité",
        subtitle = "Protection et utilisation de vos données personnelles",
        testTag = "about_privacy_policy_row",
        icon = Icons.Rounded.Policy
    ),
    LEGAL_NOTICES(
        title = "Mentions légales",
        subtitle = "Éditeur, hébergement et propriété intellectuelle",
        testTag = "about_legal_notices_row",
        icon = Icons.Rounded.Gavel
    ),
    TERMS_OF_USE(
        title = "Conditions d'utilisation",
        subtitle = "Règles d'usage, communauté et services VIP",
        testTag = "about_terms_of_use_row",
        icon = Icons.Rounded.Description
    )
}

private data class LegalSection(
    val heading: String,
    val body: String
)

@Composable
fun AboutLegalLinksCard(
    onSelectDocument: (LegalDocumentType) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            Text(
                text = tr("Informations légales"),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
            LegalDocumentType.entries.forEachIndexed { index, doc ->
                Surface(
                    onClick = { onSelectDocument(doc) },
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(doc.testTag)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = doc.icon,
                            contentDescription = tr(doc.title),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr(doc.title),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = tr(doc.subtitle),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (index < LegalDocumentType.entries.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }
    }
}

@Composable
fun LegalDocumentSheet(
    documentType: LegalDocumentType,
    supportEmail: String,
    onDismiss: () -> Unit
) {
    val cleanEmail = supportEmail.ifBlank { "support@hagamingpro.com" }
    val sections = buildLegalSections(documentType, cleanEmail)

    SettingsSheetContainer(
        title = documentType.title,
        subtitle = "HA Gaming Pro • Version ${BuildConfig.VERSION_NAME}",
        onDismiss = onDismiss
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = tr("Dernière mise à jour : décembre 2026"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(sections) { section ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = section.heading,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${tr("Contact")} : $cleanEmail",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun buildLegalSections(
    type: LegalDocumentType,
    supportEmail: String
): List<LegalSection> = when (type) {
    LegalDocumentType.PRIVACY_POLICY -> listOf(
        LegalSection(
            heading = "1. Données collectées",
            body = "Lors de l'utilisation de HA Gaming Pro, nous collectons uniquement les données nécessaires au fonctionnement du service : informations de compte (nom affiché, adresse e-mail ou numéro de téléphone selon la méthode de connexion choisie), photo de profil facultative, favoris, historique de téléchargements, points bonus, avis, messages publiés dans le forum ou le Chat Live, et jeton technique pour les notifications push."
        ),
        LegalSection(
            heading = "2. Utilisation des données",
            body = "Vos données servent exclusivement à gérer votre compte, synchroniser vos favoris et récompenses, afficher le classement communautaire, assurer le fonctionnement du forum et du Chat Live, envoyer des notifications si vous les activez, répondre à vos demandes d'assistance et améliorer la stabilité de l'application."
        ),
        LegalSection(
            heading = "3. Services tiers et publicité",
            body = "L'application s'appuie sur des services tiers reconnus : Google Firebase (authentification, base de données Cloud Firestore, notifications FCM) et Google Mobile Ads (vidéos publicitaires avec récompense facultatives), ainsi que des partenaires publicitaires. Ces prestataires peuvent traiter certains identifiants techniques conformément à leurs propres politiques de confidentialité."
        ),
        LegalSection(
            heading = "4. Autorisations de l'appareil",
            body = "Les notifications push sont facultatives et désactivables à tout moment dans les paramètres Android ou de l'application. Pour le choix d'images ou de vidéos, l'application utilise le sélecteur Android sécurisé sans demander d'accès global au stockage de votre appareil."
        ),
        LegalSection(
            heading = "5. Sécurité et conservation",
            body = "Les échanges sont transmis via des connexions chiffrées (HTTPS/TLS) et les accès aux données sont protégés par des règles de sécurité Firebase. Vos données sont conservées tant que votre compte est actif."
        ),
        LegalSection(
            heading = "6. Vos droits et suppression de compte",
            body = "Vous pouvez consulter, modifier ou supprimer vos informations de compte à tout moment. Pour toute demande d'accès, de rectification ou de suppression complète de vos données, contactez-nous à l'adresse : $supportEmail."
        )
    )

    LegalDocumentType.LEGAL_NOTICES -> listOf(
        LegalSection(
            heading = "1. Éditeur de l'application",
            body = "Application : HA Gaming Pro\nVersion : ${BuildConfig.VERSION_NAME}\nIdentifiant Android : com.aistudio.hagamingpro.kxqvzt\nContact officiel : $supportEmail"
        ),
        LegalSection(
            heading = "2. Hébergement et infrastructure",
            body = "Les services de compte, la base de données, les notifications et l'hébergement applicatif sont fournis par Google Cloud / Firebase (Google LLC)."
        ),
        LegalSection(
            heading = "3. Propriété intellectuelle",
            body = "La marque HA Gaming Pro, son logo, son interface, ses textes et ses tutoriels originaux sont protégés par le droit de la propriété intellectuelle. Les noms de jeux, logos, captures d'écran et marques tierces éventuellement mentionnés appartiennent à leurs éditeurs et propriétaires respectifs."
        ),
        LegalSection(
            heading = "4. Liens et services externes",
            body = "L'application peut contenir des liens redirigeant vers des sites, plateformes de téléchargement ou services tiers. HA Gaming Pro n'exerce aucun contrôle sur le contenu ou la disponibilité de ces sites externes."
        ),
        LegalSection(
            heading = "5. Signalement et contact",
            body = "Pour signaler un contenu inapproprié, une erreur ou toute question juridique, vous pouvez utiliser la rubrique Support dans les paramètres ou écrire directement à : $supportEmail."
        )
    )

    LegalDocumentType.TERMS_OF_USE -> listOf(
        LegalSection(
            heading = "1. Acceptation des conditions",
            body = "En téléchargeant, installant ou utilisant HA Gaming Pro, vous acceptez sans réserve les présentes conditions d'utilisation. Si vous ne les acceptez pas, veuillez ne pas utiliser l'application."
        ),
        LegalSection(
            heading = "2. Création et sécurité du compte",
            body = "L'accès aux fonctionnalités communautaires et aux récompenses nécessite un compte (Google, Téléphone SMS ou E-mail). Vous êtes responsable de la confidentialité de vos identifiants et des actions effectuées depuis votre compte."
        ),
        LegalSection(
            heading = "3. Règles du forum, des avis et du Chat Live",
            body = "Tout utilisateur s'engage à rester respectueux envers la communauté. Sont strictement interdits : le spam, le harcèlement, les propos haineux, l'usurpation d'identité, les liens malveillants, les arnaques et tout contenu illégal ou offensant."
        ),
        LegalSection(
            heading = "4. Points bonus, Roue et vidéos récompensées",
            body = "Les points bonus, tours de roue, récompenses et vidéos publicitaires récompensées n'ont aucune valeur monétaire et ne peuvent pas être échangés contre de l'argent réel. Les points liés à une vidéo publicitaire ne sont attribués qu'après confirmation complète du visionnage."
        ),
        LegalSection(
            heading = "5. Abonnements et contenus VIP",
            body = "Certains contenus, accès ou avantages peuvent être réservés aux membres VIP selon les modalités affichées dans l'application. Toute tentative de contournement, d'abus ou de fraude peut entraîner le retrait des avantages."
        ),
        LegalSection(
            heading = "6. Modération, suspension et responsabilité",
            body = "HA Gaming Pro se réserve le droit de supprimer tout contenu non conforme et de suspendre ou bannir temporairement ou définitivement un compte en cas de non-respect des présentes règles. Le service est fourni en l'état et peut évoluer à tout moment."
        ),
        LegalSection(
            heading = "7. Modification des conditions",
            body = "Ces conditions peuvent être mises à jour afin de refléter les évolutions de l'application ou des obligations légales. La poursuite de l'utilisation vaut acceptation des conditions mises à jour. Pour toute question : $supportEmail."
        )
    )
}
