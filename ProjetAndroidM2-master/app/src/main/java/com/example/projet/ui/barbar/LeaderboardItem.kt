package com.example.projet.ui.barbar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.example.projet.data.model.barbarian.LeaderboardBarbarian

/**
 * Composant affichant un élément du classement des barbares.
 *
 * Affiche :
 * - Le rang du barbare avec couleur spécifique pour le top 3.
 * - L'avatar du barbare ou une initiale si pas d'image.
 * - Le nom, le niveau (love) et l'expérience (exp).
 * - Une médaille textuelle pour les trois premiers.
 *
 * @param rank Le rang du barbare dans le classement (1 pour premier)
 * @param barbarian Les données du barbare
 * @param ui L'état UI du BarbarianViewModel, nécessaire pour récupérer les avatars
 */
@Composable
fun LeaderboardItem(
    rank: Int,
    barbarian: LeaderboardBarbarian,
    ui: BarbarianViewModel.UiState
) {
    val rankColor = when (rank) {
        1 -> Color(0xFFFFD700) // OR
        2 -> Color(0xFFC0C0C0) // ARGENT
        3 -> Color(0xFFCD7F32) // BRONZE
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val rankEmoji = when (rank) { 1 -> "🥇" 2 -> "🥈" 3 -> "🥉" else -> "" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (rank <= 3) 6.dp else 2.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (rank <= 3) rankColor.copy(alpha = 0.1f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Badge de classement
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(rankColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$rank",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (rank <= 3) Color.White else Color.Black
                )
            }

            Spacer(Modifier.width(12.dp))

            // Avatar
            barbarian.avatar_id?.let { avatarId ->
                val avatarUrl = if (avatarId <= 10) {
                    "https://vps.vautard.fr/${ui.avatars[avatarId - 1].image_path}"
                } else {
                    "https://vps.vautard.fr/${ui.avatars[avatarId - 2].image_path}"
                }

                Image(
                    painter = rememberAsyncImagePainter(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(avatarUrl)
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = "Avatar de ${barbarian.name}",
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } ?: run {
                // Avatar par défaut si pas d'image
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = barbarian.name.firstOrNull()?.uppercase() ?: "?",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Informations du barbare
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = barbarian.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Niveau
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "NIV.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${barbarian.love}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    // Expérience
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "XP:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${barbarian.exp}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Médaille pour le top 3
            if (rank <= 3) {
                Text(
                    text = rankEmoji,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}
