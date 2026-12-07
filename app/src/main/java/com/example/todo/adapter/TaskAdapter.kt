package com.example.todo.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todo.databinding.ItemTaskBinding
import com.example.todo.model.Task
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adaptateur de la RecyclerView : transforme une liste de Task en lignes affichées.
 *
 * Il reçoit des "callbacks" (fonctions) pour signaler les actions de l'utilisateur
 * à l'activité, sans contenir lui-même la logique métier.
 */
class TaskAdapter(
    private val onItemClick: (Task) -> Unit,
    private val onStatusChanged: (Task, Boolean) -> Unit,
    private val onDeleteClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks = mutableListOf<Task>()
    private val dateFormat = SimpleDateFormat("dd MMM 'à' HH'h'mm", Locale.FRENCH)

    /** Remplace la liste affichée puis rafraîchit l'écran. */
    fun submitList(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(tasks[position])
    }

    override fun getItemCount(): Int = tasks.size

    /** ViewHolder : garde les références aux vues d'une ligne (item_task.xml). */
    inner class TaskViewHolder(private val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task) {
            binding.taskTitle.text = task.title
            binding.taskDate.text = dateFormat.format(Date(task.endDateMillis))

            // Important : retirer le listener avant de changer isChecked,
            // sinon le recyclage des lignes déclenche de faux changements de statut.
            binding.taskCheckbox.setOnCheckedChangeListener(null)
            binding.taskCheckbox.isChecked = task.isDone()
            updateTitleStrike(task.isDone())

            // Case cochée/décochée => on signale le changement de statut
            binding.taskCheckbox.setOnCheckedChangeListener { _, isChecked ->
                onStatusChanged(task, isChecked)
            }

            // Clic sur la ligne => ouvrir l'écran détail
            binding.root.setOnClickListener { onItemClick(task) }

            // Clic sur la poubelle => supprimer la tâche
            binding.btnDelete.setOnClickListener { onDeleteClick(task) }
        }

        /** Barre ou débarrer le titre selon l'état terminé. */
        private fun updateTitleStrike(done: Boolean) {
            binding.taskTitle.paintFlags = if (done) {
                binding.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                binding.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }
    }
}
