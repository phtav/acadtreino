package com.example.treinos.ui

import com.example.treinos.model.Workout
import com.example.treinos.model.WorkoutSession

/** Estados da operação assíncrona de carregar os treinos. */
sealed interface WorkoutsUiState {
    data object Loading : WorkoutsUiState
    data object Empty : WorkoutsUiState
    data class Success(val workouts: List<Workout>) : WorkoutsUiState
    data class Error(val message: String) : WorkoutsUiState
}

/** Estados da operação assíncrona de carregar o histórico. */
sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Empty : HistoryUiState
    data class Success(val sessions: List<WorkoutSession>) : HistoryUiState
    data class Error(val message: String) : HistoryUiState
}

/** Estados da operação assíncrona de salvar o feedback do treino. */
sealed interface SaveUiState {
    data object Idle : SaveUiState
    data object Saving : SaveUiState
    data object Saved : SaveUiState
    data class Error(val message: String) : SaveUiState
}
