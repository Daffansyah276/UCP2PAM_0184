package com.example.ucp2pam.uicontroller.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.repositori.RepositoryDataTernak
import com.example.ucp2pam.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

data class UIStateHewan(
    val detailsHewan: DetailsHewan = DetailsHewan(),
    val isEntryValid: Boolean = false
)

data class DetailsHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

fun DetailsHewan.toDataHewan(): DataHewan = DataHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir,
    harga = harga.toIntOrNull() ?: 0,
    status = status.ifBlank { "tersedia" }
)

fun DataHewan.toDetailsHewan(): DetailsHewan = DetailsHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir,
    harga = harga.toString(),
    status = status
)

fun DataHewan.toUiStateHewan(isEntryValid: Boolean = false): UIStateHewan = UIStateHewan(
    detailsHewan = this.toDetailsHewan(),
    isEntryValid = isEntryValid
)

class EntryViewModel(private val repositoryDataTernak: RepositoryDataTernak) : ViewModel() {
    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    private fun validasiInput(uiState: DetailsHewan = uiStateHewan.detailsHewan): Boolean {
        return uiState.nama.isNotBlank() && uiState.jenis.isNotBlank() &&
                uiState.tanggalLahir.isNotBlank() && (uiState.harga.toIntOrNull() ?: 0) > 0
    }

    fun updateUiState(detailsHewan: DetailsHewan) {
        uiStateHewan = UIStateHewan(detailsHewan = detailsHewan, isEntryValid = validasiInput(detailsHewan))
    }

    suspend fun addHewan(): Boolean {
        return if (validasiInput()) {
            try { repositoryDataTernak.postDataHewan(uiStateHewan.detailsHewan.toDataHewan()) } catch (_: Exception) { false }
        } else false
    }
}

sealed interface StatusUIDetail {
    data class Success(val satuHewan: DataHewan) : StatusUIDetail
    object Error : StatusUIDetail
    object Loading : StatusUIDetail
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {
    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    var statusUIDetail: StatusUIDetail by mutableStateOf(StatusUIDetail.Loading)
        private set

    init { getSatuHewan() }

    fun getSatuHewan() {
        viewModelScope.launch {
            statusUIDetail = StatusUIDetail.Loading
            statusUIDetail = try {
                StatusUIDetail.Success(repositoryDataTernak.getSatuHewan(idHewan))
            } catch (_: Exception) {
                StatusUIDetail.Error
            }
        }
    }

    suspend fun hapusSatuHewan(): Boolean =
        try { repositoryDataTernak.hapusSatuHewan(idHewan) } catch (_: Exception) { false }
}

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataTernak: RepositoryDataTernak
) : ViewModel() {
    var uiStateHewan by mutableStateOf(UIStateHewan())
        private set

    private val idHewan: Int = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg])

    init {
        viewModelScope.launch {
            try { uiStateHewan = repositoryDataTernak.getSatuHewan(idHewan).toUiStateHewan(true) } catch (_: Exception) {}
        }
    }

    fun updateUiState(detailsHewan: DetailsHewan) {
        val valid = detailsHewan.nama.isNotBlank() && detailsHewan.jenis.isNotBlank() && (detailsHewan.harga.toIntOrNull() ?: 0) > 0
        uiStateHewan = UIStateHewan(detailsHewan = detailsHewan, isEntryValid = valid)
    }

    suspend fun editSatuHewan(): Boolean {
        return if (uiStateHewan.isEntryValid) {
            try { repositoryDataTernak.editSatuHewan(idHewan, uiStateHewan.detailsHewan.toDataHewan()) } catch (_: Exception) { false }
        } else false
    }
}