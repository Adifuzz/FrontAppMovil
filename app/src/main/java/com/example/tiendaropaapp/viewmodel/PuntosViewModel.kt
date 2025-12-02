package com.example.tiendaropaapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.PuntosUsuario
import com.example.tiendaropaapp.model.HistorialPuntos
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PuntosState {
    object Idle : PuntosState()
    object Loading : PuntosState()
    data class Success(val puntos: PuntosUsuario, val historial: List<HistorialPuntos>) : PuntosState()
    data class Error(val message: String) : PuntosState()
}

class PuntosViewModel : ViewModel() {

    private val _puntosState = MutableStateFlow<PuntosState>(PuntosState.Idle)
    val puntosState: StateFlow<PuntosState> = _puntosState

    // Obtener puntos e historial del usuario
    fun obtenerPuntosYHistorial(idUsuario: Int) {
        viewModelScope.launch {
            _puntosState.value = PuntosState.Loading
            try {
                // Obtener puntos
                val responsePuntos = RetrofitClient.apiService.obtenerPuntosUsuario(idUsuario)

                // Obtener historial
                val responseHistorial = RetrofitClient.apiService.obtenerHistorialPuntos(idUsuario)

                if (responsePuntos.isSuccessful && responsePuntos.body() != null &&
                    responseHistorial.isSuccessful && responseHistorial.body() != null) {

                    val puntos = responsePuntos.body()!!
                    val historial = responseHistorial.body()!!

                    _puntosState.value = PuntosState.Success(puntos, historial)
                } else {
                    _puntosState.value = PuntosState.Error("Error al cargar puntos")
                }
            } catch (e: Exception) {
                Log.e("PuntosViewModel", "Error: ${e.message}", e)
                _puntosState.value = PuntosState.Error("Error de conexión: ${e.message}")
            }
        }
    }
}