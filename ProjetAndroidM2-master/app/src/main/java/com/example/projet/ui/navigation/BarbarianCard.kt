package com.example.projet.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projet.data.model.barbarian.Barbarian

/**
 * Composant affichant les informations d'un barbare.
 *
 * Affiche le nom, l'amour, l'expérience, les points de compétence,
 * ainsi que les statistiques de combat : attaque, défense, précision,
 * esquive et points de vie maximum.
 *
 * @param barbarian instance de [Barbarian] dont les informations sont affichées
 */
@Composable
fun BarbarianItem(barbarian: Barbarian) {
    Column(
        modifier = Modifier
            .padding(8.dp),
    ) {
        Text("NOM : ${barbarian.name}", style = MaterialTheme.typography.bodyLarge)
        Text("AMOUR : ${barbarian.love}")
        Text("XP : ${barbarian.exp}")
        Text("POINTS : ${barbarian.skill_points}")
        Text("ATTAQUE : ${barbarian.attack}")
        Text("DÉFENSE : ${barbarian.defense}")
        Text("PRÉCISION : ${barbarian.accuracy}")
        Text("ESQUIVE : ${barbarian.evasion}")
        Text("HP MAX : ${barbarian.hp_max}")
    }
}
