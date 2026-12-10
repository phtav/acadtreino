package com.example.treinos.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.treinos.data.WorkoutRepository
import com.example.treinos.model.Workout
import com.example.treinos.model.WorkoutSession
import com.example.treinos.model.totalLoadKg
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Guarda o estado da interface e responde às ações do usuário. */
class WorkoutsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorkoutRepository(application.applicationContext)

    private val _workoutsState = MutableStateFlow<WorkoutsUiState>(WorkoutsUiState.Loading)
    val workoutsState: StateFlow<WorkoutsUiState> = _workoutsState.asStateFlow()

    private val _historyState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val historyState: StateFlow<HistoryUiState> = _historyState.asStateFlow()

    private val _saveState = MutableStateFlow<SaveUiState>(SaveUiState.Idle)
    val saveState: StateFlow<SaveUiState> = _saveState.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Apenas para demonstração do estado de erro. */
    private val _simulateError = MutableStateFlow(false)
    val simulateError: StateFlow<Boolean> = _simulateError.asStateFlow()

    /** workoutId -> ids dos exercícios já concluídos. */
    private val _progress = MutableStateFlow<Map<Int, Set<Int>>>(emptyMap())
    val progress: StateFlow<Map<Int, Set<Int>>> = _progress.asStateFlow()

    private var loadJob: Job? = null
    private var historyJob: Job? = null

    init {
        loadWorkouts()
    }

    fun loadWorkouts() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _workoutsState.value = WorkoutsUiState.Loading
            _workoutsState.value = try {
                val workouts = repository.loadWorkouts(simulateFailure = _simulateError.value)
                if (workouts.isEmpty()) WorkoutsUiState.Empty else WorkoutsUiState.Success(workouts)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                WorkoutsUiState.Error(e.message ?: "Não foi possível carregar os treinos.")
            }
        }
    }

    fun loadHistory() {
        historyJob?.cancel()
        historyJob = viewModelScope.launch {
            _historyState.value = HistoryUiState.Loading
            _historyState.value = try {
                val sessions = repository.loadHistory()
                if (sessions.isEmpty()) HistoryUiState.Empty else HistoryUiState.Success(sessions)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                HistoryUiState.Error(e.message ?: "Não foi possível carregar o histórico.")
            }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun onSimulateErrorChange(enabled: Boolean) {
        _simulateError.value = enabled
        loadWorkouts()
    }

    fun setExerciseDone(workoutId: Int, exerciseId: Int, done: Boolean) {
        val current = _progress.value[workoutId].orEmpty()
        val updated = if (done) current + exerciseId else current - exerciseId
        _progress.value = _progress.value + (workoutId to updated)
    }

    fun resetSaveState() {
        _saveState.value = SaveUiState.Idle
    }

    fun finishWorkout(workoutId: Int) {
        _progress.value = _progress.value - workoutId
        _saveState.value = SaveUiState.Idle
    }

    fun saveFeedback(workout: Workout, doneCount: Int, difficulty: String, notes: String?) {
        viewModelScope.launch {
            _saveState.value = SaveUiState.Saving
            val session = WorkoutSession(
                workoutId = workout.id,
                workoutName = workout.name,
                date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR")).format(Date()),
                doneCount = doneCount,
                totalCount = workout.exercises.size,
                totalLoadKg = workout.totalLoadKg(),
                difficulty = difficulty,
                notes = notes?.trim()?.takeIf { it.isNotEmpty() }
            )
            _saveState.value = try {
                repository.saveSession(session)
                SaveUiState.Saved
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SaveUiState.Error(e.message ?: "Não foi possível salvar o feedback.")
            }
        }
    }
}
