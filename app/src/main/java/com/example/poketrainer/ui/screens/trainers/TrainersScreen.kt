package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.TrainersUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersScreen(
    state: TrainersUiState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onTrainerClick: (Int) -> Unit
) {
    val visibleTrainers = state.trainers.filter { trainer ->
        val query = state.query.trim()
        query.isBlank() ||
                trainer.name.contains(query, ignoreCase = true) ||
                trainer.region.contains(query, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Entrenadores") })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text("Buscar por nombre o región") },
                singleLine = true
            )

            when {
                state.isLoading && state.trainers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.errorMessage != null && state.trainers.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = onRefresh) {
                            Text("Reintentar")
                        }
                    }
                }

                visibleTrainers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No se encontraron entrenadores.")
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = visibleTrainers,
                            key = { it.id }
                        ) { trainer ->
                            TrainerCard(
                                trainer = trainer,
                                onClick = { onTrainerClick(trainer.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrainerCard(
    trainer: TrainerDto,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = trainer.name,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = trainer.region,
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = "${trainer.pokemon_count ?: trainer.pokemon.orEmpty().size} Pokémon",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
