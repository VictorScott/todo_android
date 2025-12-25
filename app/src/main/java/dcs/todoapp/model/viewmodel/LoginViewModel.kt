package dcs.todoapp.model.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dcs.todoapp.model.repository.LoginRepository
import dcs.todoapp.preference.LocalPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val message: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun login(email: String, password: String, context: Context) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            try {
                val loginRepository = LoginRepository(context)
                val response = loginRepository.login(email, password)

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

                        _loginState.value = LoginState.Success("Login successful!")
                    } else {
                        _loginState.value = LoginState.Error("Login failed")
                    }
                } else {
                    val errorMessage = response.body()?.message ?: "Login failed"
                    _loginState.value = LoginState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Network error: ${e.message}")
            }
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}