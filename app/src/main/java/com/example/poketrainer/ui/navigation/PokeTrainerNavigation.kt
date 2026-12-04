package com.example.poketrainer.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay

@Composable
fun PokeTrainerNavigation() {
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
                PlaceholderScreen("Editar Pokémon: ${key.id}")
            }

            entry<Trainers> {
                PlaceholderScreen("Entrenadores")
            }

            entry<TrainerDetail> { key ->
                PlaceholderScreen("Detalle entrenador: ${key.id}")
            }

            entry<Profile> {
                PlaceholderScreen("Perfil")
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