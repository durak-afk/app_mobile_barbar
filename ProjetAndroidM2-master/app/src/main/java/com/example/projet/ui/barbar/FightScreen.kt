package com.example.projet.ui.barbar

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.projet.data.model.barbarian.Barbarian
import com.example.projet.data.model.fight.FightResult
import com.example.projet.data.model.fight.FightRound
import kotlinx.coroutines.launch

/**
 * Composable représentant l'écran de combat d'un barbare.
 *
 * Permet de lancer un combat, d'afficher l'état du combat en cours,
 * les résultats, les expériences gagnées et le journal du combat.
 *
 * @param myBarbarian Le barbare contrôlé par l'utilisateur.
 * @param vm ViewModel contenant la logique de combat.
 * @param token Token d'authentification pour les appels réseau.
 * @param onBack Action à exécuter lorsqu'on appuie sur le bouton retour.
 * @param ui État de l'interface utilisateur, notamment les avatars disponibles.
 */
@Composable
fun FightScreen(
    myBarbarian: Barbarian,
    vm: BarbarianViewModel,
    token: String,
    onBack: () -> Unit,
    ui: BarbarianViewModel.UiState
) {
    var fightResult by remember { mutableStateOf<FightResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Affichage du nom du barbare
        Text("Barbare : ${myBarbarian.name}", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        // Boutons Retour et Lancer un combat
        Row {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Retour") }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    isLoading = true
                    error = null
                    fightResult = null
                    scope.launch {
                        vm.fight(token,
                            onResult = {
                                fightResult = it
                                isLoading = false
                            },
                            onError = {
                                error = it
                                isLoading = false
                            }
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                enabled = !isLoading
            ) { Text("Lancer un combat") }
        }

        Spacer(Modifier.height(16.dp))

        // Indicateur de chargement
        if (isLoading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        // Affichage d'une erreur éventuelle
        error?.let {
            Text("Erreur : $it", color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(16.dp))
        }

        // Affichage du résultat du combat
        fightResult?.let { result ->
            Row {
                // Image du barbare
                AsyncImage(
                    contentDescription = "Avatar du barbare",
                    modifier = Modifier
                        .size(160.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                    model = if (ui.avatars.toString() == "[]" || ui.avatars.toString() == "null")
                        "https://vps.vautard.fr/barbarians/avatars/a1.png"
                    else if (myBarbarian.avatar_id <= 10)
                        "https://vps.vautard.fr/${ui.avatars[myBarbarian.avatar_id-1].image_path}"
                    else
                        "https://vps.vautard.fr/${ui.avatars[myBarbarian.avatar_id-2].image_path}"
                )
                Spacer(Modifier.width(10.dp))

                // Indication "VS"
                Text(
                    "VS",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 75.dp),
                    color = Color.Red,
                    fontStyle = FontStyle.Italic,
                    fontFamily = FontFamily.Serif
                )
                Spacer(Modifier.width(10.dp))

                // Image de l'adversaire
                AsyncImage(
                    contentDescription = "Avatar de l'adversaire",
                    modifier = Modifier
                        .size(160.dp)
                        .border(1.dp, Color.Gray, RoundedCornerShape(8.dp)),
                    model = if (ui.avatars.toString() == "[]")
                        "https://vps.vautard.fr/barbarians/avatars/a1.png"
                    else if (result.opponent.avatar_id <= 10)
                        "https://vps.vautard.fr/${ui.avatars[result.opponent.avatar_id-1].image_path}"
                    else
                        "https://vps.vautard.fr/${ui.avatars[result.opponent.avatar_id-2].image_path}"
                )
            }

            // Informations sur l'adversaire et l'expérience
            Text("Adversaire : ${result.opponent.name}", style = MaterialTheme.typography.titleMedium)
            Text("Exp gagné : ${result.exp_gain}")
            Spacer(Modifier.height(16.dp))

            // Résultat du combat
            Text("Résultat : ${if (result.winner_id == myBarbarian.id) "Victoire" else "Défaite"}")
            Spacer(Modifier.height(16.dp))

            // Journal du combat
            Text("Log du combat :", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            LazyColumn {
                items(result.log.rounds) { round: FightRound ->
                    LogFight(round, result.log.attacker_id)
                }
            }
        }
    }
}
