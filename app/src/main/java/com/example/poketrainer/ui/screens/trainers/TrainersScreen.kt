package com.example.poketrainer.ui.screens.trainers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.TrainerDto
import com.example.poketrainer.ui.TrainersUiState
import com.example.poketrainer.ui.components.TrainerCard as SharedTrainerCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrainersScreen(
    state: TrainersUiState,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onTrainerClick: (Int) -> Unit,
    currentTrainerId: Int? = null,
    onLoadMore: () -> Unit = {}
) {
    val visibleTrainers = state.trainers.filter { trainer ->
        val query = state.query.trim()
        query.isBlank() ||
                trainer.name.contains(query, ignoreCase = true) ||
                trainer.region.contains(query, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.nav_trainers_title)) })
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
                label = { Text(stringResource(R.string.trainers_search)) },
                singleLine = true
            )

            PullToRefreshBox(isRefreshing = state.isRefreshing, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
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
                            Text(stringResource(R.string.common_retry))
                        }
                    }
                }

                visibleTrainers.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(R.string.trainers_empty))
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
                            SharedTrainerCard(
                                trainer = trainer,
                                isCurrentTrainer = trainer.id == currentTrainerId,
                                modifier = Modifier.fillMaxWidth().clickable { onTrainerClick(trainer.id) }
                            )
                        }
                        if (state.currentPage < state.lastPage) {
                            item {
                                Button(onClick = onLoadMore, enabled = !state.isLoadingMore, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(if (state.isLoadingMore) R.string.common_loading_more else R.string.common_load_more))
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TrainersScreenPreview() {
    val trainer = TrainerDto(1, "Ash Ketchum", "ash@example.com", "Kanto", 1)
    TrainersScreen(TrainersUiState(trainers = listOf(trainer)), {}, {}, {}, 1)
}
