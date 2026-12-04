package com.example.poketrainer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.poketrainer.di.AppContainer
import com.example.poketrainer.ui.pokemon.PokemonUpdateScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailScreen
import com.example.poketrainer.ui.screens.pokemon.PokemonDetailViewModel
import com.example.poketrainer.ui.screens.pokemon.PokemonUpdateViewModel
import com.example.poketrainer.ui.screens.profile.ProfileScreen
import com.example.poketrainer.ui.screens.profile.ProfileViewModel
import com.example.poketrainer.ui.screens.trainers.TrainerDetailViewModel
import com.example.poketrainer.ui.screens.trainers.TrainersScreen
import com.example.poketrainer.ui.screens.trainers.TrainersViewModel
import com.example.poketrainer.ui.trainers.TrainerDetailScreen

@Composable
fun PokeTrainerNavigation() {
    val context = LocalContext.current.applicationContext
    val appContainer = remember {
        AppContainer(context)
    }

    val backStack = rememberNavBackStack(Splash)
    val navigator = remember(backStack) {
        Navigator(backStack)
    }

    NavDisplay(
        backStack = backStack,
        onBack = { navigator.goBack() },
        entryProvider = entryProvider {

            //Los placeholder están por mientras, despés los cambiamos por la pantalla real
            entry<Splash> {
                PlaceholderScreen("Splash")
            }

            entry<Login> {
                PlaceholderScreen("Login")
            }

            entry<Register> {
                PlaceholderScreen("Registro")
            }

            entry<MyPokemon> {
                PlaceholderScreen("Mi equipo")
            }

            entry<CreatePokemon> {
                PlaceholderScreen("Crear Pokémon")
            }

            entry<PokemonDetail> { key ->
                val viewModel: PokemonDetailViewModel = viewModel(
                    factory = PokemonDetailViewModel.factory(
                        pokemonId = key.id,
                        repository = appContainer.pokemonRepository,
                        tokenManager = appContainer.tokenManager
                    )
                )

                val state by viewModel.uiState.collectAsStateWithLifecycle()

                PokemonDetailScreen(
                    state = state,
                    onBack = { navigator.goBack() },
                    onRetry = viewModel::loadPokemon,
                    onEdit = { pokemonId ->
                        navigator.navigate(EditPokemon(id = pokemonId))
                    },
                    onRelease = {
                        viewModel.releasePokemon()
                        navigator.goBack()
                    }
                )
            }

            entry<EditPokemon> { key ->
                val viewModel: PokemonUpdateViewModel = viewModel(
                    factory = PokemonUpdateViewModel.factory(
                        pokemonId = key.id,
                        repository = appContainer.pokemonRepository
                    )
                )

                val state by viewModel.uiState.collectAsStateWithLifecycle()

                PokemonUpdateScreen(
                    state = state,
                    onNombreChange = viewModel::onNombreChange,
                    onTipoChange = viewModel::onTipoChange,
                    onNivelChange = viewModel::onNivelChange,
                    onSave = viewModel::saveChanges,
                    onBack = { navigator.goBack() }
                )
            }

            entry<Trainers> {
                val viewModel: TrainersViewModel = viewModel(
                    factory = TrainersViewModel.factory(
                        repository = appContainer.trainerRepository
                    )
                )
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                TrainersScreen(
                    state = state,
                    onQueryChange = viewModel::onQueryChange,
                    onRefresh = viewModel::refresh,
                    onTrainerClick = { trainerId ->
                        navigator.navigate(TrainerDetail(id = trainerId))
                    }
                )
            }

            entry<TrainerDetail> { key ->
                val viewModel: TrainerDetailViewModel = viewModel(
                    factory = TrainerDetailViewModel.factory(
                        trainerId = key.id,
                        repository = appContainer.trainerRepository,
                        tokenManager = appContainer.tokenManager
                    )
                )
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                TrainerDetailScreen(
                    state = state,
                    onBack = { navigator.goBack() },
                    onRetry = viewModel::loadTrainer,
                    onEditProfile = {
                        navigator.navigate(Profile)
                    },
                    onPokemonClick = { pokemonId ->
                        navigator.navigate(PokemonDetail(id = pokemonId))
                    }
                )
            }

            entry<Profile> {
                val viewModel: ProfileViewModel = viewModel(
                    factory = ProfileViewModel.factory(
                        repository = appContainer.trainerRepository,
                        tokenManager = appContainer.tokenManager
                    )
                )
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
        }
    )
}

@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}