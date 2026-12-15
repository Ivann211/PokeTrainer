package com.example.poketrainer.ui.screens.pokemon

import com.example.poketrainer.data.remote.dto.PokemonDto
import java.text.Normalizer
import java.util.Locale

enum class PokemonSortOption {
    ORIGINAL_ORDER,
    NAME_A_Z,
    LEVEL_HIGH_TO_LOW,
    LEVEL_LOW_TO_HIGH
}

object PokemonListFilterSort {
    fun apply(
        pokemons: List<PokemonDto>,
        query: String,
        sortOption: PokemonSortOption
    ): List<PokemonDto> {
        val normalizedQuery = normalize(query.trim())
        val matchingPokemons = if (normalizedQuery.isEmpty()) {
            pokemons
        } else {
            pokemons.filter { pokemon ->
                normalize(pokemon.nombre).contains(normalizedQuery) ||
                    normalize(pokemon.tipo).contains(normalizedQuery)
            }
        }

        return when (sortOption) {
            PokemonSortOption.ORIGINAL_ORDER -> matchingPokemons
            PokemonSortOption.NAME_A_Z -> matchingPokemons.sortedWith(
                compareBy<PokemonDto> { normalize(it.nombre) }
                    .thenBy { it.id }
            )
            PokemonSortOption.LEVEL_HIGH_TO_LOW -> matchingPokemons.sortedWith(
                compareByDescending<PokemonDto> { it.nivel }
                    .thenBy { normalize(it.nombre) }
                    .thenBy { it.id }
            )
            PokemonSortOption.LEVEL_LOW_TO_HIGH -> matchingPokemons.sortedWith(
                compareBy<PokemonDto> { it.nivel }
                    .thenBy { normalize(it.nombre) }
                    .thenBy { it.id }
            )
        }
    }

    private fun normalize(value: String): String = Normalizer
        .normalize(value.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .filterNot { character ->
            when (Character.getType(character)) {
                Character.NON_SPACING_MARK.toInt(),
                Character.COMBINING_SPACING_MARK.toInt(),
                Character.ENCLOSING_MARK.toInt() -> true
                else -> false
            }
        }
}
