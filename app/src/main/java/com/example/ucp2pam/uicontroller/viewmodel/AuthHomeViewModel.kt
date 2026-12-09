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
