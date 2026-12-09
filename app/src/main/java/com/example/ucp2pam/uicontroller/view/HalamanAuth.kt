package com.example.ucp2pam.uicontroller.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam.R
import com.example.ucp2pam.uicontroller.viewmodel.AuthViewModel
import com.example.ucp2pam.uicontroller.viewmodel.PenyediaViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    navigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiStateAuth
    LaunchedEffect(state.isSuccess) { if (state.isSuccess) onLoginSuccess() }

    Column(
        modifier = modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_extra_large)).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.subtitle_auth), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_large)))

        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.updateUiState(state.copy(email = it)) },
            label = { Text(stringResource(R.string.label_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.updateUiState(state.copy(password = it)) },
            label = { Text(stringResource(R.string.label_password)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.errorMessage != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Text(
                text = if (state.errorMessage == "INVALID_INPUT") stringResource(R.string.err_auth_kosong) else state.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))
        Button(onClick = viewModel::login, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(dimensionResource(R.dimen.icon_small)))
            else Text(stringResource(R.string.btn_login))
        }
        TextButton(onClick = navigateToRegister) { Text(stringResource(R.string.link_ke_register)) }
    }
}

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val state = viewModel.uiStateAuth
    LaunchedEffect(state.isSuccess) { if (state.isSuccess) onRegisterSuccess() }

    Column(
        modifier = modifier.fillMaxSize().padding(dimensionResource(R.dimen.padding_extra_large)).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.title_register), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

        OutlinedTextField(
            value = state.username,
            onValueChange = { viewModel.updateUiState(state.copy(username = it)) },
            label = { Text(stringResource(R.string.label_username)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

        OutlinedTextField(
            value = state.email,
            onValueChange = { viewModel.updateUiState(state.copy(email = it)) },
            label = { Text(stringResource(R.string.label_email)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

        OutlinedTextField(
            value = state.password,
            onValueChange = { viewModel.updateUiState(state.copy(password = it)) },
            label = { Text(stringResource(R.string.label_password)) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.errorMessage != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            Text(
                text = if (state.errorMessage == "INVALID_INPUT") stringResource(R.string.err_auth_kosong) else state.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))
        Button(onClick = viewModel::register, enabled = !state.isLoading, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.btn_register))
        }
        TextButton(onClick = navigateBack) { Text(stringResource(R.string.link_ke_login)) }
    }
}