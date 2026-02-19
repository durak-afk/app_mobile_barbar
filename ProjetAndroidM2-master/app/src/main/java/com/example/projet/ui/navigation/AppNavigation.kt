package com.example.projet.ui.navigation

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projet.ProjetApplication
import com.example.projet.ui.auth.AuthViewModel
import com.example.projet.ui.auth.LoginScreen
import com.example.projet.ui.auth.RegisterScreen
import com.example.projet.ui.barbar.BarbarianViewModel
import com.example.projet.ui.barbar.CreateBarbarianScreen
import com.example.projet.ui.barbar.FightDetailScreen
import com.example.projet.ui.barbar.FightHistoryScreen
import com.example.projet.ui.barbar.FightScreen
import com.example.projet.ui.barbar.LeaderboardScreen
import com.example.projet.ui.barbar.SpendSkillPointsScreen

/**
 * Gestionnaire de navigation de l'application.
 *
 * Définit toutes les routes de navigation et les écrans correspondants.
 * Gère également un thread périodique pour vérifier les combats reçus
 * et afficher une notification si une attaque a eu lieu.
 */
@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val barbarianViewModel: BarbarianViewModel = viewModel()
    val handler = Handler(Looper.getMainLooper())

    // Thread périodique pour vérifier les combats reçus
    val updateRunnable = object : Runnable {
        override fun run() {
            val token = authViewModel.ui.value.token ?: ""
            if(token.isNotEmpty()) {
                barbarianViewModel.getAllFight(token)
            }

            ProjetApplication.instance.fightCounter?.let { updateHisto ->
                if (ProjetApplication.instance.fightCounterComp != updateHisto) {
                    ProjetApplication.instance.fightCounterComp = updateHisto
                    Toast.makeText(
                        ProjetApplication.instance.appContext,
                        "UNE ATTAQUE A EU LIEU",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            handler.postDelayed(this, 60000)
        }
    }

    NavHost(navController, startDestination = "login") {

        // Écran de connexion
        composable("login") {
            LoginScreen(
                vm = authViewModel,
                onSuccess = {
                    val token = authViewModel.ui.value.token ?: ""
                    barbarianViewModel.fetchMyBarbarian(token)
                    barbarianViewModel.getAllFight(token)
                    handler.post(updateRunnable)
                    navController.navigate("barbar_main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate("register") }
            )
        }

        // Écran d'inscription
        composable("register") {
            RegisterScreen(
                vm = authViewModel,
                onSuccess = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Écran principal du barbare
        composable("barbar_main") {
            BarbarMainScreen(
                authViewModel = authViewModel,
                barbarianViewModel = barbarianViewModel,
                navController = navController
            )
        }

        // Création de barbare
        composable("create_barbarian") {
            val token = authViewModel.ui.value.token ?: ""
            CreateBarbarianScreen(
                vm = barbarianViewModel,
                token = token,
                onBack = { navController.popBackStack() },
                onCreated = {
                    barbarianViewModel.fetchMyBarbarian(token)
                    navController.popBackStack()
                }
            )
        }

        // Dépense de points de compétence
        composable("spend_skill_points") {
            val token = authViewModel.ui.value.token ?: ""
            val ui by barbarianViewModel.ui.collectAsState()
            val barbarian = ui.barbarian

            if (barbarian == null) {
                Text("AUCUN BARBARE À MODIFIER")
            } else {
                SpendSkillPointsScreen(
                    barbarian = barbarian,
                    onSpend = { attack, defense, accuracy, evasion ->
                        barbarianViewModel.spendSkillPoints(
                            token = token,
                            attack = attack,
                            defense = defense,
                            accuracy = accuracy,
                            evasion = evasion,
                            onSuccess = { navController.popBackStack() },
                            onError = {}
                        )
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Écran de combat
        composable("fight") {
            val token = authViewModel.ui.value.token ?: ""
            val ui by barbarianViewModel.ui.collectAsState()
            val barbarian = ui.barbarian

            if (barbarian == null) {
                Text("AUCUN BARBARE DISPONIBLE POUR COMBATTRE")
            } else {
                FightScreen(
                    myBarbarian = barbarian,
                    vm = barbarianViewModel,
                    token = token,
                    onBack = { navController.popBackStack() },
                    ui = ui
                )
            }
        }

        // Historique des combats
        composable("fight_history") {
            val token = authViewModel.ui.value.token ?: ""
            FightHistoryScreen(
                token = token,
                vm = barbarianViewModel,
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }

        // Détail d'un combat
        composable("fight_detail/{fightId}") { backStackEntry ->
            val fightId = backStackEntry.arguments?.getString("fightId")?.toIntOrNull() ?: 0
            val token = authViewModel.ui.value.token ?: ""
            FightDetailScreen(
                token = token,
                fightId = fightId,
                vm = barbarianViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Classement
        composable("leaderboard") {
            val token = authViewModel.ui.value.token ?: ""
            LeaderboardScreen(
                token = token,
                vm = barbarianViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // Déconnexion et réinitialisation de la navigation
        composable("logout") {
            ProjetApplication.instance.fightCounterComp = null
            ProjetApplication.instance.fightCounter = null
            AppNavigation()
        }
    }
}
