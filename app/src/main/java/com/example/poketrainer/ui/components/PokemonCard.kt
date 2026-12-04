package com.example.poketrainer.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ElevatedCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.poketrainer.R

@Composable
fun PokemonCard(
    modifier: Modifier = Modifier
){
    ElevatedCard(
        modifier.size(12.dp)
    ) {

    }
}

@Preview
@Composable
fun PokemonCardPreview(){
    PokemonCard(Modifier.background(colorResource(R.color.pokemon_type_ice)))
}