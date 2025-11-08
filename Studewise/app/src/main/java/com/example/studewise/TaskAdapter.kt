package com.example.studewise

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Locale

class TaskAdapter(
    private var tasks: List<Task>,
    private val onTaskClick: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvDueDate: TextView = itemView.findViewById(R.id.tvDueDate)
        val tvDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val tvPriority: TextView = itemView.findViewById(R.id.tvPriority)
        val viewPriority: View = itemView.findViewById(R.id.viewPriorityIndicator)
        val cbComplete: CheckBox = itemView.findViewById(R.id.cbComplete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.tvTitle.text = task.title
        holder.tvDescription.text = task.description
        holder.tvPriority.text = task.priority
        holder.cbComplete.isChecked = task.isComplete

        // Set priority color
        val priorityColor = when (task.priority) {
            "High" -> R.color.high_priority
            "Medium" -> R.color.medium_priority
            else -> R.color.low_priority
        }
        holder.viewPriority.setBackgroundColor(
            ContextCompat.getColor(holder.itemView.context, priorityColor)
        )

        task.dueDate?.let {
            holder.tvDueDate.text = dateFormat.format(it)
        } ?: run {
            holder.tvDueDate.text = "No due date"
        }

        // Visual styling for completed tasks
        if (task.isComplete) {
            holder.tvTitle.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.grey))
            holder.itemView.alpha = 0.6f
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTitle.setTextColor(ContextCompat.getColor(holder.itemView.context, R.color.black))
            holder.itemView.alpha = 1f
            holder.tvTitle.paintFlags = holder.tvTitle.paintFlags and android.graphics.Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Handle checkbox clicks
        holder.cbComplete.setOnClickListener {
            onTaskClick(task)
        }

        // Handle item clicks
        holder.itemView.setOnClickListener {
            onTaskClick(task)
        }
    }

    override fun getItemCount() = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }
}