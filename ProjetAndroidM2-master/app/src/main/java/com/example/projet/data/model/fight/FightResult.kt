package com.example.projet.data.model.fight

import com.example.projet.data.model.barbarian.Barbarian
import kotlinx.serialization.Serializable

@Serializable
data class FightResult(
    val opponent: Barbarian,
    val winner_id: Int,
    val exp_gain: Int,
    val log: FightLog
)