package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.TrainerDetailUiState
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip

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
                        Text(stringResource(R.string.common_back))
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
                        Text(stringResource(R.string.common_retry))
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
                    text = stringResource(R.string.trainer_empty_team),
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
                    text = stringResource(R.string.trainer_count_only, trainer.pokemon_count ?: trainer.pokemon.orEmpty().size),
            style = MaterialTheme.typography.titleMedium
        )

        if (isMyTrainer) {
            Button(onClick = onEditProfile) {
                Text(stringResource(R.string.trainer_edit_profile))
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
            PokemonSprite(spriteUrl = pokemon.sprite_url, modifier = Modifier.size(96.dp).padding(8.dp))

            Text(
                text = pokemon.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            LevelBadge(level = pokemon.nivel)

            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                pokemon.tipos.forEach { TypeChip(type = it) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainerDetailScreenPreview() {
    val trainer = TrainerDto(1, "Ash Ketchum", "ash@example.com", "Kanto", 1, emptyList())
    TrainerDetailScreen(TrainerDetailUiState(trainer = trainer, isLoading = false, isMyTrainer = true), {}, {}, {}, {})
}
