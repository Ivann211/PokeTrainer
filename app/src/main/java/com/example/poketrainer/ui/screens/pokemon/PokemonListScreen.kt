package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.style.TextAlign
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
    onLoadMore: () -> Unit = {},
    searchQuery: String = "",
    sortOption: PokemonSortOption = PokemonSortOption.ORIGINAL,
    onSearchQueryChange: (String) -> Unit = {},
    onClearSearch: () -> Unit = {},
    onSortOptionChange: (PokemonSortOption) -> Unit = {}
) {
    val snackbar = remember { SnackbarHostState() }
    var selectedForRelease by remember { mutableStateOf<PokemonDto?>(null) }
    LaunchedEffect(messages) { messages.collect { snackbar.showSnackbar(it) } }
    val pokemons = (state as? UiState.Success)?.data.orEmpty()
    val isSearching = searchQuery.isNotBlank()
    val visiblePokemons = remember(pokemons, searchQuery, sortOption) {
        PokemonListFilter.apply(pokemons, searchQuery, sortOption)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.team_title))
                        Text(
                            text = if (isSearching) {
                                stringResource(R.string.team_search_count, visiblePokemons.size, pokemons.size)
                            } else {
                                stringResource(R.string.pokemon_captured_count, pokemons.size)
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddClick, icon = { Icon(Icons.Default.Add, null) }, text = { Text(stringResource(R.string.capture_button)) })
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state is UiState.Success && state.data.isNotEmpty()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    label = { Text(stringResource(R.string.team_search_label)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = onClearSearch) {
                                Icon(
                                    Icons.Default.Clear,
                                    contentDescription = stringResource(R.string.team_search_clear)
                                )
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true
                )

                val sortOptions = listOf(
                    PokemonSortOption.ORIGINAL to R.string.team_sort_original,
                    PokemonSortOption.NAME_ASC to R.string.team_sort_name,
                    PokemonSortOption.LEVEL_DESC to R.string.team_sort_level_desc,
                    PokemonSortOption.LEVEL_ASC to R.string.team_sort_level_asc
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sortOptions, key = { it.first.name }) { (option, labelRes) ->
                        FilterChip(
                            selected = sortOption == option,
                            onClick = { onSortOptionChange(option) },
                            label = { Text(stringResource(labelRes)) }
                        )
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = state == UiState.Loading,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                when (state) {
                    UiState.Loading -> LoadingView(Modifier.fillMaxSize())
                    is UiState.Error -> ErrorView(state.message, onRefresh, modifier = Modifier.fillMaxSize())
                    is UiState.Success -> if (state.data.isEmpty()) {
                        EmptyView(onAddClick = onAddClick)
                    } else if (visiblePokemons.isEmpty()) {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = stringResource(R.string.team_search_empty),
                                        style = MaterialTheme.typography.bodyLarge,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    OutlinedButton(onClick = onClearSearch) {
                                        Text(stringResource(R.string.team_search_clear))
                                    }
                                }
                            }
                            if (hasMore) {
                                item {
                                    Button(onClick = onLoadMore, enabled = !isLoadingMore, modifier = Modifier.fillMaxWidth()) {
                                        Text(stringResource(if (isLoadingMore) R.string.common_loading_more else R.string.common_load_more))
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(visiblePokemons, key = { it.id }) { pokemon ->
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
                                    Button(onClick = onLoadMore, enabled = !isLoadingMore, modifier = Modifier.fillMaxWidth()) {
                                        Text(stringResource(if (isLoadingMore) R.string.common_loading_more else R.string.common_load_more))
                                    }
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
