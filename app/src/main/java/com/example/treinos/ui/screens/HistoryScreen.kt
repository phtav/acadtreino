@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.treinos.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.treinos.model.WorkoutSession
import com.example.treinos.ui.HistoryUiState
import com.example.treinos.ui.components.EmptyView
import com.example.treinos.ui.components.ErrorView
import com.example.treinos.ui.components.LoadingView

/** Tela 4: histórico de treinos realizados (LazyColumn lendo o JSON salvo). */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onRetry: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Histórico de treinos") },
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
        }
    ) { padding ->
        val stateModifier = Modifier.padding(padding).fillMaxSize()
        when (state) {
            HistoryUiState.Loading -> LoadingView("Carregando histórico...", stateModifier)
            HistoryUiState.Empty -> EmptyView(
                title = "Nenhum treino realizado ainda",
                subtitle = "Conclua um treino e salve o feedback para vê-lo aqui.",
                modifier = stateModifier
            )
            is HistoryUiState.Error -> ErrorView(state.message, onRetry, stateModifier)
            is HistoryUiState.Success -> LazyColumn(
                modifier = stateModifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.sessions) { session -> SessionCard(session) }
            }
        }
    }
}

@Composable
private fun SessionCard(session: WorkoutSession) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(session.workoutName, style = MaterialTheme.typography.titleMedium)
            Text(session.date, style = MaterialTheme.typography.bodySmall)
            Text(
                "${session.doneCount} de ${session.totalCount} exercícios • ${session.totalLoadKg} kg levantados",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                "Dificuldade: ${session.difficulty}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            // String? tratada: só mostra se houver observação
            session.notes?.let { Text("Obs.: $it", style = MaterialTheme.typography.bodySmall) }
        }
    }
}
