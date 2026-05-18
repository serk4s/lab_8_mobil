package edu.lab7.feature.tasks.ui

import edu.lab7.core.analytics.FakeAnalyticsService
import edu.lab7.core.navigation.AppRoute
import edu.lab7.core.navigation.InMemoryNavigator
import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.domain.repository.TaskRepository
import edu.lab7.feature.tasks.domain.usecase.AddTaskUseCase
import edu.lab7.feature.tasks.domain.usecase.CompleteTaskUseCase
import edu.lab7.feature.tasks.domain.usecase.ListTasksUseCase
import kotlin.test.Test
import kotlin.test.assertEquals

class TasksViewModelAnalyticsTest {
    @Test
    fun create_task_tracks_task_created_event() {
        val analytics = FakeAnalyticsService()
        val viewModel = createViewModel(analytics)

        viewModel.createTask(Task(7, "Write tests", "2026-05-04"))

        assertEquals("task_created", analytics.events.single { it.name == "task_created" }.name)
        assertEquals(7L, analytics.events.single { it.name == "task_created" }.params["task_id"])
    }

    @Test
    fun load_tasks_tracks_screen_viewed_event() {
        val analytics = FakeAnalyticsService()
        val viewModel = createViewModel(analytics)

        viewModel.loadTasks()

        assertEquals("screen_viewed", analytics.events.first().name)
        assertEquals("tasks", analytics.events.first().params["screen_name"])
    }

    private fun createViewModel(analytics: FakeAnalyticsService): TasksViewModel {
        val repository = InMemoryTaskRepository()
        return TasksViewModel(
            addTaskUseCase = AddTaskUseCase(repository),
            listTasksUseCase = ListTasksUseCase(repository),
            completeTaskUseCase = CompleteTaskUseCase(repository),
            navigator = InMemoryNavigator(AppRoute.TASKS),
            analyticsService = analytics,
        )
    }

    private class InMemoryTaskRepository : TaskRepository {
        private val tasks = linkedMapOf<Long, Task>()

        override fun add(task: Task): Task {
            tasks[task.id] = task
            return task
        }

        override fun list(): List<Task> = tasks.values.toList()

        override fun complete(id: Long): Task? {
            val updated = tasks[id]?.copy(done = true) ?: return null
            tasks[id] = updated
            return updated
        }
    }
}
