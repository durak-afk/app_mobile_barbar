package com.example.projet.data.model.barbarian

import kotlinx.serialization.Serializable

@Serializable
data class SpendPointsRequest(
    val attack: Int,
    val defense: Int,
    val accuracy: Int,
    val evasion: Int
)