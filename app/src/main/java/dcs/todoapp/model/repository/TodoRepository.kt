package dcs.todoapp.model.repository

import android.content.Context
import dcs.todoapp.api.ApiService
import dcs.todoapp.api.RetrofitClient
import dcs.todoapp.model.data.CreateTodoRequest
import dcs.todoapp.model.data.TodoListResponse
import dcs.todoapp.model.data.TodoResponse
import retrofit2.Response

class TodoRepository(private val context: Context) {
    private val apiService: ApiService = RetrofitClient.getApiService(context)

    suspend fun createTodo(
        description: String
    ): Response<TodoResponse> {
        val request = CreateTodoRequest(description)
        return apiService.createTodo("", request)
    }

    suspend fun getTodos(
        status: String? = null,
        page: Int? = null,
        limit: Int? = null
    ): Response<TodoListResponse> {
        return apiService.getTodos("", status, page, limit)
    }
}