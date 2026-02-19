package com.example.projet.data.model.barbarian


import kotlinx.serialization.Serializable

@Serializable
data class Barbarian(
    val id: Int,
    val name: String,
    val avatar_id: Int,
    val love: Int,
    val exp: Int,
    val skill_points: Int,
    val attack: Int,
    val defense: Int,
    val accuracy: Int,
    val evasion: Int,
    val hp_max: Int,
    val created_at: String,
    val last_fight_at: String? = null // nullable pour gérer le null
)
