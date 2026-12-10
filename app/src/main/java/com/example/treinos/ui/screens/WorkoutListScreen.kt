@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.treinos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.treinos.model.Workout
import com.example.treinos.ui.WorkoutsUiState
import com.example.treinos.ui.components.EmptyView
import com.example.treinos.ui.components.ErrorView
import com.example.treinos.ui.components.LoadingView

/** Tela 1: lista de treinos (LazyColumn) com busca e todos os estados da operação assíncrona. */
@Composable
fun WorkoutListScreen(
    state: WorkoutsUiState,
    query: String,
    simulateError: Boolean,
    onQueryChange: (String) -> Unit,
    onSimulateErrorChange: (Boolean) -> Unit,
    onRetry: () -> Unit,
    onWorkoutClick: (Workout) -> Unit,
    onOpenHistory: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meus treinos") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    TextButton(
                        onClick = onOpenHistory,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) { Text("Histórico") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Buscar treino") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Simular erro de carregamento (demonstração)",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = simulateError, onCheckedChange = onSimulateErrorChange)
            }

            val stateModifier = Modifier.weight(1f).fillMaxWidth()
            when (state) {
                WorkoutsUiState.Loading ->
                    LoadingView("Carregando treinos...", stateModifier)

                WorkoutsUiState.Empty ->
                    EmptyView(
                        title = "Nenhum treino cadastrado",
                        subtitle = "Quando houver treinos, eles aparecerão aqui.",
                        modifier = stateModifier
                    )

                is WorkoutsUiState.Error ->
                    ErrorView(state.message, onRetry, stateModifier)

                is WorkoutsUiState.Success -> {
                    val filtered = state.workouts.filter {
                        it.name.contains(query, ignoreCase = true) ||
                            it.focus.contains(query, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        EmptyView(
                            title = "Nenhum treino encontrado",
                            subtitle = "Tente buscar por outro nome ou grupo muscular.",
                            modifier = stateModifier
                        )
                    } else {
                        LazyColumn(
                            modifier = stateModifier,
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(filtered, key = { it.id }) { workout ->
                                WorkoutCard(workout = workout, onClick = { onWorkoutClick(workout) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutCard(workout: Workout, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = workout.name, style = MaterialTheme.typography.titleLarge)
            Text(
                text = workout.focus,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "${workout.exercises.size} exercícios • ${workout.durationMin} min",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
