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
import com.example.poketrainer.ui.screens.pokemon.PokemonUpdateViewModel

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
                PlaceholderScreen("Detalle Pokémon: ${key.id}")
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
                PlaceholderScreen("Entrenadores")
            }

            entry<TrainerDetail> { key ->
                PlaceholderScreen("Detalle entrenador: ${key.id}")
            }

            entry<Profile> {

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