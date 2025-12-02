/*package com.example.tiendaropaapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TrendingState {
    object Idle : TrendingState()
    object Loading : TrendingState()
    data class Success(val productos: List<Producto>) : TrendingState()
    data class Error(val message: String) : TrendingState()
}

class TrendingViewModel : ViewModel() {

    private val _trendingState = MutableStateFlow<TrendingState>(TrendingState.Idle)
    val trendingState: StateFlow<TrendingState> = _trendingState

    // Registrar visualización de producto
    fun registrarVisualizacion(idProducto: Int, idUsuario: Int) {
        viewModelScope.launch {
            try {
                RetrofitClient.apiService.registrarVisualizacion(
                    mapOf("idProducto" to idProducto, "idUsuario" to idUsuario)
                )
            } catch (e: Exception) {
                Log.e("TrendingViewModel", "Error registrando visualización: ${e.message}")
            }
        }
    }

    // Obtener productos trending
    fun obtenerProductosTrending(limite: Int = 10) {
        viewModelScope.launch {
            _trendingState.value = TrendingState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerProductosTrending(limite)

                if (response.isSuccessful && response.body() != null) {
                    val resultados = response.body()!!
                    Log.d("TrendingViewModel", "Respuesta recibida: ${resultados.size} items")

                    val productos = mutableListOf<Producto>()

                    for (item in resultados) {
                        try {
                            val productoMap = item["producto"] as? Map<*, *>
                            if (productoMap != null) {
                                val producto = Producto(
                                    idProducto = when (val id = productoMap["idProducto"]) {
                                        is Number -> id.toInt()
                                        else -> 0
                                    },
                                    nombre = productoMap["nombre"]?.toString() ?: "",
                                    descripcion = productoMap["descripcion"]?.toString() ?: "",
                                    precio = when (val p = productoMap["precio"]) {
                                        is Number -> p.toDouble()
                                        else -> 0.0
                                    },
                                    imagenUrl = productoMap["imagenUrl"]?.toString(),
                                    stock = when (val s = productoMap["stock"]) {
                                        is Number -> s.toInt()
                                        else -> 0
                                    }
                                )
                                productos.add(producto)
                                Log.d("TrendingViewModel", "Producto agregado: ${producto.nombre}")
                            }
                        } catch (e: Exception) {
                            Log.e("TrendingViewModel", "Error parseando producto: ${e.message}")
                        }
                    }

                    Log.d("TrendingViewModel", "Total productos parseados: ${productos.size}")
                    _trendingState.value = TrendingState.Success(productos)
                } else {
                    Log.e("TrendingViewModel", "Respuesta no exitosa: ${response.code()}")
                    _trendingState.value = TrendingState.Error("Error al cargar productos trending")
                }
            } catch (e: Exception) {
                Log.e("TrendingViewModel", "Error: ${e.message}", e)
                _trendingState.value = TrendingState.Error("Error de conexión: ${e.message}")
            }
        }
    }
}*/