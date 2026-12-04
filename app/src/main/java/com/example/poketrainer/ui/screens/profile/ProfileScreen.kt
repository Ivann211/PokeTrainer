package com.example.poketrainer.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.OutlinedCard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.ProfileUiState
import com.example.poketrainer.ui.components.RegionDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSave: () -> Unit,
    onLogout: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var deleteConfirmation by remember { mutableStateOf("") }

    val hasChanges =
        state.name != state.trainer?.name ||
                state.email != state.trainer?.email ||
                state.region != state.trainer?.region

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_title)) },
                actions = {
                    TextButton(onClick = { showLogoutDialog = true }) {
                        Text(stringResource(R.string.profile_logout))
                    }
                }
            )
        }
    ) { innerPadding ->
        ProfileContent(
            state = state,
            hasChanges = hasChanges,
            innerPadding = innerPadding,
            onNameChange = onNameChange,
            onEmailChange = onEmailChange,
            onRegionChange = onRegionChange,
            onSave = onSave,
            onLogoutClick = { showLogoutDialog = true },
            onDeleteClick = { showDeleteDialog = true }
        )
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.profile_logout_title)) },
            text = { Text(stringResource(R.string.profile_logout_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) { Text(stringResource(R.string.profile_logout)) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                deleteConfirmation = ""
            },
            title = { Text(stringResource(R.string.profile_delete_title)) },
            text = {
                Column {
                    Text(stringResource(R.string.profile_delete_message))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = deleteConfirmation,
                        onValueChange = { deleteConfirmation = it },
                        label = { Text(stringResource(R.string.profile_delete_hint)) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = deleteConfirmation == "ELIMINAR",
                    onClick = {
                        showDeleteDialog = false
                        deleteConfirmation = ""
                        onDeleteAccount()
                    }
                ) {
                    Text(stringResource(R.string.profile_delete_title))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        deleteConfirmation = ""
                    }
                ) { Text(stringResource(R.string.common_cancel)) }
            }
        )
    }
}

@Composable
private fun ProfileContent(
    state: ProfileUiState,
    hasChanges: Boolean,
    innerPadding: PaddingValues,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onSave: () -> Unit,
    onLogoutClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    if (state.isLoading) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado del entrenador
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = state.name.takeIf { it.isNotBlank() } ?: "Entrenador",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = state.email,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = stringResource(R.string.trainer_count_only, state.trainer?.pokemon_count ?: 0),
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (state.errorMessage != null) {
            Text(
                text = state.errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedTextField(
            value = state.name,
            onValueChange = onNameChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.common_name)) },
            singleLine = true,
            isError = state.fieldErrors.containsKey("name"),
            supportingText = {
                state.fieldErrors["name"]?.let { Text(it) }
            }
        )

        OutlinedTextField(
            value = state.email,
            onValueChange = onEmailChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.common_email)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            isError = state.fieldErrors.containsKey("email"),
            supportingText = {
                state.fieldErrors["email"]?.let { Text(it) }
            }
        )

        RegionDropdown(selectedRegion = state.region, onRegionSelected = onRegionChange)

        Button(
            onClick = onSave,
            enabled = hasChanges && !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(if (state.isSaving) R.string.common_saving else R.string.common_save_changes))
        }

        OutlinedButton(
            onClick = onLogoutClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.profile_logout))
        }

        OutlinedCard(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.profile_danger_zone),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
                Text(stringResource(R.string.profile_delete_warning))
                TextButton(onClick = onDeleteClick) {
                    Text(
                        stringResource(R.string.profile_delete_action),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileRoute(
    viewModel: ProfileViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onRegionChange = viewModel::onRegionChange,
        onSave = viewModel::saveChanges,
        onLogout = viewModel::logout,
        onDeleteAccount = viewModel::deleteAccount
    )
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    val trainer = TrainerDto(
        id = 1,
        name = "Ash Ketchum",
        email = "ash@example.com",
        region = "Kanto",
        pokemon_count = 6
    )

    ProfileScreen(
        state = ProfileUiState(
            trainer = trainer,
            name = trainer.name,
            email = trainer.email,
            region = trainer.region
        ),
        onNameChange = {},
        onEmailChange = {},
        onRegionChange = {},
        onSave = {},
        onLogout = {},
        onDeleteAccount = {}
    )
}
