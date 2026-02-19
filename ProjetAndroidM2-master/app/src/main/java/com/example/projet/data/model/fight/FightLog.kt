package com.example.projet.data.model.fight

import kotlinx.serialization.Serializable

@Serializable
data class FightLog(
    val attacker_id: Int,
    val defender_id: Int,
    val winner_id: Int,
    val rounds: List<FightRound>
)