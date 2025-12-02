package com.example.tiendaropaapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.Encuesta
import com.example.tiendaropaapp.model.OpcionEncuesta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class EncuestasState {
    object Idle : EncuestasState()
    object Loading : EncuestasState()
    data class Success(val encuestas: List<Encuesta>) : EncuestasState()
    data class Error(val message: String) : EncuestasState()
}

sealed class DetalleEncuestaState {
    object Idle : DetalleEncuestaState()
    object Loading : DetalleEncuestaState()
    data class Success(
        val encuesta: Encuesta,
        val opciones: List<OpcionEncuesta>,
        val yaVoto: Boolean
    ) : DetalleEncuestaState()
    data class Error(val message: String) : DetalleEncuestaState()
}

sealed class ResultadosState {
    object Idle : ResultadosState()
    object Loading : ResultadosState()
    data class Success(val resultados: Map<String, Any>) : ResultadosState()
    data class Error(val message: String) : ResultadosState()
}

class EncuestaViewModel : ViewModel() {

    private val _encuestasState = MutableStateFlow<EncuestasState>(EncuestasState.Idle)
    val encuestasState: StateFlow<EncuestasState> = _encuestasState

    private val _detalleEncuestaState = MutableStateFlow<DetalleEncuestaState>(DetalleEncuestaState.Idle)
    val detalleEncuestaState: StateFlow<DetalleEncuestaState> = _detalleEncuestaState

    private val _resultadosState = MutableStateFlow<ResultadosState>(ResultadosState.Idle)
    val resultadosState: StateFlow<ResultadosState> = _resultadosState

    private val _votoExitoso = MutableStateFlow(false)
    val votoExitoso: StateFlow<Boolean> = _votoExitoso

    // Obtener encuestas activas
    fun obtenerEncuestasActivas() {
        viewModelScope.launch {
            _encuestasState.value = EncuestasState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerEncuestasActivas()
                if (response.isSuccessful && response.body() != null) {
                    _encuestasState.value = EncuestasState.Success(response.body()!!)
                } else {
                    _encuestasState.value = EncuestasState.Error("Error al cargar encuestas")
                }
            } catch (e: Exception) {
                Log.e("EncuestaViewModel", "Error: ${e.message}", e)
                _encuestasState.value = EncuestasState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    // Obtener detalle de encuesta con opciones
    fun obtenerDetalleEncuesta(idEncuesta: Int, idUsuario: Int) {
        viewModelScope.launch {
            _detalleEncuestaState.value = DetalleEncuestaState.Loading
            try {
                // Obtener encuesta y opciones
                val responseEncuesta = RetrofitClient.apiService.obtenerEncuesta(idEncuesta)

                // Verificar si ya votó
                val responseYaVoto = RetrofitClient.apiService.verificarYaVoto(idEncuesta, idUsuario)

                if (responseEncuesta.isSuccessful && responseEncuesta.body() != null &&
                    responseYaVoto.isSuccessful && responseYaVoto.body() != null) {

                    val body = responseEncuesta.body()!!
                    val encuestaMap = body["encuesta"] as? Map<String, Any>
                    val opcionesListRaw = body["opciones"] as? List<Map<String, Any>>
                    val yaVoto = responseYaVoto.body()!!["yaVoto"] as? Boolean ?: false

                    if (encuestaMap != null && opcionesListRaw != null) {
                        val encuesta = Encuesta(
                            idEncuesta = (encuestaMap["idEncuesta"] as? Double)?.toInt() ?: 0,
                            titulo = encuestaMap["titulo"] as? String ?: "",
                            descripcion = encuestaMap["descripcion"] as? String,
                            fechaCreacion = encuestaMap["fechaCreacion"] as? String ?: "",
                            activa = encuestaMap["activa"] as? Boolean ?: false
                        )

                        val opciones = opcionesListRaw.map { opcionMap ->
                            OpcionEncuesta(
                                idOpcion = (opcionMap["idOpcion"] as? Double)?.toInt() ?: 0,
                                idEncuesta = (opcionMap["idEncuesta"] as? Double)?.toInt() ?: 0,
                                textoOpcion = opcionMap["textoOpcion"] as? String ?: ""
                            )
                        }

                        _detalleEncuestaState.value = DetalleEncuestaState.Success(encuesta, opciones, yaVoto)
                    } else {
                        _detalleEncuestaState.value = DetalleEncuestaState.Error("Error al procesar datos")
                    }
                } else {
                    _detalleEncuestaState.value = DetalleEncuestaState.Error("Error al cargar encuesta")
                }
            } catch (e: Exception) {
                Log.e("EncuestaViewModel", "Error: ${e.message}", e)
                _detalleEncuestaState.value = DetalleEncuestaState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    // Registrar voto
    fun votar(idEncuesta: Int, idOpcion: Int, idUsuario: Int) {
        viewModelScope.launch {
            try {
                val datos = mapOf("idOpcion" to idOpcion, "idUsuario" to idUsuario)
                val response = RetrofitClient.apiService.votar(idEncuesta, datos)

                if (response.isSuccessful) {
                    _votoExitoso.value = true
                    Log.d("EncuestaViewModel", "Voto registrado exitosamente")
                } else {
                    val error = response.errorBody()?.string() ?: "Error al votar"
                    Log.e("EncuestaViewModel", "Error al votar: $error")
                }
            } catch (e: Exception) {
                Log.e("EncuestaViewModel", "Error: ${e.message}", e)
            }
        }
    }

    // Obtener resultados
    fun obtenerResultados(idEncuesta: Int) {
        viewModelScope.launch {
            _resultadosState.value = ResultadosState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerResultados(idEncuesta)

                if (response.isSuccessful && response.body() != null) {
                    _resultadosState.value = ResultadosState.Success(response.body()!!)
                } else {
                    _resultadosState.value = ResultadosState.Error("Error al cargar resultados")
                }
            } catch (e: Exception) {
                Log.e("EncuestaViewModel", "Error: ${e.message}", e)
                _resultadosState.value = ResultadosState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun resetVotoExitoso() {
        _votoExitoso.value = false
    }
}