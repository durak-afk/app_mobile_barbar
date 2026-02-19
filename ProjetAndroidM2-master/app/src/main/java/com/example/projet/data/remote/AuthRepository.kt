package com.example.projet.data.remote

import com.example.projet.data.model.auth.LoginRequest
import com.example.projet.data.model.auth.LoginResponse
import com.example.projet.data.model.auth.RegisterRequest

/**
 * Repository responsable de l’authentification.
 *
 * Gère :
 * - l’inscription des utilisateurs
 * - la connexion et la récupération du token
 */
class AuthRepository : BaseRepository() {

    /** Tag utilisé pour les logs */
    override val TAG = "AuthRepository"

    /**
     * Inscrit un nouvel utilisateur.
     *
     * @param username nom d’utilisateur
     * @param password mot de passe
     */
    suspend fun register(
        username: String,
        password: String
    ): ApiResult<Unit> {
        val request = RegisterRequest(username, password)
        return executeRequest(
            endpoint = "/register.php",
            method = "POST",
            body = request.toJsonRequestBody()
        )
    }

    /**
     * Connecte un utilisateur existant.
     *
     * @param username nom d’utilisateur
     * @param password mot de passe
     *
     * @return LoginResponse contenant le token d’authentification
     */
    suspend fun login(
        username: String,
        password: String
    ): ApiResult<LoginResponse> {
        val request = LoginRequest(username, password)
        return executeRequest(
            endpoint = "/login.php",
            method = "POST",
            body = request.toJsonRequestBody()
        )
    }
}
