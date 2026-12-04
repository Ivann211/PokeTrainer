package com.example.poketrainer.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R

@Composable
fun PokemonSprite(
    spriteUrl: String?,
    modifier: Modifier = Modifier
) {
    if (spriteUrl.isNullOrBlank()) {
        PokeballPlaceholder(modifier)
    } else {
        SubcomposeAsyncImage(
            model = spriteUrl,
            contentDescription = stringResource(R.string.pokemon_image_description),
            modifier = modifier,
            contentScale = ContentScale.Fit,
            loading = {
                PokeballPlaceholder(Modifier.fillMaxSize())
            },
            error = {
                PokeballPlaceholder(Modifier.fillMaxSize())
            }
        )
    }
}

@Composable
private fun PokeballPlaceholder(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension * 0.4f

        // Cuerpo gris de la Pokébola
        drawCircle(
            color = Color(0xFFE0E0E0),
            radius = radius,
            center = center
        )

        // Línea del centro
        drawLine(
            color = Color(0xFF757575),
            start = Offset(center.x - radius, center.y),
            end = Offset(center.x + radius, center.y),
            strokeWidth = 3f
        )

        // Contorno
        drawCircle(
            color = Color(0xFF757575),
            radius = radius,
            center = center,
            style = Stroke(
                width = 3f,
                pathEffect = PathEffect.dashPathEffect(
                    floatArrayOf(8f, 6f)
                )
            )
        )

        // Botón del centro
        drawCircle(
            color = Color(0xFFE0E0E0),
            radius = radius * 0.2f,
            center = center
        )

        drawCircle(
            color = Color(0xFF757575),
            radius = radius * 0.2f,
            center = center,
            style = Stroke(width = 3f)
        )
    }
}
