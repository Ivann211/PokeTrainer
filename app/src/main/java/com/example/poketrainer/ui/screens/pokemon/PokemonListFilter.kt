package com.example.poketrainer.ui.screens.pokemon

import com.example.poketrainer.data.remote.dto.PokemonDto
import java.text.Normalizer
import java.util.Locale

enum class PokemonSortOption {
    ORIGINAL,
    NAME_ASC,
    LEVEL_DESC,
    LEVEL_ASC
}

object PokemonListFilter {

    private val diacriticsRegex = Regex("\\p{Mn}+")

    fun normalize(value: String): String {
        val normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
        return diacriticsRegex.replace(normalized, "").lowercase(Locale.ROOT)
    }

    fun apply(
        pokemon: List<PokemonDto>,
        query: String,
        sortOption: PokemonSortOption
    ): List<PokemonDto> {
        val normalizedQuery = normalize(query)
        val filtered = if (normalizedQuery.isEmpty()) {
            pokemon
        } else {
            pokemon.filter { item ->
                normalize(item.nombre).contains(normalizedQuery) ||
                    normalize(item.tipo).contains(normalizedQuery)
            }
        }

        return when (sortOption) {
            PokemonSortOption.ORIGINAL -> if (filtered === pokemon) pokemon.toList() else filtered
            PokemonSortOption.NAME_ASC -> filtered.sortedWith(
                compareBy<PokemonDto> { normalize(it.nombre) }
                    .thenBy { it.id }
            )
            PokemonSortOption.LEVEL_DESC -> filtered.sortedWith(
                compareByDescending<PokemonDto> { it.nivel }
                    .thenBy { normalize(it.nombre) }
                    .thenBy { it.id }
            )
            PokemonSortOption.LEVEL_ASC -> filtered.sortedWith(
                compareBy<PokemonDto> { it.nivel }
                    .thenBy { normalize(it.nombre) }
                    .thenBy { it.id }
            )
        }
    }
}
