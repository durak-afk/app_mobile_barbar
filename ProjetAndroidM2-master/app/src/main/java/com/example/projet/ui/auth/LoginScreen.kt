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

private const val TAG = "LoginScreen"

/**
 * Écran de connexion pour l'utilisateur.
 *
 * Affiche les champs pour le nom d'utilisateur et le mot de passe,
 * ainsi que les boutons pour se connecter ou créer un compte.
 *
 * Gère également l'affichage des erreurs et l'état de chargement.
 *
 * @param vm instance de [AuthViewModel] pour gérer l'état et les actions
 * @param onSuccess callback exécuté après une connexion réussie
 * @param onRegisterClick callback exécuté lorsque l'utilisateur veut créer un compte
 */
@Composable
fun LoginScreen(vm: AuthViewModel, onSuccess: () -> Unit, onRegisterClick: () -> Unit) {
    val ui by vm.ui.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CONNEXION",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Champ pour le nom d'utilisateur
        TextField(
            value = ui.username,
            onValueChange = { vm.updateUser(it) },
            label = { Text("NOM D'UTILISATEUR") },
            enabled = !ui.isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Champ pour le mot de passe
        TextField(
            value = ui.password,
            onValueChange = { vm.updatePass(it) },
            label = { Text("MOT DE PASSE") },
            visualTransformation = PasswordVisualTransformation(),
            enabled = !ui.isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        val isLoginButtonEnabled = !ui.isLoading && ui.username.isNotBlank() && ui.password.isNotBlank()

        // Bouton de connexion
        Button(
            onClick = {
                Log.d(TAG, "BOUTON CONNEXION CLIQUÉ")
                vm.login {
                    Log.d(TAG, "CONNEXION RÉUSSIE - NAVIGATION VERS L'ÉCRAN PRINCIPAL")
                    onSuccess()
                }
            },
            enabled = isLoginButtonEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (ui.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("CONNEXION EN COURS...")
            } else {
                Text("SE CONNECTER")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bouton pour créer un compte
        Button(
            onClick = {
                Log.d(TAG, "BOUTON CREER UN COMPTE CLIQUÉ - NAVIGATION VERS L'ÉCRAN D'INSCRIPTION")
                onRegisterClick()
            },
            enabled = !ui.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CRÉER UN COMPTE")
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
