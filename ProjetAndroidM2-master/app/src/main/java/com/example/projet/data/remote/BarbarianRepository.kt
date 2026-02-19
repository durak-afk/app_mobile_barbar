package com.example.projet.data.remote

import com.example.projet.data.model.barbarian.Avatar
import com.example.projet.data.model.barbarian.Barbarian
import com.example.projet.data.model.barbarian.CreateBarbarianRequest
import com.example.projet.data.model.barbarian.LeaderboardBarbarian
import com.example.projet.data.model.barbarian.SpendPointsRequest
import com.example.projet.data.model.fight.FightResult
import com.example.projet.data.model.fight.MyFight
import kotlinx.serialization.encodeToString
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Repository responsable des opérations liées aux barbares.
 *
 * Gère :
 * - la création du barbare
 * - la récupération des données (profil, avatars, combats)
 * - les actions de jeu (combat, points de compétence)
 */
class BarbarianRepository : BaseRepository() {

    /** Tag utilisé pour les logs */
    override val TAG = "BarbarianRepository"

    /**
     * Crée ou réinitialise un barbare.
     *
     * @param name nom du barbare
     * @param avatarId identifiant de l’avatar
     * @param token token d’authentification
     */
    suspend fun createBarbarian(
        name: String,
        avatarId: Int,
        token: String
    ): ApiResult<Unit> {
        val body = CreateBarbarianRequest(name, avatarId)
        return executeRequest(
            endpoint = "/create_or_reset_barbarian.php",
            method = "POST",
            body = json.encodeToString(body)
                .toRequestBody("application/json".toMediaType()),
            token = token
        )
    }

    /**
     * Récupère le barbare de l’utilisateur connecté.
     *
     * @param token token d’authentification
     */
    suspend fun getMyBarbarian(token: String): ApiResult<Barbarian> =
        executeRequest(
            endpoint = "/get_my_barbarian.php",
            token = token
        )

    /**
     * Récupère un barbare par son identifiant.
     *
     * @param id identifiant du barbare
     * @param token token d’authentification
     */
    suspend fun getBarbarianById(
        id: Int,
        token: String
    ): ApiResult<Barbarian> =
        executeRequest(
            endpoint = "/get_barbarian.php?id=$id",
            token = token
        )

    /**
     * Récupère la liste des avatars disponibles.
     *
     * @param token token d’authentification
     */
    suspend fun getAvatars(token: String): ApiResult<List<Avatar>> =
        executeRequest(
            endpoint = "/avatars.php",
            token = token
        )

    /**
     * Dépense les points de compétence du barbare.
     *
     * @param token token d’authentification
     * @param attack points en attaque
     * @param defense points en défense
     * @param accuracy points en précision
     * @param evasion points en esquive
     */
    suspend fun spendSkillPoints(
        token: String,
        attack: Int,
        defense: Int,
        accuracy: Int,
        evasion: Int
    ): ApiResult<Unit> {
        val body = SpendPointsRequest(attack, defense, accuracy, evasion)
        return executeRequest(
            endpoint = "/spend_skill_points.php",
            method = "POST",
            body = json.encodeToString(body)
                .toRequestBody("application/json".toMediaType()),
            token = token
        )
    }

    /**
     * Lance un combat contre un adversaire aléatoire.
     *
     * @param token token d’authentification
     */
    suspend fun fightRandomOpponent(token: String): ApiResult<FightResult> =
        executeRequest(
            endpoint = "/fight.php",
            method = "POST",
            token = token
        )

    /**
     * Récupère l’historique des combats de l’utilisateur.
     *
     * @param token token d’authentification
     */
    suspend fun getMyFights(token: String): ApiResult<List<MyFight>> =
        executeRequest(
            endpoint = "/my_fights.php",
            token = token
        )

    /**
     * Récupère un combat par son identifiant.
     *
     * @param token token d’authentification
     * @param fightId identifiant du combat
     */
    suspend fun getFightById(
        token: String,
        fightId: Int
    ): ApiResult<MyFight> =
        executeRequest(
            endpoint = "/get_fight.php?id=$fightId",
            token = token
        )

    /**
     * Récupère le classement global des barbares.
     *
     * @param token token d’authentification
     */
    suspend fun getLeaderboard(token: String): ApiResult<List<LeaderboardBarbarian>> =
        executeRequest(
            endpoint = "/leaderboard.php",
            token = token
        )
}
