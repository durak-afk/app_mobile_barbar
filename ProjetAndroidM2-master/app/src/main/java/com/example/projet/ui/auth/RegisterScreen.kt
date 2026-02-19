package com.example.projet.ui.auth

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

private const val TAG = "RegisterScreen"

/**
 * Écran d'inscription pour l'utilisateur.
 *
 * Affiche les champs pour le nom d'utilisateur et le mot de passe,
 * ainsi que les boutons pour s'inscrire ou revenir à l'écran de connexion.
 *
 * Gère également l'affichage des erreurs et l'état de chargement.
 *
 * @param vm instance de [AuthViewModel] pour gérer l'état et les actions
 * @param onSuccess callback exécuté après une inscription réussie
 * @param onBackClick callback exécuté pour revenir à l'écran de connexion
 */
@Composable
fun RegisterScreen(vm: AuthViewModel, onSuccess: () -> Unit, onBackClick: () -> Unit) {
    val ui by vm.ui.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CRÉER UN COMPTE",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Champ pour le nom d'utilisateur
        TextField(
            value = ui.username,
            onValueChange = {
                Log.d(TAG, "CHAMP NOM UTILISATEUR MODIFIÉ: '$it' (longueur: ${it.length})")
                vm.updateUser(it)
            },
            label = { Text("NOM D'UTILISATEUR") },
            enabled = !ui.isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Champ pour le mot de passe
        TextField(
            value = ui.password,
            onValueChange = {
                Log.d(TAG, "CHAMP MOT DE PASSE MODIFIÉ: ${it.length} caractères")
                vm.updatePass(it)
            },
            label = { Text("MOT DE PASSE") },
            visualTransformation = PasswordVisualTransformation(),
            enabled = !ui.isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        val isButtonEnabled = !ui.isLoading && ui.username.isNotBlank() && ui.password.isNotBlank()

        // Bouton d'inscription
        Button(
            onClick = {
                Log.d(TAG, "BOUTON S'INSCRIRE CLIQUÉ - nom: '${ui.username}', longueur mot de passe: ${ui.password.length}")
                vm.register {
                    Log.d(TAG, "INSCRIPTION RÉUSSIE - CALLBACK APPELÉ")
                    onSuccess()
                }
            },
            enabled = isButtonEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (ui.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("INSCRIPTION EN COURS...")
            } else {
                Text("S'INSCRIRE")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bouton pour revenir à la connexion
        Button(
            onClick = {
                Log.d(TAG, "BOUTON RETOUR CLIQUÉ - RETOUR À LA CONNEXION")
                onBackClick()
            },
            enabled = !ui.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("RETOUR À LA CONNEXION")
        }

        // Affichage des erreurs
        ui.error?.let { errorMessage ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ERREUR: $errorMessage",
                color = Color.Red,
                style = androidx.compose.material3.MaterialTheme.typography.bodyMedium
            )
            Log.e(TAG, "AFFICHAGE DU MESSAGE D'ERREUR: $errorMessage")
        }
    }
}
