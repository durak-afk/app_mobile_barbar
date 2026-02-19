package com.example.projet.data.model.barbarian

import kotlinx.serialization.Serializable

@Serializable
data class Avatar(
    val id: Int,
    val image_path: String
)