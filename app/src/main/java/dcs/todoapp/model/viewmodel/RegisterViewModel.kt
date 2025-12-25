package dcs.todoapp.model.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dcs.todoapp.model.repository.LoginRepository
import dcs.todoapp.model.repository.RegisterRepository
import dcs.todoapp.preference.LocalPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class RegisterViewModel: ViewModel() {

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState.asStateFlow()

    fun register(name: String, email: String, password: String, context: Context) {
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading

            try {
                val registerRepository = RegisterRepository(context)
                val response = registerRepository.register(name, email, password)

                if (response.isSuccessful && response.body()?.success == true) {
                    val authData = response.body()?.data

                    if (authData != null) {
                        // Save to local storage
                        val localPreferences = LocalPreferences(context)
                        localPreferences.saveUserData(
                            accessToken = authData.accessToken,
                            refreshToken = authData.refreshToken,
                            name = authData.user.name,
                            email = authData.user.email,
                            userId = authData.user.id.toString(),
                            isLoggedIn = true
                        )

                        _registerState.value = RegisterState.Success("Registration successful!")
                    } else {
                        _registerState.value = RegisterState.Error("Registration failed")
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Registration failed"
                    _registerState.value = RegisterState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _registerState.value = RegisterState.Error("Network error: ${e.message}")
            }
        }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}