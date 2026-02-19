package com.example.projet.ui.barbar

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.projet.ProjetApplication
import com.example.projet.data.model.fight.MyFight
import com.example.projet.data.remote.ApiResult

/**
 * Composable représentant l'écran de détails d'un combat.
 *
 * Affiche les informations détaillées d'un combat donné, incluant :
 * - Noms de l'attaquant et du défenseur
 * - Vainqueur
 * - Expérience gagnée
 * - Date du combat
 * - Journal des rounds
 *
 * Gère également l'état de chargement et le cas où le combat n'est pas récupérable.
 *
 * @param token Token d'authentification pour récupérer le combat.
 * @param fightId ID du combat à afficher.
 * @param vm ViewModel contenant la logique et les données du combat.
 * @param onBack Action à exécuter lorsqu'on appuie sur le bouton retour.
 */
@Composable
fun FightDetailScreen(
    token: String,
    fightId: Int,
    vm: BarbarianViewModel,
    onBack: () -> Unit
) {
    var fight by remember { mutableStateOf<MyFight?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    // Chargement du combat depuis le repository lors de la composition
    LaunchedEffect(fightId) {
        when (val res = vm.repo.getFightById(token, fightId)) {
            is ApiResult.Success -> fight = res.data
            is ApiResult.Error -> fight = null
        }
        isLoading = false
    }

    Column(modifier = Modifier.padding(16.dp)) {
        when {
            isLoading -> {
                // Affichage d'un indicateur de chargement
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            fight == null -> {
                // Message si le combat n'a pas pu être récupéré
                Text("Impossible de récupérer le combat")
            }
            else -> {
                // Récupération des noms des combattants depuis les SharedPreferences
                val pref = ProjetApplication.instance.appContext!!
                    .getSharedPreferences("barbar", Context.MODE_PRIVATE)

                var entityA = pref.getString(fight!!.attacker_id.toString(),"Barbarian,Inconnu")
                entityA = entityA!!.substring(9)
                val attackerName = entityA.split(',')[1].substring(6)

                var entityD = pref.getString(fight!!.defender_id.toString(),"Barbarian,Inconnu")
                entityD = entityD!!.substring(9)
                val defenderName = entityD.split(',')[1].substring(6)

                // Titre du combat
                Text("Combat #${fight!!.id}", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))

                // Informations sur l'attaquant et le défenseur
                Row {
                    Text("Attaquant: $attackerName")
                    Image(
                        painter = rememberAsyncImagePainter(
                            "https://img.freepik.com/premium-vector/red-sword-with-red-handle-red-cross-it_579306-30091.jpg"
                        ),
                        contentDescription = "",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Défenseur: $defenderName")
                    Image(
                        painter = rememberAsyncImagePainter(
                            "https://img.freepik.com/premium-vector/blue-shield-protection-sign-white-background_322958-3256.jpg"
                        ),
                        contentDescription = "",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Vainqueur
                Row {
                    Text("Vainqueur: ${if (fight!!.winner_id == fight!!.attacker_id) attackerName else defenderName}")
                    Image(
                        painter = rememberAsyncImagePainter(
                            "https://img.freepik.com/vecteurs-libre/couronne-dans-style-ligne-remplie_78370-9590.jpg?semt=ais_hybrid&w=740&q=80"
                        ),
                        contentDescription = "",
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Expérience et date
                Text("Exp gagnée: Attaquant ${fight!!.exp_attacker} / Défenseur ${fight!!.exp_defender}")
                Text("Date: ${fight!!.created_at}")
                Spacer(Modifier.height(8.dp))

                // Journal des rounds si disponible
                LazyColumn(modifier = Modifier.fillMaxHeight(0.9f)) {
                    item {
                        fight!!.log?.rounds?.forEach { round ->
                            LogFight(round, fight!!.attacker_id)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bouton de retour
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Retour")
        }
    }
}
