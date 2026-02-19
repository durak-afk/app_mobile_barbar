package com.example.projet.ui.barbar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projet.data.model.barbarian.Barbarian

/**
 * Écran permettant à l'utilisateur de dépenser les points de compétence
 * de son barbare pour augmenter ses statistiques : attaque, défense,
 * précision et esquive.
 *
 * Les points restants sont mis à jour dynamiquement et l'utilisateur
 * peut augmenter ou diminuer chaque statistique avant de valider.
 *
 * @param barbarian Le barbare dont les points de compétence seront dépensés
 * @param onSpend Callback appelé lors de la validation des points dépensés,
 *                retourne les valeurs à ajouter pour chaque statistique
 * @param onBack Callback appelé pour revenir à l'écran précédent
 */
@Composable
fun SpendSkillPointsScreen(
    barbarian: Barbarian,
    onSpend: (attack: Int, defense: Int, accuracy: Int, evasion: Int) -> Unit,
    onBack: () -> Unit
) {
    var attackPlus by remember { mutableIntStateOf(0) }
    var defensePlus by remember { mutableIntStateOf(0) }
    var accuracyPlus by remember { mutableIntStateOf(0) }
    var evasionPlus by remember { mutableIntStateOf(0) }

    var remaining by remember { mutableIntStateOf(barbarian.skill_points) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Text("POINTS À DÉPENSER : $remaining", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        @Composable
        fun statRow(label: String, base: Int, plus: Int, onChange: (Int) -> Unit) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("$label : ${base + plus}", modifier = Modifier.weight(1f))

                Button(onClick = {
                    if (remaining > 0) {
                        onChange(1)
                        remaining--
                    }
                }) { Text("+") }

                Button(onClick = {
                    if (plus > 0) {
                        onChange(-1)
                        remaining++
                    }
                }) { Text("-") }
            }
            Spacer(Modifier.height(8.dp))
        }

        statRow("ATTAQUE", barbarian.attack, attackPlus) { attackPlus += it }
        statRow("DÉFENSE", barbarian.defense, defensePlus) { defensePlus += it }
        statRow("PRÉCISION", barbarian.accuracy, accuracyPlus) { accuracyPlus += it }
        statRow("ESQUIVE", barbarian.evasion, evasionPlus) { evasionPlus += it }

        Spacer(Modifier.height(16.dp))

        Row {
            Button(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("RETOUR")
            }
            Spacer(Modifier.width(8.dp))

            Button(
                onClick = {
                    onSpend(attackPlus, defensePlus, accuracyPlus, evasionPlus)
                },
                enabled = (attackPlus + defensePlus + accuracyPlus + evasionPlus) > 0,
                modifier = Modifier.weight(1f)
            ) {
                Text("VALIDER")
            }
        }
    }
}
