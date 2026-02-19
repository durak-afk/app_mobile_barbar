package com.example.projet.ui.barbar

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.ProjetApplication
import com.example.projet.data.model.barbarian.Avatar
import com.example.projet.data.model.barbarian.Barbarian
import com.example.projet.data.model.fight.FightResult
import com.example.projet.data.remote.ApiResult
import com.example.projet.data.remote.BarbarianRepository
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel pour la gestion des barbares et des combats.
 *
 * Gère l'état de l'UI pour :
 * - le barbare de l'utilisateur
 * - la liste des avatars
 * - la dépense de points de compétence
 * - les combats et l'historique
 *
 * Communique avec [BarbarianRepository] pour effectuer les appels réseau.
 */
class BarbarianViewModel(
    val repo: BarbarianRepository = BarbarianRepository()
) : ViewModel() {

    companion object { private const val TAG = "BarbarianViewModel" }

    /**
     * État de l'UI.
     *
     * Contient le barbare, les avatars, les indicateurs de chargement,
     * la dépense de points et les erreurs éventuelles.
     */
    data class UiState(
        val barbarian: Barbarian? = null,
        val avatars: List<Avatar> = emptyList(),
        val isLoadingBarbarian: Boolean = false,
        val isLoadingAvatars: Boolean = false,
        val isSpendingPoints: Boolean = false,
        val error: String? = null
    ) {
        val isLoading: Boolean
            get() = isLoadingBarbarian || isLoadingAvatars || isSpendingPoints
    }

    private val _ui = MutableStateFlow(UiState())
    val ui = _ui.asStateFlow()

    // --------------------------------------------------------
    //  GET MY BARBARIAN
    // --------------------------------------------------------

    /**
     * Récupère le barbare de l'utilisateur connecté.
     *
     * @param token token d'authentification
     */
    fun fetchMyBarbarian(token: String) = viewModelScope.launch {
        _ui.update { it.copy(isLoadingBarbarian = true, error = null) }

        when (val res = repo.getMyBarbarian(token)) {
            is ApiResult.Success -> _ui.update {
                it.copy(barbarian = res.data, isLoadingBarbarian = false)
            }
            is ApiResult.Error -> _ui.update {
                it.copy(isLoadingBarbarian = false, error = res.exception.message)
            }
        }
    }

    /**
     * Récupère un barbare par son identifiant et le stocke dans les SharedPreferences.
     *
     * @param id identifiant du barbare
     * @param token token d'authentification
     */
    fun getBarbarianById(id : Int, token: String) = GlobalScope.launch {
        val p = ProjetApplication.instance.appContext!!.getSharedPreferences("barbar",Context.MODE_PRIVATE)
        val edit = p.edit()
        when (val res = repo.getBarbarianById(id,token)) {
            is ApiResult.Success ->  {
                edit.putString(id.toString(), res.data.toString())
                edit.apply()
            }
            is ApiResult.Error ->  {
                edit.putString(id.toString(),"no data")
                edit.apply()
            }
        }
    }

    // --------------------------------------------------------
    //  CREATE BARBARIAN
    // --------------------------------------------------------

    /**
     * Crée un nouveau barbare.
     *
     * @param name nom du barbare
     * @param avatarId identifiant de l'avatar
     * @param token token d'authentification
     * @param onSuccess callback exécuté en cas de succès
     */
    fun createBarbarian(name: String, avatarId: Int, token: String, onSuccess: () -> Unit)
            = viewModelScope.launch {

        _ui.update { it.copy(isLoadingBarbarian = true, error = null) }

        when (val res = repo.createBarbarian(name, avatarId, token)) {
            is ApiResult.Success -> {
                _ui.update { it.copy(isLoadingBarbarian = false) }
                onSuccess()
            }
            is ApiResult.Error -> {
                _ui.update { it.copy(isLoadingBarbarian = false, error = res.exception.message) }
            }
        }
    }

    // --------------------------------------------------------
    //  GET AVATARS
    // --------------------------------------------------------

    /**
     * Récupère la liste des avatars disponibles.
     *
     * @param token token d'authentification
     */
    fun fetchAvatars(token: String) = viewModelScope.launch {
        _ui.update { it.copy(isLoadingAvatars = true, error = null) }

        when (val res = repo.getAvatars(token)) {
            is ApiResult.Success -> _ui.update {
                it.copy(avatars = res.data, isLoadingAvatars = false)
            }
            is ApiResult.Error -> _ui.update {
                it.copy(isLoadingAvatars = false, error = res.exception.message)
            }
        }
    }

    // --------------------------------------------------------
    //  SPEND SKILL POINTS
    // --------------------------------------------------------

    /**
     * Dépense les points de compétence du barbare.
     *
     * @param token token d'authentification
     * @param attack points en attaque
     * @param defense points en défense
     * @param accuracy points en précision
     * @param evasion points en esquive
     * @param onSuccess callback exécuté en cas de succès
     * @param onError callback exécuté en cas d'erreur
     */
    fun spendSkillPoints(
        token: String,
        attack: Int,
        defense: Int,
        accuracy: Int,
        evasion: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {

        _ui.update { it.copy(isSpendingPoints = true, error = null) }

        when (val res = repo.spendSkillPoints(token, attack, defense, accuracy, evasion)) {
            is ApiResult.Success -> {
                _ui.update { it.copy(isSpendingPoints = false) }
                fetchMyBarbarian(token)
                onSuccess()
            }
            is ApiResult.Error -> {
                val msg = res.exception.message ?: "Erreur"
                _ui.update { it.copy(isSpendingPoints = false, error = msg) }
                onError(msg)
            }
        }
    }

    // --------------------------------------------------------
    //  FIGHT
    // --------------------------------------------------------

    /**
     * Lance un combat contre un adversaire aléatoire.
     *
     * Met à jour le barbare et les compteurs de combat dans l'application.
     *
     * @param token token d'authentification
     * @param onResult callback avec le résultat du combat
     * @param onError callback exécuté en cas d'erreur
     */
    fun fight(
        token: String,
        onResult: (FightResult) -> Unit,
        onError: (String) -> Unit
    ) = viewModelScope.launch {

        when (val res = repo.fightRandomOpponent(token)) {
            is ApiResult.Success -> {
                fetchMyBarbarian(token)
                onResult(res.data)

                // Mise à jour des compteurs de combat
                var counter =  ProjetApplication.instance.fightCounterComp!!
                counter +=1
                ProjetApplication.instance.fightCounterComp = counter

                var counter2 =  ProjetApplication.instance.fightCounter!!
                counter2 +=1
                ProjetApplication.instance.fightCounter = counter2
            }
            is ApiResult.Error -> onError(res.exception.message ?: "Erreur combat")
        }
    }

    /**
     * Récupère tous les combats de l'utilisateur et met à jour les compteurs globaux.
     *
     * @param token token d'authentification
     */
    fun getAllFight(token: String) = GlobalScope.launch {
        when (val res = repo.getMyFights(token)) {
            is ApiResult.Success ->  {
                ProjetApplication.instance.fightCounter = res.data.size
                Log.d("FightCount","global : ${ProjetApplication.instance.fightCounter} ${ProjetApplication.instance.fightCounterComp}")
                if (ProjetApplication.instance.fightCounterComp==null){
                    ProjetApplication.instance.fightCounterComp = ProjetApplication.instance.fightCounter
                }
            }
            is ApiResult.Error ->  {
                Log.d("ERROR",res.exception.message ?: "Erreur historique combat")
            }
        }
    }

}
