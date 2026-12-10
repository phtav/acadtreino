@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.treinos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.treinos.model.Exercise
import com.example.treinos.ui.WorkoutsUiState
import com.example.treinos.ui.components.WorkoutLoader

/** Tela 2: detalhes do treino com checklist de exercícios (LazyColumn) e progresso. */
@Composable
fun WorkoutDetailScreen(
    state: WorkoutsUiState,
    workoutId: Int,
    doneIds: Set<Int>,
    onToggle: (exerciseId: Int, done: Boolean) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onFinish: (doneCount: Int) -> Unit
) {
    WorkoutLoader(state = state, workoutId = workoutId, onRetry = onRetry) { workout ->
        val total = workout.exercises.size
        val done = workout.exercises.count { it.id in doneIds }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Detalhes do treino") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            },
            bottomBar = {
                Button(
                    onClick = { onFinish(done) },
                    enabled = total > 0 && done == total,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) { Text("Concluir treino") }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(workout.name, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "${workout.focus} • ${workout.durationMin} min",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        // Campo opcional: só aparece se existir
                        workout.description?.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodyMedium)
                        }
                        Text(
                            text = "$done de $total exercícios concluídos",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                        LinearProgressIndicator(
                            progress = { if (total == 0) 0f else done.toFloat() / total },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                items(workout.exercises, key = { it.id }) { exercise ->
                    ExerciseItem(
                        exercise = exercise,
                        done = exercise.id in doneIds,
                        onCheckedChange = { onToggle(exercise.id, it) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ExerciseItem(
    exercise: Exercise,
    done: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium)
                Text("${exercise.sets} séries × ${exercise.reps}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    // Int? tratado com ?.let e operador elvis
                    text = exercise.loadKg?.let { "$it kg" } ?: "Peso corporal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                // String? tratada: só mostra se houver observação
                exercise.notes?.takeIf { it.isNotBlank() }?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall)
                }
            }
            Checkbox(checked = done, onCheckedChange = onCheckedChange)
        }
    }
}
