@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.treinos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.treinos.model.Workout
import com.example.treinos.model.totalLoadKg
import com.example.treinos.ui.SaveUiState
import com.example.treinos.ui.WorkoutsUiState
import com.example.treinos.ui.components.WorkoutLoader

/** Tela 3: resumo do treino concluído + feedback (salvo de forma assíncrona). */
@Composable
fun WorkoutSummaryScreen(
    state: WorkoutsUiState,
    workoutId: Int,
    doneCount: Int,
    saveState: SaveUiState,
    onSave: (workout: Workout, difficulty: String, notes: String?) -> Unit,
    onRetry: () -> Unit,
    onHome: () -> Unit,
    onHistory: () -> Unit
) {
    WorkoutLoader(state = state, workoutId = workoutId, onRetry = onRetry) { workout ->
        var difficulty by rememberSaveable { mutableStateOf<String?>(null) }
        var notes by rememberSaveable { mutableStateOf("") }
        val saving = saveState is SaveUiState.Saving
        val saved = saveState is SaveUiState.Saved
        val inputsEnabled = !saving && !saved

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Treino concluído! 🎉") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("${workout.name} • ${workout.focus}", style = MaterialTheme.typography.titleLarge)
                Text(
                    "$doneCount de ${workout.exercises.size} exercícios • ${workout.durationMin} min",
                    style = MaterialTheme.typography.bodyLarge
                )
                val load = workout.totalLoadKg()
                Text(
                    text = if (load > 0) "Carga total levantada: $load kg" else "Treino sem carga registrada",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                HorizontalDivider()
                Text("Como foi o treino?", style = MaterialTheme.typography.titleMedium)

                listOf("Fácil", "Médio", "Difícil").forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = difficulty == option,
                                enabled = inputsEnabled,
                                onClick = { difficulty = option },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = difficulty == option,
                            onClick = null,
                            enabled = inputsEnabled
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(option)
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Observações (opcional)") },
                    enabled = inputsEnabled,
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

                // Feedback para cada estado da operação assíncrona de salvar
                when (saveState) {
                    SaveUiState.Idle -> Unit
                    SaveUiState.Saving -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                        Spacer(Modifier.width(12.dp))
                        Text("Salvando feedback...")
                    }
                    SaveUiState.Saved -> Text(
                        "Feedback salvo com sucesso!",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    is SaveUiState.Error -> Text(
                        saveState.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                if (saved) {
                    Button(onClick = onHistory, modifier = Modifier.fillMaxWidth()) {
                        Text("Ver histórico")
                    }
                } else {
                    Button(
                        onClick = {
                            difficulty?.let {
                                onSave(workout, it, notes.trim().takeIf { n -> n.isNotEmpty() })
                            }
                        },
                        enabled = difficulty != null && !saving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (saveState is SaveUiState.Error) "Tentar novamente" else "Salvar feedback")
                    }
                }
                OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                    Text("Voltar aos treinos")
                }
            }
        }
    }
}
