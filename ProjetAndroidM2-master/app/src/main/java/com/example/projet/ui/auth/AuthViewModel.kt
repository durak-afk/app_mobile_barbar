package com.example.projet.ui.auth

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projet.data.remote.ApiResult
import com.example.projet.data.remote.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel pour la gestion de l'authentification.
 *
 * Gère l'état de l'UI pour l'inscription, la connexion et la déconnexion.
 * Utilise [AuthRepository] pour effectuer les appels réseau.
 */
class AuthViewModel(
    private val repo: AuthRepository = AuthRepository()
) : ViewModel() {

    companion object {
        private const val TAG = "AuthViewModel"
    }

    /**
     * État de l'UI.
     *
     * Contient le nom d'utilisateur, le mot de passe, le token,
     * les erreurs éventuelles et le statut de chargement.
     */
    data class UiState(
        val username: String = "",
        val password: String = "",
        val token: String? = null,
        val error: String? = null,
        val isLoading: Boolean = false
    )

    private val _ui = MutableStateFlow(UiState())
    val ui = _ui.asStateFlow()

    /**
     * Met à jour le nom d'utilisateur dans l'état de l'UI.
     * Réinitialise également tout message d'erreur précédent.
     *
     * @param u Le nouveau nom d'utilisateur saisi par l'utilisateur
     */
    fun updateUser(u: String) {
        Log.d(TAG, "updateUser: '$u' (length: ${u.length})")
        _ui.update {
            it.copy(username = u, error = null)
        }
    }

    /**
     * Met à jour le mot de passe dans l'état de l'UI.
     * Efface également tout message d'erreur précédent.
     *
     * @param p Le nouveau mot de passe saisi par l'utilisateur
     */
    fun updatePass(p: String) {
        Log.d(TAG, "updatePass: ${p.length} chars")
        _ui.update {
            it.copy(password = p, error = null)
        }
    }

    /**
     * Inscrit un nouvel utilisateur.
     *
     * Vérifie que le nom d'utilisateur et le mot de passe ne sont pas vides.
     * Met à jour l'état de l'UI avec le résultat de l'inscription.
     *
     * @param onSuccess callback exécuté en cas de succès
     */
    fun register(onSuccess: () -> Unit) = viewModelScope.launch {
        if (_ui.value.username.isBlank()) {
            _ui.update { it.copy(error = "Le nom d'utilisateur est requis") }
            return@launch
        }

        if (_ui.value.password.isBlank()) {
            _ui.update { it.copy(error = "Le mot de passe est requis") }
            return@launch
        }

        _ui.update { it.copy(isLoading = true, error = null) }

        when (val result = repo.register(_ui.value.username, _ui.value.password)) {
            is ApiResult.Success -> {
                Log.d(TAG, "Inscription réussie")
                _ui.update { it.copy(isLoading = false, error = null) }
                onSuccess()
            }
            is ApiResult.Error -> {
                Log.e(TAG, "Erreur inscription: ${result.exception.message}")
                _ui.update {
                    it.copy(
                        isLoading = false,
                        error = result.exception.message ?: "Erreur lors de l'inscription"
                    )
                }
            }
        }
    }

    /**
     * Connecte un utilisateur existant.
     *
     * Vérifie que le nom d'utilisateur et le mot de passe ne sont pas vides.
     * Met à jour l'état de l'UI avec le token ou l'erreur.
     *
     * @param onSuccess callback exécuté en cas de succès
     */
    fun login(onSuccess: () -> Unit) = viewModelScope.launch {
        if (_ui.value.username.isBlank()) {
            _ui.update { it.copy(error = "Le nom d'utilisateur est requis") }
            return@launch
        }

        if (_ui.value.password.isBlank()) {
            _ui.update { it.copy(error = "Le mot de passe est requis") }
            return@launch
        }

        _ui.update { it.copy(isLoading = true, error = null) }

        when (val result = repo.login(_ui.value.username, _ui.value.password)) {
            is ApiResult.Success -> {
                Log.d(TAG, "Connexion réussie, token reçu")
                _ui.update {
                    it.copy(
                        token = result.data.token,
                        isLoading = false,
                        error = null
                    )
                }
                onSuccess()
            }
            is ApiResult.Error -> {
                Log.e(TAG, "Erreur connexion: ${result.exception.message}")
                _ui.update {
                    it.copy(
                        isLoading = false,
                        error = result.exception.message ?: "Erreur lors de la connexion"
                    )
                }
            }
        }
    }

    /**
     * Déconnecte l'utilisateur.
     *
     * Réinitialise l'état de l'UI (nom d'utilisateur, mot de passe, token, erreur).
     */
    fun logout() {
        _ui.update { it.copy(username = "", password = "", token = null, error = null) }
    }
}
