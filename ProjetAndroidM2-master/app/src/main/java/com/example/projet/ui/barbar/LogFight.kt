package com.example.projet.ui.barbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.projet.data.model.fight.FightRound

@Composable
fun LogFight(round: FightRound, attackerid: Int) {
    Spacer(Modifier.height(6.dp))

    // Couleurs de fond selon acteur
    val baseColor = if (round.actor == attackerid) Color(0xFFFFA07A) else Color(0xFF87CEFA)

    // Dégradé selon hit ou miss
    val gradient = if (round.hit) {
        Brush.horizontalGradient(
            colors = listOf(baseColor.copy(alpha = 0.7f), baseColor)
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color.LightGray, Color.Gray)
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .fillMaxWidth()
            .background(brush = gradient, shape = RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                "Round ${round.round}",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
                color = Color.Black
            )

            Spacer(Modifier.height(4.dp))

            Text(
                if (round.hit) "Le coup inflige ${round.damage}, HP après le coup : ${round.hp_target_after}"
                else "Cible manquée, vie actuelle : ${round.hp_target_after}",
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )
        }
    }
}
