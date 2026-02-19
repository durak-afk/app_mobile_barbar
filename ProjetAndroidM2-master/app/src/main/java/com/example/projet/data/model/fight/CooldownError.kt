package com.example.projet.data.model.fight

import kotlinx.serialization.Serializable

@Serializable
data class CooldownError(
    val error: String,
    val seconds_remaining: Int
)