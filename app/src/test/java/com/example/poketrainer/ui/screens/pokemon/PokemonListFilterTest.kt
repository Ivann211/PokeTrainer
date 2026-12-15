package com.example.poketrainer.ui.screens.pokemon

import com.example.poketrainer.data.remote.dto.PokemonDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonListFilterTest {

    private fun pokemon(
        id: Int,
        nombre: String,
        tipo: String,
        nivel: Int
    ) = PokemonDto(
        id = id,
        user_id = 1,
        nombre = nombre,
        tipo = tipo,
        nivel = nivel,
        sprite_url = null
    )

    private val sampleTeam = listOf(
        pokemon(id = 10, nombre = "Charizard", tipo = "fire, flying", nivel = 36),
        pokemon(id = 5, nombre = "Pikachu", tipo = "electric", nivel = 16),
        pokemon(id = 20, nombre = "Flabébé", tipo = "hada", nivel = 12),
        pokemon(id = 2, nombre = "Bulbasaur", tipo = "grass, poison", nivel = 16),
        pokemon(id = 15, nombre = "Abra", tipo = "psíquico", nivel = 20)
    )

    @Test
    fun `search by name returns matching pokemon`() {
        val result = PokemonListFilter.apply(sampleTeam, "pika", PokemonSortOption.ORIGINAL)
        assertEquals(listOf(5), result.map { it.id })
    }

    @Test
    fun `search by type returns matching pokemon`() {
        val result = PokemonListFilter.apply(sampleTeam, "flying", PokemonSortOption.ORIGINAL)
        assertEquals(listOf(10), result.map { it.id })
    }

    @Test
    fun `search is case-insensitive, accent-insensitive, and trims whitespace`() {
        val byAccentName = PokemonListFilter.apply(sampleTeam, "  FLABEBE  ", PokemonSortOption.ORIGINAL)
        assertEquals(listOf(20), byAccentName.map { it.id })

        val byAccentType = PokemonListFilter.apply(sampleTeam, "  PSÍQUICO ", PokemonSortOption.ORIGINAL)
        assertEquals(listOf(15), byAccentType.map { it.id })

        val byUnaccentedType = PokemonListFilter.apply(sampleTeam, "psiquico", PokemonSortOption.ORIGINAL)
        assertEquals(listOf(15), byUnaccentedType.map { it.id })
    }

    @Test
    fun `empty or blank query returns all loaded pokemon`() {
        val emptyResult = PokemonListFilter.apply(sampleTeam, "", PokemonSortOption.ORIGINAL)
        val blankResult = PokemonListFilter.apply(sampleTeam, "   ", PokemonSortOption.ORIGINAL)

        assertEquals(sampleTeam.map { it.id }, emptyResult.map { it.id })
        assertEquals(sampleTeam.map { it.id }, blankResult.map { it.id })
    }

    @Test
    fun `no matches returns empty list`() {
        val result = PokemonListFilter.apply(sampleTeam, "mewtwo", PokemonSortOption.ORIGINAL)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `original order preserves API order`() {
        val result = PokemonListFilter.apply(sampleTeam, "", PokemonSortOption.ORIGINAL)
        assertEquals(listOf(10, 5, 20, 2, 15), result.map { it.id })
    }

    @Test
    fun `name sorting orders alphabetically A-Z`() {
        val result = PokemonListFilter.apply(sampleTeam, "", PokemonSortOption.NAME_ASC)
        assertEquals(
            listOf("Abra", "Bulbasaur", "Charizard", "Flabébé", "Pikachu"),
            result.map { it.nombre }
        )
    }

    @Test
    fun `level descending sorts high to low`() {
        val result = PokemonListFilter.apply(sampleTeam, "", PokemonSortOption.LEVEL_DESC)
        assertEquals(listOf(10, 15, 2, 5, 20), result.map { it.id })
    }

    @Test
    fun `level ascending sorts low to high`() {
        val result = PokemonListFilter.apply(sampleTeam, "", PokemonSortOption.LEVEL_ASC)
        assertEquals(listOf(20, 2, 5, 15, 10), result.map { it.id })
    }

    @Test
    fun `tie-breaking uses name first then id deterministically`() {
        val tiedTeam = listOf(
            pokemon(id = 30, nombre = "Pikachu", tipo = "electric", nivel = 20),
            pokemon(id = 12, nombre = "Ábra", tipo = "psíquico", nivel = 20),
            pokemon(id = 8, nombre = "Pikachu", tipo = "electric", nivel = 20),
            pokemon(id = 25, nombre = "Bulbasaur", tipo = "grass", nivel = 20)
        )

        val levelDesc = PokemonListFilter.apply(tiedTeam, "", PokemonSortOption.LEVEL_DESC)
        assertEquals(listOf(12, 25, 8, 30), levelDesc.map { it.id })

        val levelAsc = PokemonListFilter.apply(tiedTeam, "", PokemonSortOption.LEVEL_ASC)
        assertEquals(listOf(12, 25, 8, 30), levelAsc.map { it.id })

        val nameAsc = PokemonListFilter.apply(tiedTeam, "", PokemonSortOption.NAME_ASC)
        assertEquals(listOf(12, 25, 8, 30), nameAsc.map { it.id })
    }
}
