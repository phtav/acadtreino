package com.example.treinos.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.treinos.model.Workout
import com.example.treinos.ui.WorkoutsUiState

/** Estado "carregando". */
@Composable
fun LoadingView(message: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(48.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/** Estado "erro", com botão para tentar novamente. */
@Composable
fun ErrorView(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Ops! Algo deu errado",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = onRetry) { Text("Tentar novamente") }
        }
    }
}

/** Estado "lista vazia". [subtitle] é opcional. */
@Composable
fun EmptyView(title: String, subtitle: String? = null, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Resolve o treino pelo id tratando todos os estados da operação assíncrona
 * (loading, erro, vazio, não encontrado) antes de mostrar o [content].
 */
@Composable
fun WorkoutLoader(
    state: WorkoutsUiState,
    workoutId: Int,
    onRetry: () -> Unit,
    content: @Composable (Workout) -> Unit
) {
    when (state) {
        WorkoutsUiState.Loading ->
            LoadingView("Carregando treino...", Modifier.fillMaxSize())

        WorkoutsUiState.Empty ->
            EmptyView("Nenhum treino disponível", modifier = Modifier.fillMaxSize())

        is WorkoutsUiState.Error ->
            ErrorView(state.message, onRetry, Modifier.fillMaxSize())

        is WorkoutsUiState.Success -> {
            val workout = state.workouts.firstOrNull { it.id == workoutId }
            if (workout == null) {
                EmptyView("Treino não encontrado", modifier = Modifier.fillMaxSize())
            } else {
                content(workout)
            }
        }
    }
}
