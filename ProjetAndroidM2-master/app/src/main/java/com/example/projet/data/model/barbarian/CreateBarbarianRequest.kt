package com.example.projet.data.model.barbarian

import kotlinx.serialization.Serializable

@Serializable
data class CreateBarbarianRequest(
    val name: String,
    val avatar_id: Int
)