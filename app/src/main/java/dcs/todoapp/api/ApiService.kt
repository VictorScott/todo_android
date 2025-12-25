package dcs.todoapp.api

import dcs.todoapp.model.data.AuthResponse
import dcs.todoapp.model.data.CreateTodoRequest
import dcs.todoapp.model.data.LoginRequest
import dcs.todoapp.model.data.RefreshTokenRequest
import dcs.todoapp.model.data.RefreshTokenResponse
import dcs.todoapp.model.data.RegisterRequest
import dcs.todoapp.model.data.TodoListResponse
import dcs.todoapp.model.data.TodoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<RefreshTokenResponse>

    @POST("todo")
    suspend fun createTodo(
        @Header("Authorization") token: String,
        @Body request: CreateTodoRequest
    ): Response<TodoResponse>

    @GET("todo")
    suspend fun getTodos(
        @Header("Authorization") token: String,
        @Query("status") status: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null
    ): Response<TodoListResponse>
}