package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R
import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.UiState
import com.example.poketrainer.ui.components.EmptyView
import com.example.poketrainer.ui.components.ErrorView
import com.example.poketrainer.ui.components.LoadingView
import com.example.poketrainer.ui.components.PokemonCard
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    state: UiState<List<PokemonDto>>,
    searchQuery: String,
    sortOption: PokemonSortOption,
    messages: SharedFlow<String>,
    onSearchQueryChange: (String) -> Unit,
    onSortOptionChange: (PokemonSortOption) -> Unit,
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
    val visiblePokemons = PokemonListFilterSort.apply(pokemons, searchQuery, sortOption)
    val isSearching = searchQuery.trim().isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.team_title))
                        Text(
                            text = if (isSearching) {
                                stringResource(R.string.pokemon_visible_count, visiblePokemons.size, pokemons.size)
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
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.capture_button)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state == UiState.Loading,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    label = { Text(stringResource(R.string.team_search)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.team_search_clear))
                            }
                        }
                    },
                    singleLine = true
                )

                SortDropdown(
                    selectedOption = sortOption,
                    onOptionSelected = onSortOptionChange,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                )

                when (state) {
                    UiState.Loading -> LoadingView(Modifier.fillMaxSize())
                    is UiState.Error -> ErrorView(state.message, onRefresh, modifier = Modifier.fillMaxSize())
                    is UiState.Success -> when {
                        state.data.isEmpty() && !isSearching -> EmptyView(onAddClick = onAddClick)
                        visiblePokemons.isEmpty() -> NoSearchResultsView(
                            query = searchQuery.trim(),
                            hasMore = hasMore,
                            isLoadingMore = isLoadingMore,
                            onClearSearch = { onSearchQueryChange("") },
                            onLoadMore = onLoadMore
                        )
                        else -> LazyColumn(
                            modifier = Modifier.fillMaxSize(),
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
                                        Box(
                                            Modifier.fillMaxSize().padding(end = 24.dp),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = stringResource(R.string.pokemon_release_action),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    },
                                    content = { PokemonCard(pokemon, onClick = { onPokemonClick(pokemon.id) }) }
                                )
                            }
                            if (hasMore) {
                                item { LoadMoreButton(isLoadingMore, onLoadMore) }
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
            confirmButton = {
                TextButton(onClick = { selectedForRelease = null; onRelease(pokemon) }) {
                    Text(stringResource(R.string.pokemon_release_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedForRelease = null }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortDropdown(
    selectedOption: PokemonSortOption,
    onOptionSelected: (PokemonSortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = stringResource(selectedOption.labelResource()),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.team_sort)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )

        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            PokemonSortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.labelResource())) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun NoSearchResultsView(
    query: String,
    hasMore: Boolean,
    isLoadingMore: Boolean,
    onClearSearch: () -> Unit,
    onLoadMore: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.team_search_no_results, query),
            style = MaterialTheme.typography.bodyLarge
        )
        TextButton(onClick = onClearSearch) {
            Text(stringResource(R.string.team_search_clear))
        }
        if (hasMore) {
            LoadMoreButton(isLoadingMore, onLoadMore)
        }
    }
}

@Composable
private fun LoadMoreButton(isLoadingMore: Boolean, onLoadMore: () -> Unit) {
    Button(onClick = onLoadMore, enabled = !isLoadingMore, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(if (isLoadingMore) R.string.common_loading_more else R.string.common_load_more))
    }
}

private fun PokemonSortOption.labelResource(): Int = when (this) {
    PokemonSortOption.ORIGINAL_ORDER -> R.string.team_sort_original
    PokemonSortOption.NAME_A_Z -> R.string.team_sort_name
    PokemonSortOption.LEVEL_HIGH_TO_LOW -> R.string.team_sort_level_high_to_low
    PokemonSortOption.LEVEL_LOW_TO_HIGH -> R.string.team_sort_level_low_to_high
}

@Preview(showBackground = true)
@Composable
private fun PokemonListScreenPreview() {
    val pokemon = PokemonDto(1, 1, "Pikachu", "electric", 16, null)
    PokemonListScreen(
        state = UiState.Success(listOf(pokemon)),
        searchQuery = "",
        sortOption = PokemonSortOption.ORIGINAL_ORDER,
        messages = MutableSharedFlow(),
        onSearchQueryChange = {},
        onSortOptionChange = {},
        onPokemonClick = {},
        onAddClick = {},
        onRefresh = {},
        onRelease = {},
        hasMore = false
    )
}
