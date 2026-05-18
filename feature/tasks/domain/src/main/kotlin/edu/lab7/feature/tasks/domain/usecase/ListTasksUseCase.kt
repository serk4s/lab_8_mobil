package edu.lab7.feature.tasks.domain.usecase

import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.domain.repository.TaskRepository

class ListTasksUseCase(private val repository: TaskRepository) {
    operator fun invoke(): List<Task> = repository.list().sortedBy { it.deadlineIso }
}
