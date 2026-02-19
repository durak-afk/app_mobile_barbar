package com.example.projet.data.remote

import android.util.Log
import com.example.projet.data.model.fight.CooldownError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Classe de base pour tous les repositories réseau.
 *
 * Centralise :
 * - les appels HTTP (OkHttp)
 * - la sérialisation / désérialisation JSON
 * - la gestion des erreurs API et réseau
 */
abstract class BaseRepository {

    /** Client HTTP partagé */
    protected val client = NetworkClient.client

    /** Configuration JSON (ignore les champs inconnus de l’API) */
    protected val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = false
    }

    /** URL de base de l’API */
    protected val baseUrl = ApiConfig.BASE_URL

    /** Tag utilisé pour les logs (défini dans les classes filles) */
    protected abstract val TAG: String

    /**
     * Exécute une requête HTTP générique.
     *
     * @param endpoint chemin relatif de l’API
     * @param method méthode HTTP (GET, POST, PUT, DELETE)
     * @param body corps de la requête (JSON)
     * @param token token JWT optionnel
     * @param additionalHeaders headers HTTP supplémentaires
     *
     * @return ApiResult contenant soit les données, soit une erreur
     */
    protected suspend inline fun <reified T> executeRequest(
        endpoint: String,
        method: String = "GET",
        body: RequestBody? = null,
        token: String? = null,
        additionalHeaders: Map<String, String> = emptyMap()
    ): ApiResult<T> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl$endpoint"
            Log.d(TAG, "→ $method $url")

            val requestBuilder = Request.Builder()
                .url(url)
                .addHeader("Accept", "application/json")

            /** Ajout du token d’authentification si présent */
            token?.let { requestBuilder.addHeader("Authorization", "Bearer $it") }

            /** Ajout des headers personnalisés */
            additionalHeaders.forEach { (key, value) ->
                requestBuilder.addHeader(key, value)
            }

            /** Configuration de la méthode HTTP */
            when (method.uppercase()) {
                "GET" -> requestBuilder.get()
                "POST" -> requestBuilder.post(body ?: "{}".toRequestBody("application/json".toMediaType()))
                "PUT" -> requestBuilder.put(body ?: "{}".toRequestBody("application/json".toMediaType()))
                "DELETE" -> requestBuilder.delete(body)
            }

            val request = requestBuilder.build()

            client.newCall(request).execute().use { response ->
                val responseBody = response.body?.string()
                Log.d(TAG, "← ${response.code} ${response.message}")

                return@withContext when (response.code) {
                    /** Succès */
                    200 -> {
                        if (responseBody.isNullOrEmpty()) {
                            @Suppress("UNCHECKED_CAST")
                            ApiResult.Success(Unit as T)
                        } else {
                            try {
                                ApiResult.Success(json.decodeFromString(responseBody))
                            } catch (e: Exception) {
                                Log.e(TAG, "Erreur de parsing", e)
                                ApiResult.Error(ApiException.Parsing(e.message ?: "Erreur de parsing"))
                            }
                        }
                    }

                    /** Erreurs API */
                    400 -> ApiResult.Error(ApiException.BadRequest(responseBody ?: "Requête invalide"))
                    401 -> ApiResult.Error(ApiException.Unauthorized())
                    403 -> ApiResult.Error(ApiException.Unauthorized("Accès refusé"))
                    404 -> ApiResult.Error(ApiException.NotFound())

                    /** Trop de requêtes (cooldown) */
                    429 -> {
                        try {
                            val cooldown = json.decodeFromString<CooldownError>(responseBody ?: "")
                            ApiResult.Error(ApiException.Cooldown(cooldown.seconds_remaining))
                        } catch (e: Exception) {
                            ApiResult.Error(ApiException.Server(429, "Trop de requêtes"))
                        }
                    }

                    /** Autres erreurs serveur */
                    else -> ApiResult.Error(ApiException.Server(response.code, "Erreur serveur"))
                }
            }
        } catch (e: SocketTimeoutException) {
            ApiResult.Error(ApiException.Timeout("Délai d'attente dépassé"))
        } catch (e: UnknownHostException) {
            ApiResult.Error(ApiException.Network("Erreur de connexion réseau"))
        } catch (e: Exception) {
            ApiResult.Error(ApiException.Network("Erreur inattendue: ${e.message}"))
        }
    }

    /**
     * Convertit un objet sérialisable en RequestBody JSON.
     *
     * @return RequestBody prêt à être envoyé dans une requête POST / PUT
     */
    protected inline fun <reified T> T.toJsonRequestBody(): RequestBody {
        val jsonString = json.encodeToString(kotlinx.serialization.serializer(), this)
        return jsonString.toRequestBody("application/json".toMediaType())
    }
}
