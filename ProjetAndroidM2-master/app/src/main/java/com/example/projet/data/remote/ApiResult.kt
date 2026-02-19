package com.example.projet.data.remote

/**
 * Représente le résultat d’un appel API.
 *
 * Utilisé pour encapsuler soit une réponse valide,
 * soit une erreur métier ou réseau.
 */
sealed class ApiResult<out T> {

    /**
     * Succès de l’appel API.
     *
     * @param data données retournées par l’API
     */
    data class Success<T>(val data: T) : ApiResult<T>()

    /**
     * Échec de l’appel API.
     *
     * @param exception détail de l’erreur rencontrée
     */
    data class Error(val exception: ApiException) : ApiResult<Nothing>()
}
