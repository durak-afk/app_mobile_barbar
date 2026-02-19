package com.example.projet.ui.barbar

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter

private const val TAG = "CreateBarbarianScreen"

/**
 * Écran de création d'un barbare.
 *
 * Permet à l'utilisateur de saisir un nom pour son barbare,
 * de sélectionner un avatar parmi la liste disponible,
 * et de créer le barbare via [BarbarianViewModel].
 *
 * Affiche également un indicateur de chargement et gère l'état de l'UI.
 *
 * @param vm instance de [BarbarianViewModel] pour gérer l'état et les actions
 * @param token token d'authentification
 * @param onBack callback exécuté pour revenir à l'écran précédent
 * @param onCreated callback exécuté après la création réussie du barbare
 */
@Composable
fun CreateBarbarianScreen(
    vm: BarbarianViewModel,
    token: String,
    onBack: () -> Unit,
    onCreated: () -> Unit
) {
    val ui by vm.ui.collectAsState()
    var name by remember { mutableStateOf("") }
    var selectedAvatarId by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "CRÉER VOTRE BARBARE",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(24.dp))

        // Champ pour le nom du barbare
        TextField(
            value = name,
            onValueChange = {
                name = it
                Log.d(TAG, "NOM SAISI: $it")
            },
            label = { Text("NOM DU BARBARE") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        Text("Sélectionnez un avatar :", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))

        // Liste des avatars
        if (ui.avatars.isEmpty() && ui.isLoading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (!ui.isLoading && ui.avatars.isEmpty()) {
            Text("Aucun avatar disponible", color = Color.Gray)
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(ui.avatars, key = { it.id }) { avatar ->
                    Log.d("IMAGE", avatar.image_path)
                    Image(
                        painter = rememberAsyncImagePainter("https://vps.vautard.fr/${avatar.image_path}"),
                        contentDescription = "Avatar ${avatar.id}",
                        modifier = Modifier
                            .size(80.dp)
                            .clickable {
                                selectedAvatarId = avatar.id
                                Log.d(TAG, "AVATAR SÉLECTIONNÉ: ${avatar.id}")
                            }
                            .border(
                                width = if (selectedAvatarId == avatar.id) 2.dp else 1.dp,
                                color = if (selectedAvatarId == avatar.id) Color.Green else Color.Gray,
                                shape = RoundedCornerShape(8.dp)
                            )
                    )
                }
            }
        }

        // Affichage de l'avatar sélectionné en plus grand
        selectedAvatarId?.let { id ->
            val avatar = ui.avatars.find { it.id == id }
            avatar?.let {
                Spacer(Modifier.height(16.dp))
                Text("Avatar sélectionné :", style = MaterialTheme.typography.bodyMedium)
                Image(
                    painter = rememberAsyncImagePainter("https://vps.vautard.fr/${it.image_path}"),
                    contentDescription = "Avatar sélectionné",
                    modifier = Modifier
                        .size(120.dp)
                        .border(2.dp, Color.Green, RoundedCornerShape(12.dp))
                        .align(Alignment.CenterHorizontally)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        val canCreate = name.isNotBlank() && selectedAvatarId != null && !ui.isLoading

        // Bouton de création du barbare
        Button(
            onClick = {
                Log.d(TAG, "CRÉATION DU BARBARE: $name avec avatar $selectedAvatarId")
                vm.createBarbarian(name, selectedAvatarId!!, token, onCreated)
            },
            enabled = canCreate,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (ui.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("CRÉATION EN COURS...")
            } else {
                Text("CRÉER LE BARBARE")
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bouton pour revenir à l'écran précédent
        Button(
            onClick = {
                Log.d(TAG, "RETOUR À L'ÉCRAN PRÉCÉDENT")
                onBack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("RETOUR")
        }
    }
}
