package com.example.treinos.model

import kotlinx.serialization.Serializable

/** Exercício de um treino. [loadKg] e [notes] são opcionais (null = não informado). */
@Serializable
data class Exercise(
    val id: Int,
    val name: String,
    val sets: Int,
    val reps: String,
    val loadKg: Int? = null,
    val notes: String? = null
)

/** Treino (ex.: Treino A). [description] é opcional. */
@Serializable
data class Workout(
    val id: Int,
    val name: String,
    val focus: String,
    val durationMin: Int,
    val description: String? = null,
    val exercises: List<Exercise>
)

/** Treino realizado e salvo no histórico (serializado em JSON no armazenamento interno). */
@Serializable
data class WorkoutSession(
    val workoutId: Int,
    val workoutName: String,
    val date: String,
    val doneCount: Int,
    val totalCount: Int,
    val totalLoadKg: Int,
    val difficulty: String,
    val notes: String? = null
)

/**
 * Carga total = kg × séries × repetições.
 * Ignora exercícios sem carga (null) ou com repetições não numéricas (ex.: "40s").
 */
fun Workout.totalLoadKg(): Int {
    var total = 0
    for (exercise in exercises) {
        val kg = exercise.loadKg ?: continue
        val reps = exercise.reps.toIntOrNull() ?: continue
        total += kg * exercise.sets * reps
    }
    return total
}
