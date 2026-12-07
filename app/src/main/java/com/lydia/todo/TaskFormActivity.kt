package com.lydia.todo

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lydia.todo.data.AppDatabase
import com.lydia.todo.databinding.ActivityTaskFormBinding
import com.lydia.todo.model.Task
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Écran formulaire : permet de créer une nouvelle tâche ou de modifier une tâche existante.
 *
 * - Mode création : aucun EXTRA_TASK_ID n'est passé.
 * - Mode édition  : EXTRA_TASK_ID contient l'id de la tâche à modifier.
 */
class TaskFormActivity : AppCompatActivity() {

    companion object {
        /** Clé utilisée pour passer l'id de la tâche à modifier. */
        const val EXTRA_TASK_ID = "extra_task_id"
    }

    private lateinit var ui: ActivityTaskFormBinding
    private val taskDao by lazy { AppDatabase.getInstance(this).taskDao() }
    private val dateFormat = SimpleDateFormat("dd MMM 'à' HH'h'mm", Locale.FRENCH)

    private var taskId: Long = -1L
    private var existingTask: Task? = null

    /** Date de fin choisie (en millisecondes). */
    private var selectedEndDateMillis: Long = System.currentTimeMillis()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityTaskFormBinding.inflate(layoutInflater)
        setContentView(ui.root)

        taskId = intent.getLongExtra(EXTRA_TASK_ID, -1L)

        setupStatusSpinner()
        setupDatePicker()
        setupSaveButton()

                if (isEditMode()) {
            ui.headerTitle.text = "Modifier la tâche"
            ui.btnSave.text = "Mettre à jour"
            loadTaskForEdition()
        } else {
            ui.headerTitle.text = "Nouvelle tâche"
            ui.btnSave.text = "Enregistrer"
            // Mode création : affiche la date par défaut
            ui.inputEndDate.setText(dateFormat.format(Date(selectedEndDateMillis)))
        }
    }

    private fun isEditMode(): Boolean = taskId != -1L

    /** Prépare le Spinner avec les statuts possibles. */
    private fun setupStatusSpinner() {
        val labels = Task.ALL_STATUSES.map { Task.statusLabel(it) }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        ui.spinnerStatus.adapter = adapter
    }

    /** Ouvre le sélecteur de date puis d'heure quand on clique sur le champ ou l'icône. */
    private fun setupDatePicker() {
        ui.inputEndDate.setOnClickListener { showDateTimePicker() }
        ui.btnPickDate.setOnClickListener { showDateTimePicker() }
    }

    /** Affiche un DatePicker puis un TimePicker, puis mémorise la date choisie. */
    private fun showDateTimePicker() {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedEndDateMillis }

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)

                        selectedEndDateMillis = calendar.timeInMillis
                        ui.inputEndDate.setText(dateFormat.format(Date(selectedEndDateMillis)))
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    /** En mode édition, pré-remplit le formulaire avec les données existantes. */
    private fun loadTaskForEdition() {
        val task = taskDao.getById(taskId)
        if (task == null) {
            Toast.makeText(this, "Tâche introuvable", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        existingTask = task

        ui.inputTitle.setText(task.title)
        ui.inputDescription.setText(task.description)
        selectedEndDateMillis = task.endDateMillis
        ui.inputEndDate.setText(dateFormat.format(Date(selectedEndDateMillis)))

        val statusIndex = Task.ALL_STATUSES.indexOf(task.status).coerceAtLeast(0)
        ui.spinnerStatus.setSelection(statusIndex)
    }

    /** Branche le bouton Enregistrer. */
    private fun setupSaveButton() {
        ui.btnSave.setOnClickListener { saveTask() }
    }

    /**
     * Lit le formulaire, puis crée ou met à jour la tâche en base.
     *
     * Le statut choisi dans le Spinner est enregistré ici :
     * - création  => insert avec ce statut
     * - édition   => update de la tâche (incluant le statut)
     * Après sauvegarde, on ferme l'écran ; l'écran précédent se rafraîchit
     * automatiquement dans son onResume() en rechargeant la base.
     */
    private fun saveTask() {
        val title = ui.inputTitle.text.toString().trim()
        val description = ui.inputDescription.text.toString().trim()
        val status = selectedStatus()

        if (title.isEmpty()) {
            Toast.makeText(this, "Le titre est obligatoire", Toast.LENGTH_SHORT).show()
            return
        }

        if (isEditMode()) {
            val current = existingTask ?: return
            val updatedTask = current.copy(
                title = title,
                description = description,
                endDateMillis = selectedEndDateMillis,
                status = status
            )
            // Mise à jour en base (titre, description, date, statut)
            taskDao.update(updatedTask)
        } else {
            val newTask = Task(
                title = title,
                description = description,
                endDateMillis = selectedEndDateMillis,
                status = status
            )
            // Insertion en base
            taskDao.insert(newTask)
        }

        Toast.makeText(this, "Tâche enregistrée", Toast.LENGTH_SHORT).show()
        finish() // retour à l'écran précédent (qui recharge la liste dans onResume)
    }

    /** Retourne le statut sélectionné dans le Spinner. */
    private fun selectedStatus(): String {
        val index = ui.spinnerStatus.selectedItemPosition
        return Task.ALL_STATUSES.getOrElse(index) { Task.STATUS_TODO }
    }
}
