package com.example.taskflowneo.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.taskflowneo.model.TaskModel

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "TaskFlow.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE tasks(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT,
                category TEXT,
                priority TEXT,
                dueDate TEXT,
                reminder TEXT,
                status INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS tasks")
        onCreate(db)
    }

    // =============================
    // Insert Task
    // =============================

    fun insertTask(
        title: String,
        category: String,
        priority: String,
        dueDate: String,
        reminder: String
    ) {

        val db = writableDatabase

        val values = ContentValues()

        values.put("Title", title)
        values.put("Category", category)
        values.put("Priority", priority)
        values.put("DueDate", dueDate)
        values.put("Reminder", reminder)
        values.put("Status", 0)

        db.insert("tasks", null, values)

        db.close()
    }

    // =============================
    // Get All Tasks
    // =============================

    fun getAllTasks(): MutableList<TaskModel> {

        val list = mutableListOf<TaskModel>()

        val db = readableDatabase

        val cursor = db.rawQuery("SELECT * FROM tasks", null)

        while (cursor.moveToNext()) {

            list.add(

                TaskModel(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3),
                    cursor.getString(4),
                    cursor.getString(5),
                    cursor.getInt(6)
                )

            )

        }

        cursor.close()
        db.close()

        return list

    }

    // =============================
    // Delete Task
    // =============================

    fun deleteTask(id: Int) {

        val db = writableDatabase

        db.delete(
            "tasks",
            "id=?",
            arrayOf(id.toString())
        )

        db.close()

    }

    // =============================
    // Update Status
    // =============================

    fun updateTaskStatus(
        id: Int,
        status: Int
    ) {

        val db = writableDatabase

        val values = ContentValues()

        values.put("status", status)

        db.update(
            "tasks",
            values,
            "id=?",
            arrayOf(id.toString())
        )

        db.close()

    }

    // =============================
    // Update Task
    // =============================

    fun updateTask(
        id: Int,
        title: String,
        category: String,
        priority: String,
        dueDate: String,
        reminder: String
    ) {

        val db = writableDatabase

        val values = ContentValues()

        values.put("Title", title)
        values.put("Category", category)
        values.put("Priority", priority)
        values.put("dueDate", dueDate)
        values.put("Reminder", reminder)

        db.update(
            "tasks",
            values,
            "id=?",
            arrayOf(id.toString())
        )

        db.close()

    }

}