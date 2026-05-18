package edu.lab7.feature.tasks.data

import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.domain.repository.TaskRepository

class InMemoryTaskRepository : TaskRepository {
    private val storage = linkedMapOf<Long, Task>()

    override fun add(task: Task): Task {
        storage[task.id] = task
        return task
    }

    override fun list(): List<Task> = storage.values.toList()

    override fun complete(id: Long): Task? {
        val updated = storage[id]?.copy(done = true) ?: return null
        storage[id] = updated
        return updated
    }
}
