package com.example.projet.ui.navigation

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.projet.ui.auth.AuthViewModel
import com.example.projet.ui.barbar.BarbarianViewModel

/**
 * Écran principal du barbare.
 *
 * Affiche les informations du barbare de l'utilisateur,
 * permet de naviguer vers la création de barbare,
 * la dépense de points de compétence, les combats,
 * l'historique des combats et le classement.
 *
 * Gère également la déconnexion de l'utilisateur.
 *
 * @param authViewModel instance de [AuthViewModel] pour l'état et actions d'authentification
 * @param barbarianViewModel instance de [BarbarianViewModel] pour l'état et actions du barbare
 * @param navController instance de [NavController] pour la navigation
 */
@Composable
fun BarbarMainScreen(
    authViewModel: AuthViewModel,
    barbarianViewModel: BarbarianViewModel,
    navController: NavController
) {
    val token = authViewModel.ui.value.token ?: ""
    val ui by barbarianViewModel.ui.collectAsState()

    // Charger les informations du barbare et les avatars une seule fois
    LaunchedEffect(Unit) {
        barbarianViewModel.fetchMyBarbarian(token)
        barbarianViewModel.fetchAvatars(token)
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("MON BARBAR", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        if (ui.isLoading) {
            CircularProgressIndicator()
        } else {
            ui.barbarian?.let { barbarian ->
                Row {
                    BarbarianItem(barbarian)
                    Spacer(Modifier.height(16.dp))
                    Spacer(Modifier.width(20.dp))

                    // Affichage de l'avatar du barbare
                    AsyncImage(
                        contentDescription = "",
                        modifier = Modifier
                            .size(160.dp)
                            .border(
                                width = 1.dp,
                                color = Color.Gray,
                                shape = RoundedCornerShape(8.dp)
                            ),
                        model = if (ui.avatars.isEmpty()) {
                            "https://vps.vautard.fr/barbarians/avatars/a1.png"
                        } else if (barbarian.avatar_id <= 10) {
                            "https://vps.vautard.fr/${ui.avatars[barbarian.avatar_id - 1].image_path}"
                            /*
                            Log.d("TEST",barbarian.avatar_id.toString())
                            Log.d("TEST",ui.avatars.toString())
                            for (i in 0..(ui.avatars.size-1)){
                                Log.d("TEST","item : $i  "+ui.avatars[i].toString())
                            }*/
                        } else {
                            // Cas particulier pour les IDs supérieurs à 10 car id=11 n'éxiste pas
                            "https://vps.vautard.fr/${ui.avatars[barbarian.avatar_id - 2].image_path}"
                        }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Boutons d'action sur le barbare
                Row {
                    Button(
                        onClick = { navController.navigate("create_barbarian") },
                        modifier = Modifier.weight(1f)
                    ) { Text("CRÉER UN BARBARE") }

                    Spacer(Modifier.width(8.dp))

                    Button(
                        onClick = { navController.navigate("spend_skill_points") },
                        modifier = Modifier.weight(1f),
                        enabled = barbarian.skill_points > 0
                    ) { Text("UTILISER POINTS") }
                }

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { navController.navigate("fight") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("ALLER AU COMBAT") }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { navController.navigate("fight_history") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("HISTORIQUE DES COMBATS") }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { navController.navigate("leaderboard") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("VOIR LE CLASSEMENT") }

            } ?: run {
                // Cas où l'utilisateur n'a pas encore de barbare
                Text("VOUS N’AVEZ PAS ENCORE DE BARBARE")
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.navigate("create_barbarian") }) {
                    Text("CRÉER UN BARBARE")
                }
            }

            Spacer(Modifier.weight(1f)) // pousse le bouton déconnexion en bas

            // Bouton de déconnexion
            Button(
                onClick = {
                    authViewModel.logout()
                    navController.navigate("logout") {
                        popUpTo("barbar_main") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("DÉCONNEXION", color = Color.White)
            }
        }
    }
}
