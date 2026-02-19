package com.example.projet.ui.barbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.projet.data.model.barbarian.LeaderboardBarbarian
import com.example.projet.data.remote.ApiResult

/**
 * Écran affichant le classement des barbares en fonction de leur popularité (love).
 *
 * Récupère la liste des barbares depuis le repository via le token fourni,
 * affiche un indicateur de chargement pendant la récupération,
 * gère les erreurs de chargement et affiche les résultats dans un LazyColumn.
 *
 * @param token Le token d'authentification pour effectuer les requêtes API
 * @param vm Le ViewModel contenant les données et fonctions du barbare
 * @param onBack Callback appelé pour revenir à l'écran précédent
 */
@Composable
fun LeaderboardScreen(
    token: String,
    vm: BarbarianViewModel,
    onBack: () -> Unit
) {
    var leaders by remember { mutableStateOf<List<LeaderboardBarbarian>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val ui by vm.ui.collectAsState()

    // Chargement du classement à l'initialisation
    LaunchedEffect(Unit) {
        when (val res = vm.repo.getLeaderboard(token)) {
            is ApiResult.Success -> {
                leaders = res.data.sortedByDescending { it.love }
                errorMessage = null
            }
            is ApiResult.Error -> {
                leaders = emptyList()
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
        // En-tête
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
                    text = "\uD83C\uDFC6",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                "Classement des Barbares",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(16.dp))

        // Contenu selon l'état
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            errorMessage != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ERREUR DE CHARGEMENT",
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
            leaders.isEmpty() -> {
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
                            text = "TROPHÉE",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = "Aucun barbare dans le classement",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(leaders) { index, barbarian ->
                        LeaderboardItem(
                            rank = index + 1,
                            barbarian = barbarian,
                            ui = ui
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("RETOUR")
        }
    }
}
