package edu.lab7.feature.tasks.domain.usecase

import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.domain.repository.TaskRepository

class CompleteTaskUseCase(private val repository: TaskRepository) {
    operator fun invoke(id: Long): Task {
        return repository.complete(id) ?: throw IllegalArgumentException("Task $id not found")
    }
}
