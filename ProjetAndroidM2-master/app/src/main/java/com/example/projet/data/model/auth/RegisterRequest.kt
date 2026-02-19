package com.example.projet.data.model.auth

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(val username: String, val password: String)