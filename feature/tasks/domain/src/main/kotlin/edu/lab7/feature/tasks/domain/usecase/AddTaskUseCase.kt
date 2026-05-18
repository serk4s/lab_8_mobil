package edu.lab7.feature.tasks.domain.usecase

import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.domain.repository.TaskRepository

class AddTaskUseCase(private val repository: TaskRepository) {
    operator fun invoke(task: Task): Task {
        require(task.title.isNotBlank()) { "Task title must not be blank" }
        return repository.add(task)
    }
}
