package com.example.projet.data.remote

/**
 * Représente les différentes erreurs possibles lors d’un appel API.
 *
 * Centralise les erreurs réseau, HTTP et de parsing
 * pour un traitement uniforme dans l’application.
 */
sealed class ApiException(message: String) : Exception(message) {

    /**
     * Erreur réseau (pas de connexion, DNS, etc.).
     */
    data class Network(
        override val message: String
    ) : ApiException(message)

    /**
     * Délai d’attente dépassé lors de l’appel réseau.
     */
    data class Timeout(
        override val message: String
    ) : ApiException(message)

    /**
     * Accès non autorisé (401 / 403).
     */
    data class Unauthorized(
        override val message: String = "Non autorisé"
    ) : ApiException(message)

    /**
     * Ressource introuvable (404).
     */
    data class NotFound(
        override val message: String = "Ressource introuvable"
    ) : ApiException(message)

    /**
     * Requête invalide (400).
     */
    data class BadRequest(
        override val message: String
    ) : ApiException(message)

    /**
     * Cooldown actif avant une nouvelle action.
     *
     * @param secondsRemaining temps restant avant réessai
     */
    data class Cooldown(
        val secondsRemaining: Int
    ) : ApiException("Cooldown actif: $secondsRemaining secondes")

    /**
     * Erreur serveur (5xx ou autre code HTTP).
     *
     * @param code code HTTP retourné
     * @param message message d’erreur
     */
    data class Server(
        val code: Int,
        override val message: String
    ) : ApiException(message)

    /**
     * Erreur de parsing JSON.
     */
    data class Parsing(
        override val message: String
    ) : ApiException(message)
}
