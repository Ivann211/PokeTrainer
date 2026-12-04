package com.example.poketrainer.ui.screens.pokemon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.example.poketrainer.ui.PokemonFormUiState
import com.example.poketrainer.R
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePokemonScreen(
    state: PokemonFormUiState,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onCreate: () -> Unit,
    onBack: () -> Unit,
    onCreated: (Int) -> Unit
) {
    LaunchedEffect(state.savedPokemonId) {
        state.savedPokemonId?.let(onCreated)
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.capture_pokemon)) }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Cerrar") } }) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    PokemonSprite(spriteUrl = null, modifier = Modifier.weight(1f))
                    Column(Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.nombre.ifBlank { stringResource(R.string.pokemon_capture_preview) }, style = MaterialTheme.typography.titleLarge)
                        LevelBadge(level = state.nivel)
                    }
                }
            }
            OutlinedTextField(
                value = state.nombre, onValueChange = onNombreChange, modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.pokemon_name)) }, singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                isError = state.fieldErrors.containsKey("nombre"),
                supportingText = { state.fieldErrors["nombre"]?.let { Text(it) } }
            )
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Info, contentDescription = null)
                    Text(stringResource(R.string.pokemon_capture_tip))
                }
            }
            OutlinedTextField(
                value = state.tipo, onValueChange = onTipoChange, modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.pokemon_type)) }, singleLine = true,
                isError = state.fieldErrors.containsKey("tipo"),
                supportingText = { state.fieldErrors["tipo"]?.let { Text(it) } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("fire", "water", "grass", "electric", "dragon").forEach { type ->
                    SuggestionChip(onClick = { onTipoChange(type) }, label = { Text(type) })
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.pokemon_level))
                LevelBadge(level = state.nivel)
            }
            Slider(value = state.nivel.toFloat(), onValueChange = { onNivelChange(it.toInt()) }, valueRange = 1f..100f, steps = 98)
            state.fieldErrors["nivel"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = onCreate, enabled = !state.isSaving && state.savedPokemonId == null, modifier = Modifier.fillMaxWidth()) {
                if (state.isSaving) CircularProgressIndicator() else Text(stringResource(R.string.capture_button))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CreatePokemonScreenPreview() {
    CreatePokemonScreen(PokemonFormUiState(nombre = "Pikachu", tipo = "electric", nivel = 16), {}, {}, {}, {}, {}, {})
}
