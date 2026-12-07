package com.example.todo.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Modèle d'une tâche.
 *
 * @Entity => Room crée une table SQLite "tasks" avec ces colonnes.
 * Chaque champ devient une colonne ; "id" est la clé primaire auto-générée.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    /** Date de fin stockée en millisecondes (format facile à sauvegarder en base). */
    val endDateMillis: Long,
    /** Statut : "todo", "in_progress" ou "done". */
    val status: String = STATUS_TODO
) {
    companion object {
        const val STATUS_TODO = "todo"
        const val STATUS_IN_PROGRESS = "in_progress"
        const val STATUS_DONE = "done"

        /** Liste utilisée par le Spinner du formulaire. */
        val ALL_STATUSES = listOf(STATUS_TODO, STATUS_IN_PROGRESS, STATUS_DONE)

        /** Transforme le statut technique en texte lisible pour l'écran. */
        fun statusLabel(status: String): String = when (status) {
            STATUS_IN_PROGRESS -> "in progress"
            STATUS_DONE -> "done"
            else -> "todo"
        }
    }

    /** Indique si la tâche est terminée (utile pour cocher la case / barrer le titre). */
    fun isDone(): Boolean = status == STATUS_DONE
}
