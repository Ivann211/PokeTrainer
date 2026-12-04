package com.example.poketrainer.ui.screens.pokemon

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.stringResource
import com.example.poketrainer.R
import com.example.poketrainer.ui.PokemonFormUiState
import com.example.poketrainer.ui.components.LevelBadge
import com.example.poketrainer.ui.components.PokemonSprite
import com.example.poketrainer.ui.components.TypeChip

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonUpdateScreen(
    state: PokemonFormUiState,
    onNombreChange: (String) -> Unit,
    onTipoChange: (String) -> Unit,
    onNivelChange: (Int) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    var showDiscardDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = state.hasChanges) {
        showDiscardDialog = true
    }

    fun requestBack() {
        if (state.hasChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pokemon_update_title)) },
                navigationIcon = {
                    IconButton(onClick = ::requestBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Cerrar") }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (state.errorMessage != null) {
                        Text(
                            text = state.errorMessage,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            PokemonSprite(state.original?.sprite_url, Modifier.weight(1f))
                            Column(Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(state.nombre, style = MaterialTheme.typography.titleLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { state.tipo.split(",").map(String::trim).filter(String::isNotBlank).forEach { TypeChip(it) } }
                                LevelBadge(state.nivel)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = state.nombre,
                        onValueChange = onNombreChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.common_name)) },
                        singleLine = true,
                        isError = state.fieldErrors.containsKey("nombre"),
                        supportingText = {
                            val error = state.fieldErrors["nombre"]
                            if (error != null) Text(error)
                            else if (state.original?.nombre != state.nombre) Text(stringResource(R.string.pokemon_modified))
                        }
                    )

                    OutlinedTextField(
                        value = state.tipo,
                        onValueChange = onTipoChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(stringResource(R.string.pokemon_type)) },
                        singleLine = true,
                        isError = state.fieldErrors.containsKey("tipo"),
                        supportingText = {
                            val error = state.fieldErrors["tipo"]
                            if (error != null) Text(error)
                            else if (state.original?.tipo != state.tipo) Text(stringResource(R.string.pokemon_modified))
                        }
                    )

                    Text(stringResource(R.string.pokemon_level_change, state.original?.nivel ?: state.nivel, state.nivel))
                    LevelBadge(state.nivel)

                    Slider(
                        value = state.nivel.toFloat(),
                        onValueChange = { onNivelChange(it.toInt()) },
                        valueRange = 1f..100f,
                        steps = 98
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onNivelChange(state.nivel - 1) },
                            enabled = state.nivel > 1
                        ) { Text(stringResource(R.string.pokemon_level_down_one)) }

                        OutlinedButton(
                            onClick = { onNivelChange(state.nivel + 1) },
                            enabled = state.nivel < 100
                        ) { Text(stringResource(R.string.pokemon_level_up_one)) }

                        OutlinedButton(
                            onClick = { onNivelChange(state.nivel + 5) },
                            enabled = state.nivel <= 95
                        ) { Text(stringResource(R.string.pokemon_level_up_five)) }
                    }

                    if (state.hasChanges) {
                        val changes = listOf(state.original?.nombre != state.nombre, state.original?.tipo != state.tipo, state.original?.nivel != state.nivel).count { it }
                        Text(stringResource(R.string.pokemon_unsaved_changes, changes))
                    }

                    Button(
                        onClick = onSave,
                        enabled = state.hasChanges && !state.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(if (state.isSaving) R.string.common_saving else R.string.common_save_changes))
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.pokemon_discard_title)) },
            text = { Text(stringResource(R.string.pokemon_discard_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text(stringResource(R.string.pokemon_discard))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.pokemon_keep_editing))
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PokemonUpdateScreenPreview() {
    PokemonUpdateScreen(PokemonFormUiState(nombre = "Pikachu", tipo = "electric", nivel = 16, hasChanges = true), {}, {}, {}, {}, {})
}
