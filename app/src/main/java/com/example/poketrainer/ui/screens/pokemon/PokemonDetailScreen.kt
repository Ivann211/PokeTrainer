package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.PokemonDetailUiState
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip
import kotlinx.coroutines.flow.SharedFlow
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import kotlinx.coroutines.flow.MutableSharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    state: PokemonDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEdit: (Int) -> Unit,
    onRelease: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    messages: SharedFlow<String>,
    initialMessage: String? = null
) {
    var showReleaseDialog by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(messages) { messages.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(initialMessage) { initialMessage?.let { snackbar.showSnackbar(it) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(state.pokemon?.nombre ?: stringResource(R.string.pokemon_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingView(Modifier.fillMaxSize().padding(padding))

            state.errorMessage != null -> ErrorView(state.errorMessage, onRetry, isNotFound = state.errorMessage.contains("no existe", true), modifier = Modifier.fillMaxSize().padding(padding))

            state.pokemon != null -> PokemonDetailContent(
                pokemon = state.pokemon,
                isOwner = state.isOwner,
                isDeleting = state.isDeleting,
                modifier = Modifier.padding(padding),
                onEdit = { onEdit(state.pokemon.id) },
                onReleaseClick = { showReleaseDialog = true },
                onTrainerClick = { state.pokemon.trainer?.id?.let(onTrainerClick) }
            )
        }
    }

    if (showReleaseDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseDialog = false },
            title = { Text(stringResource(R.string.pokemon_release_title, state.pokemon?.nombre.orEmpty())) },
            text = { Text(stringResource(R.string.pokemon_release_message)) },
            confirmButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        showReleaseDialog = false
                        onRelease()
                    }
                ) {
                    Text(stringResource(if (state.isDeleting) R.string.pokemon_releasing else R.string.pokemon_release_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showReleaseDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun PokemonDetailContent(
    pokemon: PokemonDto,
    isOwner: Boolean,
    isDeleting: Boolean,
    modifier: Modifier = Modifier,
    onEdit: () -> Unit,
    onReleaseClick: () -> Unit,
    onTrainerClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        PokemonSprite(spriteUrl = pokemon.sprite_url, modifier = Modifier.size(168.dp))

        Text(
            text = pokemon.nombre,
            style = MaterialTheme.typography.headlineMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { pokemon.tipos.forEach { TypeChip(type = it) } }

        LevelBadge(level = pokemon.nivel)
        TextButton(onClick = onTrainerClick, enabled = pokemon.trainer != null) { Text(stringResource(R.string.pokemon_trainer, pokemon.trainer?.name ?: stringResource(R.string.pokemon_unknown_trainer))) }
        Text(stringResource(R.string.pokemon_region, pokemon.trainer?.region ?: "—"))
        Text(stringResource(R.string.pokemon_captured, pokemon.created_at?.let(::formatCaptureDate) ?: "—"))

        Spacer(Modifier.height(8.dp))

        if (isOwner) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.pokemon_edit))
                }

                OutlinedButton(
                    onClick = onReleaseClick,
                    enabled = !isDeleting,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(if (isDeleting) R.string.pokemon_releasing else R.string.pokemon_release_action))
                }
            }
        }
    }
}

private fun formatCaptureDate(value: String): String = runCatching {
    val date = value.substringBefore('T').split("-")
    "${date[2]}/${date[1]}/${date[0]}"
}.getOrDefault(value)

@Preview(showBackground = true)
@Composable
private fun PokemonDetailScreenPreview() {
    val pokemon = PokemonDto(1, 1, "Pikachu", "electric", 16, null)
    PokemonDetailScreen(PokemonDetailUiState(pokemon = pokemon, isLoading = false, isOwner = true), {}, {}, {}, {}, {}, MutableSharedFlow())
}
