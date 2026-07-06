package com.example.taskflowneo.adapter

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.CompoundButton
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.taskflowneo.R
import com.example.taskflowneo.model.TaskModel
import java.util.Locale

class TaskAdapter(
    private val taskList: MutableList<TaskModel>,
    private val onLongClick: (TaskModel) -> Unit,
    private val onStatusChanged: (TaskModel, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>(), Filterable {

    private var filteredList = taskList.toMutableList()

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val checkTask: CheckBox = itemView.findViewById(R.id.checkTask)
        val taskTitle: TextView = itemView.findViewById(R.id.taskTitle)
        val txtCategory: TextView = itemView.findViewById(R.id.txtCategory)
        val txtPriority: TextView = itemView.findViewById(R.id.txtPriority)
        val txtDueDate: TextView = itemView.findViewById(R.id.txtDueDate)
        val txtStatus: TextView = itemView.findViewById(R.id.txtStatus)

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.task_item, parent, false)

        return TaskViewHolder(view)

    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = filteredList[position]

        holder.taskTitle.text = task.title
        holder.txtCategory.text = "📚 ${task.category}"
        holder.txtDueDate.text = "📅 ${task.dueDate}"

        when (task.priority) {

            "High" -> {
                holder.txtPriority.text = "🔴 High"
                holder.txtPriority.setTextColor(Color.parseColor("#E53935"))
            }

            "Medium" -> {
                holder.txtPriority.text = "🟠 Medium"
                holder.txtPriority.setTextColor(Color.parseColor("#FB8C00"))
            }

            else -> {
                holder.txtPriority.text = "🟢 Low"
                holder.txtPriority.setTextColor(Color.parseColor("#43A047"))
            }

        }

        holder.checkTask.setOnCheckedChangeListener(null)

        holder.checkTask.isChecked = task.status == 1

        if (task.status == 1) {

            holder.txtStatus.text = "✅ Completed"
            holder.txtStatus.setTextColor(Color.parseColor("#43A047"))

            holder.taskTitle.paintFlags =
                holder.taskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

        } else {

            holder.txtStatus.text = "⏳ Pending"
            holder.txtStatus.setTextColor(Color.parseColor("#FB8C00"))

            holder.taskTitle.paintFlags =
                holder.taskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

        }

        holder.checkTask.setOnCheckedChangeListener { _: CompoundButton, checked: Boolean ->
            onStatusChanged(task, checked)
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(task)
            true
        }

    }

    override fun getFilter(): Filter {

        return object : Filter() {

            override fun performFiltering(
                constraint: CharSequence?
            ): FilterResults {

                val results = FilterResults()

                if (constraint.isNullOrEmpty()) {

                    filteredList = taskList.toMutableList()

                } else {

                    val search = constraint.toString().lowercase(Locale.getDefault())

                    filteredList = taskList.filter {

                        it.title.lowercase(Locale.getDefault()).contains(search) ||
                                it.category.lowercase(Locale.getDefault()).contains(search) ||
                                it.priority.lowercase(Locale.getDefault()).contains(search) ||
                                it.dueDate.lowercase(Locale.getDefault()).contains(search)

                    }.toMutableList()

                }

                results.values = filteredList

                return results

            }

            @Suppress("UNCHECKED_CAST")
            override fun publishResults(
                constraint: CharSequence?,
                results: FilterResults?
            ) {

                filteredList = results?.values as MutableList<TaskModel>

                notifyDataSetChanged()

            }

        }

    }
    fun updateList(newList: MutableList<TaskModel>) {

        filteredList = newList

        notifyDataSetChanged()

    }
}