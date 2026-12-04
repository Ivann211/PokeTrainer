package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.PokemonDetailUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    state: PokemonDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEdit: (Int) -> Unit,
    onRelease: () -> Unit
) {
    var showReleaseDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.pokemon?.nombre ?: "Detalle Pokémon") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Atrás")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

            state.errorMessage != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
                Button(onClick = onRetry) {
                    Text("Reintentar")
                }
            }

            state.pokemon != null -> PokemonDetailContent(
                pokemon = state.pokemon,
                isOwner = state.isOwner,
                isDeleting = state.isDeleting,
                modifier = Modifier.padding(padding),
                onEdit = { onEdit(state.pokemon.id) },
                onReleaseClick = { showReleaseDialog = true }
            )
        }
    }

    if (showReleaseDialog) {
        AlertDialog(
            onDismissRequest = { showReleaseDialog = false },
            title = { Text("¿Liberar a ${state.pokemon?.nombre}?") },
            text = { Text("Esta acción eliminará el Pokémon de tu equipo.") },
            confirmButton = {
                TextButton(
                    enabled = !state.isDeleting,
                    onClick = {
                        showReleaseDialog = false
                        onRelease()
                    }
                ) {
                    Text(if (state.isDeleting) "Liberando…" else "Liberar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReleaseDialog = false }) {
                    Text("Cancelar")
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
    onReleaseClick: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AsyncImage(
            model = pokemon.sprite_url,
            contentDescription = "Imagen de ${pokemon.nombre}",
            modifier = Modifier
                .height(168.dp)
                .clip(CircleShape)
        )

        Text(
            text = pokemon.nombre,
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = pokemon.tipos.joinToString(" · "),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Nivel ${pokemon.nivel} / 100",
            style = MaterialTheme.typography.titleLarge
        )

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
                    Text("Editar")
                }

                OutlinedButton(
                    onClick = onReleaseClick,
                    enabled = !isDeleting,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (isDeleting) "Liberando…" else "Liberar")
                }
            }
        }
    }
}