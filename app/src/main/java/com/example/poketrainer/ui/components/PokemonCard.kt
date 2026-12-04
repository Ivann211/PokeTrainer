package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.theme.*
import com.example.poketrainer.data.remote.dto.PokemonDto

@Composable
fun PokemonCard(
    pokemon: PokemonDto,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val firstType = pokemon.tipos.firstOrNull() ?: ""
    val typeColor = getTypeColor(firstType)
    val progress = (pokemon.nivel.coerceIn(0, 100)) / 100f

    ElevatedCard(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .background(
                            color = typeColor.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PokemonSprite(
                        spriteUrl = pokemon.sprite_url,
                        modifier = Modifier.size(72.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = pokemon.nombre,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pokemon.tipos.forEach { type ->
                            TypeChip(type = type)
                        }
                    }

                    LevelBadge(level = pokemon.nivel)
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun getTypeColor(type: String): Color {
    return when (type.lowercase()) {
        "fire" -> fireColor
        "water" -> waterColor
        "grass" -> grassColor
        "electric" -> electricColor
        "poison" -> poisonColor
        "normal" -> normalColor
        "psychic" -> psychicColor
        "ice" -> iceColor
        "fighting" -> fightingColor
        "ground" -> groundColor
        "flying" -> flyingColor
        "bug" -> bugColor
        "rock" -> rockColor
        "ghost" -> ghostColor
        "dragon" -> dragonColor
        "dark" -> darkColor
        "steel" -> steelColor
        "fairy" -> fairyColor
        else -> unknownTypeColor
    }
}
