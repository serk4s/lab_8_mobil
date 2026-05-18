package edu.lab7.feature.tasks.domain.repository

import edu.lab7.feature.tasks.domain.model.Task

interface TaskRepository {
    fun add(task: Task): Task
    fun list(): List<Task>
    fun complete(id: Long): Task?
}
