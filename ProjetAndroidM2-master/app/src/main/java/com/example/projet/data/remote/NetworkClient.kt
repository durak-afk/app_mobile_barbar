package com.example.projet.data.remote

import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Fournit une instance unique du client HTTP.
 *
 * Centralise la configuration réseau (timeouts, client partagé).
 */
object NetworkClient {

    /**
     * Client OkHttp utilisé pour toutes les requêtes réseau.
     *
     * - Instance unique (lazy)
     * - Timeouts configurés via ApiConfig
     */
    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }
}
