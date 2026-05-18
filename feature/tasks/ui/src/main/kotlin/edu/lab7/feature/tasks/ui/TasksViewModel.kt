package edu.lab7.feature.tasks.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.lab7.core.analytics.AnalyticsService
import edu.lab7.core.navigation.AppRoute
import edu.lab7.core.navigation.Navigator
import edu.lab7.feature.tasks.domain.model.Task
import edu.lab7.feature.tasks.domain.usecase.AddTaskUseCase
import edu.lab7.feature.tasks.domain.usecase.CompleteTaskUseCase
import edu.lab7.feature.tasks.domain.usecase.ListTasksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TasksViewModel(
    private val addTaskUseCase: AddTaskUseCase,
    private val listTasksUseCase: ListTasksUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val navigator: Navigator,
    private val analyticsService: AnalyticsService,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TasksUiState>(TasksUiState.Loading)
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    init {
        loadTasks()
    }

    fun loadTasks() {
        analyticsService.trackEvent(
            name = "screen_viewed",
            params = mapOf("screen_name" to "tasks"),
        )
        val tasks = listTasksUseCase()
        _uiState.value = TasksUiState.Success(tasks)
    }

    fun createTask(task: Task): Task {
        val created = addTaskUseCase(task)
        analyticsService.trackEvent(
            name = "task_created",
            params = mapOf("task_id" to created.id, "deadline" to created.deadlineIso),
        )
        loadTasks()
        return created
    }

    fun completeTask(id: Long): Task {
        val completed = completeTaskUseCase(id)
        analyticsService.trackEvent(
            name = "task_completed",
            params = mapOf("task_id" to completed.id),
        )
        loadTasks()
        return completed
    }

    fun render(): String {
        val state = uiState.value
        return if (state is TasksUiState.Success) {
            val items = state.tasks.joinToString("\n") {
                "- #${it.id} ${it.title} (${it.deadlineIso}) done=${it.done}"
            }
            "Tasks screen\n$items"
        } else {
            "Tasks screen\nLoading..."
        }
    }

    fun openProfile() {
        navigator.navigate(AppRoute.PROFILE)
    }
}

sealed interface TasksUiState {
    object Loading : TasksUiState
    data class Success(val tasks: List<Task>) : TasksUiState
}
