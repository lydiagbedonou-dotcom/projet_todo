package com.example.todo.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.todo.model.Task

/**
 * DAO (Data Access Object) : contient les requêtes SQL pour la table "tasks".
 * Room génère automatiquement le code à partir de ces annotations.
 */
@Dao
interface TaskDao {

    /** Récupère toutes les tâches, triées par date de fin. */
    @Query("SELECT * FROM tasks ORDER BY endDateMillis ASC")
    fun getAll(): List<Task>

    /** Récupère une tâche par son identifiant (ou null si elle n'existe pas). */
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    fun getById(id: Long): Task?

    /** Insère une nouvelle tâche et retourne son id généré. */
    @Insert
    fun insert(task: Task): Long

    /** Met à jour tous les champs d'une tâche (utilisé par le formulaire). */
    @Update
    fun update(task: Task)

    /**
     * Met à jour UNIQUEMENT le statut d'une tâche.
     * C'est la fonction centrale du flux "changement de statut".
     */
    @Query("UPDATE tasks SET status = :newStatus WHERE id = :taskId")
    fun updateStatus(taskId: Long, newStatus: String)

    /** Supprime une tâche. */
    @Query("DELETE FROM tasks WHERE id = :taskId")
    fun deleteById(taskId: Long)
}
