package com.example.ucp2pam.uicontroller.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.R
import com.example.ucp2pam.modeldata.DataHewan
import com.example.ucp2pam.uicontroller.route.DestinasiHome
import com.example.ucp2pam.uicontroller.viewmodel.HomeViewModel
import com.example.ucp2pam.uicontroller.viewmodel.PenyediaViewModel
import com.example.ucp2pam.uicontroller.viewmodel.StatusUiHewan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemUpdate: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    LaunchedEffect(Unit) { viewModel.loadHewan() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiHome.titleRes),
                canNavigateBack = false,
                actions = {
                    IconButton(onClick = { viewModel.logout(); onLogout() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(R.string.btn_logout))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.title_entry_hewan))
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = dimensionResource(R.dimen.padding_large))
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                    Text(stringResource(R.string.halo_pengguna, viewModel.username), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::updateSearch,
                placeholder = { Text(stringResource(R.string.cari_placeholder)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearch("") }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear_search))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Text(stringResource(R.string.daftar_hewan_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

            HomeBody(
                statusUiHewan = viewModel.listHewan,
                onHewanClick = navigateToItemUpdate,
                retryAction = viewModel::loadHewan,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun HomeBody(
    statusUiHewan: StatusUiHewan,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        when (statusUiHewan) {
            is StatusUiHewan.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is StatusUiHewan.Success -> DaftarHewan(itemHewan = statusUiHewan.hewan, onHewanClick = { onHewanClick(it.id) })
            is StatusUiHewan.Error -> ErrorScreen(retryAction = retryAction, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun ErrorScreen(retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = stringResource(R.string.gagal_memuat), modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)))
        Button(onClick = retryAction) { Text(stringResource(R.string.retry)) }
    }
}

@Composable
fun DaftarHewan(itemHewan: List<DataHewan>, onHewanClick: (DataHewan) -> Unit, modifier: Modifier = Modifier) {
    if (itemHewan.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(stringResource(R.string.data_kosong)) }
    } else {
        LazyColumn(modifier = modifier) {
            items(items = itemHewan, key = { it.id }) { hewan ->
                ItemHewan(
                    hewan = hewan,
                    modifier = Modifier.padding(vertical = dimensionResource(R.dimen.padding_small)).clickable { onHewanClick(hewan) }
                )
            }
        }
    }
}

@Composable
fun ItemHewan(hewan: DataHewan, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = dimensionResource(R.dimen.card_elevation))) {
        Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = hewan.nama, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.weight(1f))
                AssistChip(onClick = {}, label = { Text(hewan.status) })
            }
            Text(text = hewan.jenis, style = MaterialTheme.typography.titleMedium)
            Text(text = stringResource(R.string.format_rupiah, hewan.harga), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
    }
}