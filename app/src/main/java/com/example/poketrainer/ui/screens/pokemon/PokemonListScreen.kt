package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.MutableSharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    state: UiState<List<PokemonDto>>,
    messages: SharedFlow<String>,
    onPokemonClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onRefresh: () -> Unit,
    onRelease: (PokemonDto) -> Unit,
    hasMore: Boolean = false,
    isLoadingMore: Boolean = false,
    onLoadMore: () -> Unit = {}
) {
    val snackbar = remember { SnackbarHostState() }
    var selectedForRelease by remember { mutableStateOf<PokemonDto?>(null) }
    LaunchedEffect(messages) { messages.collect { snackbar.showSnackbar(it) } }
    val pokemons = (state as? UiState.Success)?.data.orEmpty()

    Scaffold(
        topBar = { TopAppBar(title = { androidx.compose.foundation.layout.Column { Text(stringResource(R.string.team_title)); Text(stringResource(R.string.pokemon_captured_count, pokemons.size), style = MaterialTheme.typography.bodySmall) } }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick, icon = { Icon(Icons.Default.Add, null) }, text = { Text(stringResource(R.string.capture_button)) })
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state == UiState.Loading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            when (state) {
                UiState.Loading -> LoadingView(Modifier.fillMaxSize())
                is UiState.Error -> ErrorView(state.message, onRefresh, modifier = Modifier.fillMaxSize())
                is UiState.Success -> if (state.data.isEmpty()) {
                    EmptyView(onAddClick = onAddClick)
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.data, key = { it.id }) { pokemon ->
                            val dismissState = rememberSwipeToDismissBoxState(
                                confirmValueChange = { value ->
                                    if (value == SwipeToDismissBoxValue.EndToStart) selectedForRelease = pokemon
                                    false
                                }
                            )
                            SwipeToDismissBox(
                                state = dismissState,
                                backgroundContent = {
                                    Box(Modifier.fillMaxSize().padding(end = 24.dp), contentAlignment = Alignment.CenterEnd) {
                                        Icon(Icons.Default.Delete, contentDescription = "Liberar", tint = MaterialTheme.colorScheme.error)
                                    }
                                },
                                content = { PokemonCard(pokemon, onClick = { onPokemonClick(pokemon.id) }) }
                            )
                        }
                        if (hasMore) {
                            item {
                                androidx.compose.material3.Button(onClick = onLoadMore, enabled = !isLoadingMore, modifier = Modifier.fillMaxWidth()) {
                                    Text(stringResource(if (isLoadingMore) R.string.common_loading_more else R.string.common_load_more))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    selectedForRelease?.let { pokemon ->
        AlertDialog(
            onDismissRequest = { selectedForRelease = null },
            title = { Text(stringResource(R.string.pokemon_release_title, pokemon.nombre)) },
            text = { Text(stringResource(R.string.pokemon_release_from_team)) },
            confirmButton = { TextButton(onClick = { selectedForRelease = null; onRelease(pokemon) }) { Text(stringResource(R.string.pokemon_release_action)) } },
            dismissButton = { TextButton(onClick = { selectedForRelease = null }) { Text(stringResource(R.string.common_cancel)) } }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonListScreenPreview() {
    val pokemon = PokemonDto(1, 1, "Pikachu", "electric", 16, null)
    PokemonListScreen(UiState.Success(listOf(pokemon)), MutableSharedFlow(), {}, {}, {}, {}, hasMore = false)
}
