package com.lydia.todo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.lydia.todo.data.AppDatabase
import com.lydia.todo.databinding.ActivityTaskDetailBinding
import com.lydia.todo.model.Task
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

        // Badge coloré selon le statut
        val (bgRes, textRes) = when (task.status) {
            Task.STATUS_DONE -> R.drawable.bg_badge_done to R.color.status_done_text
            Task.STATUS_IN_PROGRESS -> R.drawable.bg_badge_progress to R.color.status_progress_text
            else -> R.drawable.bg_badge_todo to R.color.status_todo_text
        }
        ui.detailStatus.setBackgroundResource(bgRes)
        ui.detailStatus.setTextColor(ContextCompat.getColor(this, textRes))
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
