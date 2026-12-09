package com.example.ucp2pam.uicontroller.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam.repositori.AplikasiTernak

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak)

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(aplikasiTernak().container.repositoryDataTernak) }
        initializer { HomeViewModel(aplikasiTernak().container.repositoryDataTernak, aplikasiTernak().container.sessionManager) }
        initializer { EntryViewModel(aplikasiTernak().container.repositoryDataTernak) }
        initializer { DetailViewModel(this.createSavedStateHandle(), aplikasiTernak().container.repositoryDataTernak) }
        initializer { EditViewModel(this.createSavedStateHandle(), aplikasiTernak().container.repositoryDataTernak) }
    }
}
