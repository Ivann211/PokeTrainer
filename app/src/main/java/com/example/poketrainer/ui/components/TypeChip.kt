package com.example.poketrainer.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.theme.*

@Composable
fun TypeChip(
    type: String,
    modifier: Modifier = Modifier
) {
    val normalizedType = type.lowercase()

    val typeColor = when (normalizedType) {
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

    val textColor = when (normalizedType) {
        "electric", "ice", "ground", "steel", "fairy" -> Color.Black
        else -> Color.White
    }

    val typeLabel = when (normalizedType) {
        "fire" -> "Fuego"
        "water" -> "Agua"
        "grass" -> "Planta"
        "electric" -> "Eléctrico"
        "poison" -> "Veneno"
        "normal" -> "Normal"
        "psychic" -> "Psíquico"
        "ice" -> "Hielo"
        "fighting" -> "Lucha"
        "ground" -> "Tierra"
        "flying" -> "Volador"
        "bug" -> "Bicho"
        "rock" -> "Roca"
        "ghost" -> "Fantasma"
        "dragon" -> "Dragón"
        "dark" -> "Siniestro"
        "steel" -> "Acero"
        "fairy" -> "Hada"
        else -> type
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = typeColor
    ) {
        Text(
            text = typeLabel,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 5.dp
            )
        )
    }
}
