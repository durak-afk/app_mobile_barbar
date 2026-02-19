package com.example.projet.data.model.fight

import kotlinx.serialization.Serializable

@Serializable
data class FightRound(
    val round: Int,
    val actor: Int,
    val target: Int,
    val hit: Boolean,
    val damage: Int,
    val hp_target_after: Int
)