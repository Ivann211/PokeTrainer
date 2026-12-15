package com.example.poketrainer

import com.example.poketrainer.data.remote.dto.PokemonDto
import com.example.poketrainer.ui.screens.pokemon.PokemonListFilterSort
import com.example.poketrainer.ui.screens.pokemon.PokemonSortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PokemonListFilterSortTest {
    private val pikachu = pokemon(id = 3, name = "Pikachu", type = "Eléctrico", level = 20)
    private val bulbasaur = pokemon(id = 2, name = "Bulbasaur", type = "Planta", level = 5)
    private val charmander = pokemon(id = 1, name = "Charmander", type = "Fuego", level = 10)

    @Test
    fun searchMatchesPokemonNameAndTrimsQuery() {
        val result = PokemonListFilterSort.apply(
            listOf(pikachu, bulbasaur, charmander),
            "  Bulba  ",
            PokemonSortOption.ORIGINAL_ORDER
        )

        assertEquals(listOf(bulbasaur), result)
    }

    @Test
    fun searchMatchesPokemonType() {
        val result = PokemonListFilterSort.apply(
            listOf(pikachu, bulbasaur, charmander),
            "planta",
            PokemonSortOption.ORIGINAL_ORDER
        )

        assertEquals(listOf(bulbasaur), result)
    }

    @Test
    fun searchIsCaseAndAccentInsensitive() {
        val flabebe = pokemon(id = 4, name = "Flabébé", type = "Hada", level = 8)
        val result = PokemonListFilterSort.apply(
            listOf(flabebe),
            "  FLABEBE ",
            PokemonSortOption.ORIGINAL_ORDER
        )

        assertEquals(listOf(flabebe), result)
    }

    @Test
    fun emptyQueryReturnsEveryPokemonInOriginalOrder() {
        val team = listOf(pikachu, bulbasaur, charmander)

        val result = PokemonListFilterSort.apply(team, "   ", PokemonSortOption.ORIGINAL_ORDER)

        assertEquals(team, result)
    }

    @Test
    fun noMatchesReturnsEmptyList() {
        val result = PokemonListFilterSort.apply(
            listOf(pikachu, bulbasaur),
            "Mewtwo",
            PokemonSortOption.ORIGINAL_ORDER
        )

        assertEquals(emptyList<PokemonDto>(), result)
    }

    @Test
    fun originalOrderPreservesApiOrder() {
        val team = listOf(pikachu, bulbasaur, charmander)

        val result = PokemonListFilterSort.apply(team, "", PokemonSortOption.ORIGINAL_ORDER)

        assertSame(team, result)
    }

    @Test
    fun nameSortUsesNameThenId() {
        val sameNameHigherId = pokemon(id = 9, name = "Abra", type = "Psíquico", level = 7)
        val sameNameLowerId = pokemon(id = 4, name = "Abra", type = "Psíquico", level = 3)
        val team = listOf(pikachu, sameNameHigherId, charmander, sameNameLowerId)

        val result = PokemonListFilterSort.apply(team, "", PokemonSortOption.NAME_A_Z)

        assertEquals(listOf(sameNameLowerId, sameNameHigherId, charmander, pikachu), result)
    }

    @Test
    fun levelSortsUseNameAndThenIdAsTieBreakers() {
        val sameNameHigherId = pokemon(id = 8, name = "Abra", type = "Psíquico", level = 5)
        val sameNameLowerId = pokemon(id = 4, name = "Abra", type = "Psíquico", level = 5)
        val team = listOf(pikachu, charmander, sameNameHigherId, bulbasaur, sameNameLowerId)

        val ascending = PokemonListFilterSort.apply(team, "", PokemonSortOption.LEVEL_LOW_TO_HIGH)
        val descending = PokemonListFilterSort.apply(team, "", PokemonSortOption.LEVEL_HIGH_TO_LOW)

        assertEquals(listOf(sameNameLowerId, sameNameHigherId, bulbasaur, charmander, pikachu), ascending)
        assertEquals(listOf(pikachu, charmander, sameNameLowerId, sameNameHigherId, bulbasaur), descending)
    }

    private fun pokemon(id: Int, name: String, type: String, level: Int) = PokemonDto(
        id = id,
        user_id = 1,
        nombre = name,
        tipo = type,
        nivel = level,
        sprite_url = null
    )
}
