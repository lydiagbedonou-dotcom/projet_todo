package com.example.todo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todo.adapter.TaskAdapter
import com.example.todo.data.AppDatabase
import com.example.todo.databinding.ActivityMainBinding
import com.example.todo.model.Task

/**
 * Écran principal : affiche la liste des tâches.
 *
 * Rôle de cet écran :
 * - afficher les tâches dans une RecyclerView
 * - ajouter rapidement une tâche (titre seulement)
 * - cocher/décocher une tâche (mise à jour du statut)
 * - supprimer une tâche
 * - ouvrir le détail ou le formulaire
 */
class MainActivity : AppCompatActivity() {

    private lateinit var ui: ActivityMainBinding
    private lateinit var adapter: TaskAdapter

    // Accès au DAO (requêtes sur la table tasks)
    private val taskDao by lazy { AppDatabase.getInstance(this).taskDao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityMainBinding.inflate(layoutInflater)
        setContentView(ui.root)

        setupRecyclerView()
        setupActions()
        loadTasks()
    }

    override fun onResume() {
        super.onResume()
        // À chaque retour sur cet écran, on recharge la liste depuis la base.
        // Cela garantit que les ajouts/modifications faits dans les autres écrans
        // sont visibles.
        loadTasks()
    }

    /** Configure la RecyclerView : layout manager + adapter + callbacks. */
    private fun setupRecyclerView() {
        adapter = TaskAdapter(
            onItemClick = { task -> openTaskDetail(task.id) },
            onStatusChanged = { task, isChecked -> onTaskChecked(task, isChecked) },
            onDeleteClick = { task -> deleteTask(task) }
        )
        ui.recyclerTasks.layoutManager = LinearLayoutManager(this)
        ui.recyclerTasks.adapter = adapter
    }

    /** Branche les boutons de l'écran. */
    private fun setupActions() {
        ui.btnAdd.setOnClickListener { addQuickTask() }
        ui.fabAdd.setOnClickListener { openTaskFormForCreation() }
    }

    /** Charge toutes les tâches depuis la base et les affiche. */
    private fun loadTasks() {
        val tasks = taskDao.getAll()
        adapter.submitList(tasks)
    }

    /** Ajout rapide : crée une tâche avec juste un titre. */
    private fun addQuickTask() {
        val title = ui.inputTaskTitle.text.toString().trim()
        if (title.isEmpty()) {
            Toast.makeText(this, "Saisis un titre", Toast.LENGTH_SHORT).show()
            return
        }

        val newTask = Task(
            title = title,
            description = "",
            endDateMillis = System.currentTimeMillis(),
            status = Task.STATUS_TODO
        )
        taskDao.insert(newTask)
        ui.inputTaskTitle.text.clear()
        loadTasks() // rafraîchit l'UI
    }

    /**
     * Appelé quand l'utilisateur coche ou décoche la case d'une tâche.
     * Point d'entrée du flux "changement de statut depuis la liste".
     */
    private fun onTaskChecked(task: Task, isChecked: Boolean) {
        val newStatus = if (isChecked) Task.STATUS_DONE else Task.STATUS_TODO
        updateTaskStatus(task.id, newStatus)
    }

    /**
     * FLUX DE MISE À JOUR DU STATUT (fonction centrale, réutilisable).
     *
     * 1) Mise à jour en base de données
     * 2) Rafraîchissement de l'UI (la liste est rechargée => case + titre barré à jour)
     */
    fun updateTaskStatus(taskId: Long, newStatus: String) {
        // 1) Mise à jour en base
        taskDao.updateStatus(taskId, newStatus)

        // 2) Rafraîchissement de l'UI
        loadTasks()
    }

    /** Supprime une tâche puis rafraîchit la liste. */
    private fun deleteTask(task: Task) {
        taskDao.deleteById(task.id)
        loadTasks()
    }

    /** Ouvre l'écran détail en passant l'id de la tâche. */
    private fun openTaskDetail(taskId: Long) {
        val intent = Intent(this, TaskDetailActivity::class.java)
        intent.putExtra(TaskDetailActivity.EXTRA_TASK_ID, taskId)
        startActivity(intent)
    }

    /** Ouvre le formulaire en mode création (sans id). */
    private fun openTaskFormForCreation() {
        val intent = Intent(this, TaskFormActivity::class.java)
        startActivity(intent)
    }
}
