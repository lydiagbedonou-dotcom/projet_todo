package com.example.todo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.todo.data.AppDatabase
import com.example.todo.databinding.ActivityTaskDetailBinding
import com.example.todo.model.Task
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Écran détail : affiche les informations complètes d'une tâche.
 * Permet aussi de supprimer la tâche ou d'ouvrir le formulaire de modification.
 */
class TaskDetailActivity : AppCompatActivity() {

    companion object {
        /** Clé utilisée pour passer l'id de la tâche à cet écran. */
        const val EXTRA_TASK_ID = "extra_task_id"
    }

    private lateinit var ui: ActivityTaskDetailBinding
    private val taskDao by lazy { AppDatabase.getInstance(this).taskDao() }
    private val dateFormat = SimpleDateFormat("dd MMM 'à' HH'h'mm", Locale.FRENCH)

    private var taskId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityTaskDetailBinding.inflate(layoutInflater)
        setContentView(ui.root)

        // Récupère l'id envoyé par MainActivity
        taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)
        if (taskId == -1L) {
            Toast.makeText(this, "Tâche introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        ui.btnDelete.setOnClickListener { deleteTask() }
        ui.btnEdit.setOnClickListener { openEditForm() }
    }

    override fun onResume() {
        super.onResume()
        // Recharge la tâche (utile quand on revient du formulaire après modification)
        loadTask()
    }

    /** Lit la tâche en base et met à jour l'écran. */
    private fun loadTask() {
        val task = taskDao.getById(taskId)
        if (task == null) {
            Toast.makeText(this, "Tâche introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        displayTask(task)
    }

    /** Affiche les données de la tâche dans les vues. */
    private fun displayTask(task: Task) {
        ui.detailTitle.text = task.title
        ui.detailStatus.text = Task.statusLabel(task.status)
        ui.detailDate.text = dateFormat.format(Date(task.endDateMillis))
        ui.detailDescription.text =
            if (task.description.isBlank()) "(Aucune description)" else task.description

        // Couleur du badge selon le statut
        val (bgColor, textColor) = when (task.status) {
            Task.STATUS_DONE -> "#D9EAD3" to "#38761D"
            Task.STATUS_IN_PROGRESS -> "#FFF2CC" to "#B45F06"
            else -> "#E8F0FE" to "#1F4E79"
        }
        ui.detailStatus.setBackgroundColor(android.graphics.Color.parseColor(bgColor))
        ui.detailStatus.setTextColor(android.graphics.Color.parseColor(textColor))
    }

    /** Supprime la tâche puis ferme l'écran détail. */
    private fun deleteTask() {
        taskDao.deleteById(taskId)
        Toast.makeText(this, "Tâche supprimée", Toast.LENGTH_SHORT).show()
        finish()
    }

    /** Ouvre le formulaire en mode édition (on passe l'id de la tâche). */
    private fun openEditForm() {
        val intent = Intent(this, TaskFormActivity::class.java)
        intent.putExtra(TaskFormActivity.EXTRA_TASK_ID, taskId)
        startActivity(intent)
    }
}
