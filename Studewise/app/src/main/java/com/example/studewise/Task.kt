package com.example.studewise

import java.util.*

data class Task(
    val id: Int = 0,
    val userId: Int = 0,
    val title: String = "",
    val description: String = "",
    val dueDate: Date? = null,
    val isComplete: Boolean = false,
    val priority: String = "Medium" // Low, Medium, High
)