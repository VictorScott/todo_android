package dcs.todoapp.model.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dcs.todoapp.model.data.TodoData
import dcs.todoapp.model.repository.TodoRepository
import dcs.todoapp.preference.LocalPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

sealed class TodoState {
    object Idle : TodoState()
    object Loading : TodoState()
    data class Success(val message: String) : TodoState()
    data class Error(val message: String, val isAuthError: Boolean = false) : TodoState()
}

sealed class TodoListState {
    object Loading : TodoListState()
    data class Success(val todos: List<TodoData>) : TodoListState()
    data class Error(val message: String, val isAuthError: Boolean = false) : TodoListState()
    object Empty : TodoListState()
}

class TodoViewModel: ViewModel() {

    private val _todoState = MutableStateFlow<TodoState>(TodoState.Idle)
    val todoState: StateFlow<TodoState> = _todoState.asStateFlow()

    private val _todoListState = MutableStateFlow<TodoListState>(TodoListState.Loading)
    val todoListState: StateFlow<TodoListState> = _todoListState.asStateFlow()

    private var _todos = mutableListOf<TodoData>()
    val todos: List<TodoData> get() = _todos

    fun createTodo(description: String, context: Context) {
        viewModelScope.launch {
            _todoState.value = TodoState.Loading

            try {
                val todoRepository = TodoRepository(context)
                val response = todoRepository.createTodo(description)

                if (response.isSuccessful && response.body()?.success == true) {
                    _todoState.value = TodoState.Success("Todo created successfully")
                    // Refresh the to-do list
                    loadTodos(context)
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to create todo"

                    if (response.code() == 401) {
                        _todoState.value = TodoState.Error(
                            message = "Session expired. Please login again.",
                            isAuthError = true
                        )
                    } else {
                        _todoState.value = TodoState.Error(errorMessage)
                    }
                }
            } catch (e: Exception) {
                _todoState.value = TodoState.Error("Network error: ${e.message}")
            }
        }
    }

    fun loadTodos(context: Context, status: String? = null) {
        viewModelScope.launch {
            _todoListState.value = TodoListState.Loading

            try {
                val todoRepository = TodoRepository(context)
                val response = todoRepository.getTodos(status)

                if (response.isSuccessful && response.body()?.success == true) {
                    val todoList = response.body()?.data?.items ?: emptyList()
                    _todos.clear()
                    _todos.addAll(todoList)

                    if (todoList.isEmpty()) {
                        _todoListState.value = TodoListState.Empty
                    } else {
                        _todoListState.value = TodoListState.Success(todoList)
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Failed to load todos"

                    if (response.code() == 401) {
                        _todoListState.value = TodoListState.Error(
                            message = "Session expired. Please login again.",
                            isAuthError = true
                        )
                    } else {
                        _todoListState.value = TodoListState.Error(errorMessage, false)
                    }
                }
            } catch (e: Exception) {
                _todoListState.value = TodoListState.Error("Network error: ${e.message}")
            }
        }
    }

    fun resetTodoState() {
        _todoState.value = TodoState.Idle
    }
}