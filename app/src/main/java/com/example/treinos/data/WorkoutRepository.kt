package com.example.treinos.data

import android.content.Context
import com.example.treinos.model.Workout
import com.example.treinos.model.WorkoutSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.IOException

/**
 * Fonte de dados do app (sem API e sem chaves):
 *  - treinos: arquivo JSON em assets, desserializado com kotlinx.serialization;
 *  - histórico: arquivo JSON no armazenamento interno do app, serializado com kotlinx.serialization.
 * Todas as operações são suspend e rodam em Dispatchers.IO.
 */
class WorkoutRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        encodeDefaults = true
    }

    private val historyMutex = Mutex()
    private val historyFile: File
        get() = File(context.filesDir, HISTORY_FILE_NAME)

    suspend fun loadWorkouts(simulateFailure: Boolean = false): List<Workout> =
        withContext(Dispatchers.IO) {
            delay(FAKE_LATENCY_MS) // simula o tempo de uma consulta real
            if (simulateFailure) throw IOException("Falha simulada ao carregar os treinos.")
            val text = context.assets.open(WORKOUTS_ASSET).bufferedReader().use { it.readText() }
            json.decodeFromString(ListSerializer(Workout.serializer()), text)
        }

    suspend fun loadHistory(): List<WorkoutSession> =
        withContext(Dispatchers.IO) {
            delay(FAKE_LATENCY_MS / 2)
            historyMutex.withLock { readHistory() }.reversed() // mais recentes primeiro
        }

    suspend fun saveSession(session: WorkoutSession) {
        withContext(Dispatchers.IO) {
            delay(FAKE_LATENCY_MS / 2)
            historyMutex.withLock {
                val updated = readHistory() + session
                historyFile.writeText(
                    json.encodeToString(ListSerializer(WorkoutSession.serializer()), updated)
                )
            }
        }
    }

    private fun readHistory(): List<WorkoutSession> {
        val file = historyFile
        if (!file.exists()) return emptyList()
        val text = file.readText()
        if (text.isBlank()) return emptyList()
        return json.decodeFromString(ListSerializer(WorkoutSession.serializer()), text)
    }

    private companion object {
        const val WORKOUTS_ASSET = "workouts.json"
        const val HISTORY_FILE_NAME = "history.json"
        const val FAKE_LATENCY_MS = 1200L
    }
}
