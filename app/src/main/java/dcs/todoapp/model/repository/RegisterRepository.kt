package dcs.todoapp.model.repository

import android.content.Context
import dcs.todoapp.api.ApiService
import dcs.todoapp.api.RetrofitClient
import dcs.todoapp.model.data.AuthResponse
import dcs.todoapp.model.data.RegisterRequest
import retrofit2.Response

class RegisterRepository(private val context: Context) {
    private val apiService: ApiService = RetrofitClient.getApiService(context)

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Response<AuthResponse> {
        val request = RegisterRequest(name, email, password)
        return apiService.register(request)
    }
}