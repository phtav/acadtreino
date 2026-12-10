package com.example.treinos.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.treinos.ui.WorkoutsViewModel
import com.example.treinos.ui.screens.HistoryScreen
import com.example.treinos.ui.screens.WorkoutDetailScreen
import com.example.treinos.ui.screens.WorkoutListScreen
import com.example.treinos.ui.screens.WorkoutSummaryScreen
import kotlinx.serialization.Serializable

// Chaves de navegação (Navigation 3): serializáveis, para o back stack sobreviver a rotação/processo.
@Serializable
data object WorkoutListKey : NavKey

@Serializable
data class WorkoutDetailKey(val workoutId: Int) : NavKey

@Serializable
data class WorkoutSummaryKey(val workoutId: Int, val doneCount: Int) : NavKey

@Serializable
data object HistoryKey : NavKey

@Composable
fun AppNavigation(viewModel: WorkoutsViewModel = viewModel()) {
    val backStack = rememberNavBackStack(WorkoutListKey)

    val workoutsState by viewModel.workoutsState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val simulateError by viewModel.simulateError.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {

            entry<WorkoutListKey> {
                WorkoutListScreen(
                    state = workoutsState,
                    query = query,
                    simulateError = simulateError,
                    onQueryChange = viewModel::onQueryChange,
                    onSimulateErrorChange = viewModel::onSimulateErrorChange,
                    onRetry = viewModel::loadWorkouts,
                    onWorkoutClick = { backStack.add(WorkoutDetailKey(it.id)) },
                    onOpenHistory = { backStack.add(HistoryKey) }
                )
            }

            entry<WorkoutDetailKey> { key ->
                WorkoutDetailScreen(
                    state = workoutsState,
                    workoutId = key.workoutId,
                    doneIds = progress[key.workoutId].orEmpty(),
                    onToggle = { exerciseId, done ->
                        viewModel.setExerciseDone(key.workoutId, exerciseId, done)
                    },
                    onRetry = viewModel::loadWorkouts,
                    onBack = { backStack.removeLastOrNull() },
                    onFinish = { doneCount ->
                        viewModel.resetSaveState()
                        backStack.add(WorkoutSummaryKey(key.workoutId, doneCount))
                    }
                )
            }

            entry<WorkoutSummaryKey> { key ->
                WorkoutSummaryScreen(
                    state = workoutsState,
                    workoutId = key.workoutId,
                    doneCount = key.doneCount,
                    saveState = saveState,
                    onSave = { workout, difficulty, notes ->
                        viewModel.saveFeedback(workout, key.doneCount, difficulty, notes)
                    },
                    onRetry = viewModel::loadWorkouts,
                    onHome = {
                        viewModel.finishWorkout(key.workoutId)
                        backStack.clear()
                        backStack.add(WorkoutListKey)
                    },
                    onHistory = {
                        viewModel.finishWorkout(key.workoutId)
                        backStack.clear()
                        backStack.add(WorkoutListKey)
                        backStack.add(HistoryKey)
                    }
                )
            }

            entry<HistoryKey> {
                LaunchedEffect(Unit) { viewModel.loadHistory() }
                HistoryScreen(
                    state = historyState,
                    onRetry = viewModel::loadHistory,
                    onBack = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}
