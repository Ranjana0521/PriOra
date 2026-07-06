package com.example.taskflowneo.model
data class TaskModel(
    var id: Int,
    var title: String,
    var category: String,
    var priority: String,
    var dueDate: String,
    var reminder: String,
    var status: Int
)