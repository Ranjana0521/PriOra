package com.example.taskflowneo

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taskflowneo.adapter.TaskAdapter
import com.example.taskflowneo.database.DBHelper
import com.example.taskflowneo.model.TaskModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var txtPercentage: TextView
    private lateinit var txtCompleted: TextView
    private lateinit var txtPending: TextView
    private lateinit var txtEmpty: TextView

    private lateinit var adapter: TaskAdapter
    private lateinit var dbHelper: DBHelper
    private lateinit var taskList: MutableList<TaskModel>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        progressBar = findViewById(R.id.progressBar)
        txtPercentage = findViewById(R.id.txtPercentage)
        txtCompleted = findViewById(R.id.txtCompleted)
        txtPending = findViewById(R.id.txtPending)
        txtEmpty = findViewById(R.id.txtEmpty)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val searchBar = findViewById<EditText>(R.id.searchBar)
        val fab = findViewById<FloatingActionButton>(R.id.fab)

        val btnAll = findViewById<Button>(R.id.btnAll)
        val btnPending = findViewById<Button>(R.id.btnPending)
        val btnCompleted = findViewById<Button>(R.id.btnCompleted)

        dbHelper = DBHelper(this)
        taskList = dbHelper.getAllTasks()

        adapter = TaskAdapter(

            taskList,

            { task ->

                val options = arrayOf(
                    "✏ Edit Task",
                    "🗑 Delete Task"
                )

                AlertDialog.Builder(this)
                    .setTitle(task.title)
                    .setItems(options) { _, which ->

                        when (which) {

                            0 -> editTask(task)

                            1 -> {

                                AlertDialog.Builder(this)
                                    .setTitle("Delete Task")
                                    .setMessage("Are you sure you want to delete this task?")
                                    .setPositiveButton("Delete") { _, _ ->

                                        dbHelper.deleteTask(task.id)
                                        refreshList()

                                    }
                                    .setNegativeButton("Cancel", null)
                                    .show()

                            }

                        }

                    }
                    .show()

            },

            { task, checked ->

                val status = if (checked) 1 else 0

                dbHelper.updateTaskStatus(task.id, status)

                task.status = status

                updateDashboard(taskList)

            }

        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        updateDashboard(taskList)

        if (taskList.isEmpty()) {
            txtEmpty.visibility = View.VISIBLE
        } else {
            txtEmpty.visibility = View.GONE
        }

        searchBar.addTextChangedListener(object : TextWatcher {

            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {

                adapter.filter.filter(s)

            }

            override fun afterTextChanged(s: Editable?) {}

        })

        // ===========================
        // Filter Buttons
        // ===========================

        btnAll.setOnClickListener {

            adapter.updateList(
                dbHelper.getAllTasks()
            )

        }

        btnPending.setOnClickListener {

            adapter.updateList(

                dbHelper.getAllTasks()
                    .filter { it.status == 0 }
                    .toMutableList()

            )

        }

        btnCompleted.setOnClickListener {

            adapter.updateList(

                dbHelper.getAllTasks()
                    .filter { it.status == 1 }
                    .toMutableList()

            )

        }

        // ===========================
        // Add Task
        // ===========================

        fab.setOnClickListener {

            val view = LayoutInflater.from(this)
                .inflate(R.layout.dialog_add_task, null)

            val title = view.findViewById<EditText>(R.id.etTitle)
            val category = view.findViewById<EditText>(R.id.etCategory)
            val priority = view.findViewById<Spinner>(R.id.spPriority)
            val dueDate = view.findViewById<EditText>(R.id.etDueDate)
            val reminder = view.findViewById<EditText>(R.id.etReminder)
            val save = view.findViewById<Button>(R.id.btnSave)

            priority.adapter = ArrayAdapter(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                resources.getStringArray(R.array.priority_array)
            )

            dueDate.setOnClickListener {

                val calendar = Calendar.getInstance()

                DatePickerDialog(
                    this,
                    { _, year, month, day ->

                        dueDate.setText("$day/${month + 1}/$year")

                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)

                ).show()

            }

            val dialog = AlertDialog.Builder(this)
                .setView(view)
                .create()

            save.setOnClickListener {

                if (title.text.toString().trim().isEmpty()) {

                    title.error = "Enter task title"
                    return@setOnClickListener

                }

                dbHelper.insertTask(

                    title = title.text.toString(),
                    category = category.text.toString(),
                    priority = priority.selectedItem.toString(),
                    dueDate = dueDate.text.toString(),
                    reminder = reminder.text.toString()

                )

                refreshList()

                dialog.dismiss()

            }

            dialog.show()

        }

    }

    // ===========================
    // Edit Task
    // ===========================

    private fun editTask(task: TaskModel) {

        val view = LayoutInflater.from(this)
            .inflate(R.layout.dialog_add_task, null)

        val title = view.findViewById<EditText>(R.id.etTitle)
        val category = view.findViewById<EditText>(R.id.etCategory)
        val priority = view.findViewById<Spinner>(R.id.spPriority)
        val dueDate = view.findViewById<EditText>(R.id.etDueDate)
        val reminder = view.findViewById<EditText>(R.id.etReminder)
        val save = view.findViewById<Button>(R.id.btnSave)

        title.setText(task.title)
        category.setText(task.category)
        dueDate.setText(task.dueDate)
        reminder.setText(task.reminder)

        val priorities = resources.getStringArray(R.array.priority_array)

        priority.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            priorities
        )

        val index = priorities.indexOf(task.priority)
        if (index >= 0) {
            priority.setSelection(index)
        }

        dueDate.setOnClickListener {

            val calendar = Calendar.getInstance()

            DatePickerDialog(
                this,
                { _, year, month, day ->

                    dueDate.setText("$day/${month + 1}/$year")

                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)

            ).show()

        }

        val dialog = AlertDialog.Builder(this)
            .setView(view)
            .create()

        save.text = "Update Task"

        save.setOnClickListener {

            if (title.text.toString().trim().isEmpty()) {

                title.error = "Enter task title"
                return@setOnClickListener

            }

            dbHelper.updateTask(

                id = task.id,
                title = title.text.toString(),
                category = category.text.toString(),
                priority = priority.selectedItem.toString(),
                dueDate = dueDate.text.toString(),
                reminder = reminder.text.toString()

            )

            refreshList()

            dialog.dismiss()

        }

        dialog.show()

    }

    // ===========================
    // Refresh RecyclerView
    // ===========================

    private fun refreshList() {

        taskList.clear()

        taskList.addAll(dbHelper.getAllTasks())

        adapter.updateList(taskList)

        updateDashboard(taskList)

        if (taskList.isEmpty()) {

            txtEmpty.visibility = View.VISIBLE

        } else {

            txtEmpty.visibility = View.GONE

        }

    }

    // ===========================
    // Dashboard
    // ===========================

    private fun updateDashboard(taskList: MutableList<TaskModel>) {

        val total = taskList.size

        val completed = taskList.count { it.status == 1 }

        val pending = total - completed

        val percentage =
            if (total == 0) 0
            else (completed * 100) / total

        progressBar.progress = percentage

        txtPercentage.text = "$percentage%"

        txtCompleted.text = "✔ $completed Completed"

        txtPending.text = "⏳ $pending Pending"

        if (taskList.isEmpty()) {

            txtEmpty.visibility = View.VISIBLE

        } else {

            txtEmpty.visibility = View.GONE

        }

    }

}