package com.example.projet.data.model.fight

import kotlinx.serialization.Serializable

@Serializable
data class MyFight(
    val id: Int,
    val attacker_id: Int,
    val defender_id: Int,
    val winner_id: Int,
    val created_at: String,
    val exp_attacker: Int,
    val exp_defender: Int,
    val log: FightLog
)