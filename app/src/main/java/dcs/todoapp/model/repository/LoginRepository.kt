package dcs.todoapp.model.repository

import android.content.Context
import dcs.todoapp.api.ApiService
import dcs.todoapp.api.RetrofitClient
import dcs.todoapp.model.data.AuthResponse
import dcs.todoapp.model.data.LoginRequest
import dcs.todoapp.model.data.RegisterRequest
import retrofit2.Response

class LoginRepository(private val context: Context) {
    private val apiService: ApiService = RetrofitClient.getApiService(context)

    suspend fun login(
        email: String,
        password: String
    ): Response<AuthResponse> {
        val request = LoginRequest(email, password)
        return apiService.login(request)
    }
}