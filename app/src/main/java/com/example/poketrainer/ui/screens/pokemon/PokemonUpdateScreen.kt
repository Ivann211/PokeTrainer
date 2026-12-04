package com.example.poketrainer.ui.pokemon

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poketrainer.ui.PokemonFormUiState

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
                title = { Text("Editar Pokémon") },
                navigationIcon = {
                    TextButton(onClick = ::requestBack) {
                        Text("Cerrar")
                    }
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

                    OutlinedTextField(
                        value = state.nombre,
                        onValueChange = onNombreChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nombre") },
                        singleLine = true,
                        isError = state.fieldErrors.containsKey("nombre"),
                        supportingText = {
                            state.fieldErrors["nombre"]?.let { Text(it) }
                        }
                    )

                    OutlinedTextField(
                        value = state.tipo,
                        onValueChange = onTipoChange,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Tipo") },
                        singleLine = true,
                        isError = state.fieldErrors.containsKey("tipo"),
                        supportingText = {
                            state.fieldErrors["tipo"]?.let { Text(it) }
                        }
                    )

                    Text("Nivel: ${state.original?.nivel ?: state.nivel}")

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
                        ) { Text("−1") }

                        OutlinedButton(
                            onClick = { onNivelChange(state.nivel + 1) },
                            enabled = state.nivel < 100
                        ) { Text("+1") }

                        OutlinedButton(
                            onClick = { onNivelChange(state.nivel + 5) },
                            enabled = state.nivel <= 95
                        ) { Text("+5") }
                    }

                    if (state.hasChanges) {
                        Text("Hay cambios sin guardar.")
                    }

                    Button(
                        onClick = onSave,
                        enabled = state.hasChanges && !state.isSaving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (state.isSaving) "Guardando…" else "Guardar cambios")
                    }
                }
            }
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("¿Descartar cambios?") },
            text = { Text("Perderás los cambios que no hayas guardado.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    }
                ) {
                    Text("Descartar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Seguir editando")
                }
            }
        )
    }
}