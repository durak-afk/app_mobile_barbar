package com.example.projet.data.remote



/**
 * Configuration globale de l’API.
 *
 * Contient les constantes utilisées pour les appels réseau.
 */
object ApiConfig {
    const val BASE_URL = "https://vps.vautard.fr/barbarians/ws/"
    const val TIMEOUT_SECONDS = 30L // Evite qu'une requéte reste bloqué trop longtemp
}