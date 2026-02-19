package com.example.projet.ui.barbar

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.projet.data.model.fight.MyFight
import com.example.projet.data.remote.ApiResult

/**
 * Composable représentant l'écran d'historique des combats.
 *
 * Affiche la liste des combats réalisés par le joueur et permet
 * d'accéder aux détails d'un combat en double-cliquant.
 *
 * Gère les états de chargement, d'erreur et l'affichage de la liste vide.
 *
 * @param token Token d'authentification pour récupérer les combats.
 * @param vm ViewModel contenant la logique métier et les données.
 * @param navController Contrôleur de navigation pour passer aux détails d'un combat.
 * @param onBack Action à exécuter lorsqu'on appuie sur le bouton retour.
 */
@Composable
fun FightHistoryScreen(
    token: String,
    vm: BarbarianViewModel,
    navController: NavController,
    onBack: () -> Unit
) {
    var fights by remember { mutableStateOf<List<MyFight>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Chargement des combats lors de la première composition
    LaunchedEffect(Unit) {
        when (val res = vm.repo.getMyFights(token)) {
            is ApiResult.Success -> {
                fights = res.data
                errorMessage = null
            }
            is ApiResult.Error -> {
                fights = emptyList()
                errorMessage = res.exception.message
            }
        }
        isLoading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // En-tête de l'écran
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚔️",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "Historique des Combats",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        // Contenu principal selon l'état
        when {
            isLoading -> {
                // Affichage d'un indicateur de chargement
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            errorMessage != null -> {
                // Affichage d'une erreur
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "❌ Erreur de chargement",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            fights.isEmpty() -> {
                // Affichage si aucun combat n'est présent
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⚔️",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Aucun combat trouvé",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                // Liste des combats existants
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(fights) { fight ->
                        FightItem(
                            fight = fight,
                            onDoubleClick = {
                                // Récupération des informations pour le détail du combat
                                vm.getBarbarianById(fight.attacker_id, token)
                                vm.getBarbarianById(fight.defender_id, token)
                                navController.navigate("fight_detail/${fight.id}")
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bouton de retour
        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retour")
        }
    }
}
