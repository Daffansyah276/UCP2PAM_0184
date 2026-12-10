package com.example.ucp2pam.uicontroller.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.R
import com.example.ucp2pam.uicontroller.route.*
import com.example.ucp2pam.uicontroller.viewmodel.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    Scaffold(
        modifier = modifier,
        topBar = { TernakTopAppBar(title = stringResource(DestinasiEntry.titleRes), canNavigateBack = true, navigateUp = navigateBack) }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = { coroutineScope.launch { if (viewModel.addHewan()) navigateBack() } },
            modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState()).fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onNavigateUp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    Scaffold(
        modifier = modifier,
        topBar = { TernakTopAppBar(title = stringResource(DestinasiEdit.titleRes), canNavigateBack = true, navigateUp = onNavigateUp) }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = { coroutineScope.launch { if (viewModel.editSatuHewan()) navigateBack() } },
            modifier = Modifier.padding(innerPadding).verticalScroll(rememberScrollState()).fillMaxWidth()
        )
    }
}

@Composable
fun EntryHewanBody(
    uiStateHewan: UIStateHewan,
    onHewanValueChange: (DetailsHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val d = uiStateHewan.detailsHewan
    Column(
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium)),
        modifier = modifier.padding(dimensionResource(R.dimen.padding_large))
    ) {
        OutlinedTextField(value = d.nama, onValueChange = { onHewanValueChange(d.copy(nama = it)) }, label = { Text(stringResource(R.string.label_nama_hewan)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = d.jenis, onValueChange = { onHewanValueChange(d.copy(jenis = it)) }, label = { Text(stringResource(R.string.label_jenis_hewan)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = d.tanggalLahir, onValueChange = { onHewanValueChange(d.copy(tanggalLahir = it)) }, label = { Text(stringResource(R.string.label_tanggal_lahir)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = d.harga, onValueChange = { onHewanValueChange(d.copy(harga = it)) }, label = { Text(stringResource(R.string.label_harga_hewan)) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(value = d.status, onValueChange = { onHewanValueChange(d.copy(status = it)) }, label = { Text(stringResource(R.string.label_status_hewan)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text(text = stringResource(R.string.required_field), modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_medium)))
        Button(onClick = onSaveClick, enabled = uiStateHewan.isEntryValid, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_simpan))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = { TernakTopAppBar(title = stringResource(DestinasiDetail.titleRes), canNavigateBack = true, navigateUp = navigateBack) },
        floatingActionButton = {
            val uiState = viewModel.statusUIDetail
            if (uiState is StatusUIDetail.Success) {
                FloatingActionButton(
                    onClick = { navigateToEditItem(uiState.satuHewan.id) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = stringResource(R.string.btn_update))
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).padding(dimensionResource(R.dimen.padding_medium)).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            when (val status = viewModel.statusUIDetail) {
                is StatusUIDetail.Loading -> CircularProgressIndicator()
                is StatusUIDetail.Error -> Text(stringResource(R.string.gagal_memuat))
                is StatusUIDetail.Success -> {
                    val h = status.satuHewan
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.padding_medium)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))) {
                            BarisDetailData(R.string.detail_nama_hewan, h.nama)
                            BarisDetailData(R.string.detail_jenis_hewan, h.jenis)
                            BarisDetailData(R.string.detail_tgl_lahir, h.tanggalLahir)
                            BarisDetailData(R.string.detail_harga, stringResource(R.string.format_rupiah, h.harga))
                            BarisDetailData(R.string.detail_status, h.status)
                        }
                    }
                    OutlinedButton(onClick = { deleteConfirmationRequired = true }, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.btn_hapus))
                    }
                }
            }

            if (deleteConfirmationRequired) {
                AlertDialog(
                    onDismissRequest = {},
                    title = { Text(stringResource(R.string.konfirmasi_hapus_judul)) },
                    text = { Text(stringResource(R.string.konfirmasi_hapus_pesan)) },
                    dismissButton = { TextButton(onClick = { deleteConfirmationRequired = false }) { Text(stringResource(R.string.btn_tidak)) } },
                    confirmButton = {
                        TextButton(onClick = {
                            deleteConfirmationRequired = false
                            coroutineScope.launch { if (viewModel.hapusSatuHewan()) navigateBack() }
                        }) { Text(stringResource(R.string.btn_ya)) }
                    }
                )
            }
        }
    }
}

@Composable
private fun BarisDetailData(@StringRes labelResID: Int, itemDetail: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(stringResource(labelResID))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = itemDetail, fontWeight = FontWeight.Bold)
    }
}