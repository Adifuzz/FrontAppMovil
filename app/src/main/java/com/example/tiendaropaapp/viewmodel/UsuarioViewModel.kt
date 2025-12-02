package com.example.tiendaropaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val message: String, val datosUsuario: Map<String, Any?>?) : LoginState()
    data class Error(val message: String) : LoginState()
}

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    data class Success(val message: String) : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class UsuarioViewModel : ViewModel() {

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                val credenciales = mapOf("email" to email, "password" to password)
                val response = RetrofitClient.apiService.login(credenciales)
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val datosUsuario = body["usuario"] as? Map<String, Any?>

                    if (datosUsuario != null) {
                        _loginState.value = LoginState.Success(
                            message = "Login exitoso",
                            datosUsuario = datosUsuario
                        )
                    } else {
                        _loginState.value = LoginState.Success("Login exitoso", null)
                    }
                } else {
                    _loginState.value = LoginState.Error("Credenciales incorrectas")
                }
            } catch (e: Exception) {
                _loginState.value = LoginState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun registrar(usuario: Usuario) {
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading
            try {
                val response = RetrofitClient.apiService.registrarUsuario(usuario)
                if (response.isSuccessful) {
                    _registerState.value = RegisterState.Success("Registro exitoso")
                } else {
                    _registerState.value = RegisterState.Error("Error en el registro")
                }
            } catch (e: Exception) {
                _registerState.value = RegisterState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = LoginState.Idle
    }

    fun resetRegisterState() {
        _registerState.value = RegisterState.Idle
    }
}