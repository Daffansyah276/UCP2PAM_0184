package com.example.ucp2pam.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.repositori.RepositoryDataTernak
import com.example.ucp2pam.repositori.SessionManager
import kotlinx.coroutines.launch

data class StatusUiAuth(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class AuthViewModel(
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {
    var uiStateAuth by mutableStateOf(StatusUiAuth())
        private set

    fun updateUiState(baru: StatusUiAuth) {
        uiStateAuth = baru.copy(errorMessage = null)
    }

    fun login() {
        if (uiStateAuth.email.isBlank() || uiStateAuth.password.length < 8) {
            uiStateAuth = uiStateAuth.copy(errorMessage = "INVALID_INPUT")
            return
        }
        viewModelScope.launch {
            uiStateAuth = uiStateAuth.copy(isLoading = true, errorMessage = null)
            try {
                val (ok, msg) = repositoryDataTernak.login(uiStateAuth.email.trim(), uiStateAuth.password)
                uiStateAuth = if (ok) uiStateAuth.copy(isLoading = false, isSuccess = true)
                else uiStateAuth.copy(isLoading = false, errorMessage = msg)
            } catch (e: Exception) {
                uiStateAuth = uiStateAuth.copy(isLoading = false, errorMessage = e.localizedMessage)
            }
        }
    }

    fun register() {
        if (uiStateAuth.username.length < 3 || uiStateAuth.email.isBlank() || uiStateAuth.password.length < 8) {
            uiStateAuth = uiStateAuth.copy(errorMessage = "INVALID_INPUT")
            return
        }
        viewModelScope.launch {
            uiStateAuth = uiStateAuth.copy(isLoading = true, errorMessage = null)
            try {
                val (ok, msg) = repositoryDataTernak.register(
                    uiStateAuth.username.trim(), uiStateAuth.email.trim(), uiStateAuth.password
                )
                uiStateAuth = if (ok) uiStateAuth.copy(isLoading = false, isSuccess = true)
                else uiStateAuth.copy(isLoading = false, errorMessage = msg)
            } catch (e: Exception) {
                uiStateAuth = uiStateAuth.copy(isLoading = false, errorMessage = e.localizedMessage)
            }
        }
    }
}

sealed interface StatusUiHewan {
    data class Success(val hewan: List<DataHewan> = listOf()) : StatusUiHewan
    object Error : StatusUiHewan
    object Loading : StatusUiHewan
}

class HomeViewModel(
    private val repositoryDataTernak: RepositoryDataTernak,
    private val sessionManager: SessionManager
) : ViewModel() {
    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    val username: String get() = sessionManager.getUsername()

    init { loadHewan() }

    fun updateSearch(query: String) {
        searchQuery = query
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            listHewan = StatusUiHewan.Loading
            listHewan = try {
                StatusUiHewan.Success(repositoryDataTernak.getDataHewan(searchQuery.ifBlank { null }))
            } catch (_: Exception) {
                StatusUiHewan.Error
            }
        }
    }

    fun logout() = sessionManager.clearSession()
}
