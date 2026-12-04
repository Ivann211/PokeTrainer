package com.example.poketrainer.ui.components

import androidx.annotation.ColorRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R

@Composable
fun TypeChip(
    modifier: Modifier = Modifier,
    type: String
) {
    val color = colorResource(id = colorForType(type))

    Surface(
        modifier = modifier,
        color = color,
        contentColor = androidx.compose.ui.graphics.Color.White,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = type.replaceFirstChar { it.uppercase() },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@ColorRes
private fun colorForType(type: String): Int {
    return when (type.trim().lowercase()) {
        "normal" -> R.color.pokemon_type_normal
        "fire" -> R.color.pokemon_type_fire
        "water" -> R.color.pokemon_type_water
        "electric" -> R.color.pokemon_type_electric
        "grass" -> R.color.pokemon_type_grass
        "ice" -> R.color.pokemon_type_ice
        "fighting" -> R.color.pokemon_type_fighting
        "poison" -> R.color.pokemon_type_poison
        "ground" -> R.color.pokemon_type_ground
        "flying" -> R.color.pokemon_type_flying
        "psychic" -> R.color.pokemon_type_psychic
        "bug" -> R.color.pokemon_type_bug
        "rock" -> R.color.pokemon_type_rock
        "ghost" -> R.color.pokemon_type_ghost
        "dragon" -> R.color.pokemon_type_dragon
        "dark" -> R.color.pokemon_type_dark
        "steel" -> R.color.pokemon_type_steel
        "fairy" -> R.color.pokemon_type_fairy
        else -> R.color.pokemon_type_unknown
    }
}

@Preview
@Composable
fun TypeChipPreview(){
    TypeChip(Modifier.fillMaxSize().background(colorResource(R.color.pokemon_type_ice)),"Normal")
}