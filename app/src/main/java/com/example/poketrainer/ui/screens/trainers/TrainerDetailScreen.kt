package com.example.poketrainer.ui.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.TrainerDetailUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainerDetailScreen(
    state: TrainerDetailUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEditProfile: () -> Unit,
    onPokemonClick: (Int) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.trainer?.name ?: "Entrenador") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Atrás")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            state.errorMessage != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = onRetry) {
                        Text("Reintentar")
                    }
                }
            }

            state.trainer != null -> {
                TrainerDetailContent(
                    trainer = state.trainer,
                    isMyTrainer = state.isMyTrainer,
                    contentPadding = padding,
                    onEditProfile = onEditProfile,
                    onPokemonClick = onPokemonClick
                )
            }
        }
    }
}

@Composable
private fun TrainerDetailContent(
    trainer: TrainerDto,
    isMyTrainer: Boolean,
    contentPadding: PaddingValues,
    onEditProfile: () -> Unit,
    onPokemonClick: (Int) -> Unit
) {
    val pokemon = trainer.pokemon.orEmpty()

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            TrainerHeader(
                trainer = trainer,
                isMyTrainer = isMyTrainer,
                onEditProfile = onEditProfile
            )
        }

        if (pokemon.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "Este entrenador aún no tiene Pokémon.",
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(pokemon, key = { it.id }) { pokemonItem ->
                PokemonGridCard(
                    pokemon = pokemonItem,
                    onClick = { onPokemonClick(pokemonItem.id) }
                )
            }
        }
    }
}

@Composable
private fun TrainerHeader(
    trainer: TrainerDto,
    isMyTrainer: Boolean,
    onEditProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = trainer.name
                .trim()
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "?",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )

        Text(
            text = trainer.name,
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = trainer.region,
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = "${trainer.pokemon_count ?: trainer.pokemon.orEmpty().size} Pokémon",
            style = MaterialTheme.typography.titleMedium
        )

        if (isMyTrainer) {
            Button(onClick = onEditProfile) {
                Text("Editar perfil")
            }
        }
    }
}

@Composable
private fun PokemonGridCard(
    pokemon: PokemonDto,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AsyncImage(
                model = pokemon.sprite_url,
                contentDescription = "Imagen de ${pokemon.nombre}",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            )

            Text(
                text = pokemon.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Nv. ${pokemon.nivel}",
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = pokemon.tipos.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}