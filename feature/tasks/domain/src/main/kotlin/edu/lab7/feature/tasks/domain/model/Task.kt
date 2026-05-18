package edu.lab7.feature.tasks.domain.model

data class Task(
    val id: Long,
    val title: String,
    val deadlineIso: String,
    val done: Boolean = false,
)
