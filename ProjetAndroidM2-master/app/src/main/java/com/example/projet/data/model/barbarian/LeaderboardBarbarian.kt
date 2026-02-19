package com.example.projet.data.model.barbarian

import kotlinx.serialization.Serializable


@Serializable
data class LeaderboardBarbarian(
    val id: Int,
    val name: String,
    val avatar_id: Int? = null,
    val love: Int,
    val exp: Int
)