package com.example.tiendaropaapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class FavoritosState {
    object Idle : FavoritosState()
    object Loading : FavoritosState()
    data class Success(val productos: List<Producto>) : FavoritosState()
    data class Error(val message: String) : FavoritosState()
}

class FavoritoViewModel : ViewModel() {

    private val _favoritosState = MutableStateFlow<FavoritosState>(FavoritosState.Idle)
    val favoritosState: StateFlow<FavoritosState> = _favoritosState

    private val _accionState = MutableStateFlow<String?>(null)
    val accionState: StateFlow<String?> = _accionState

    fun agregarFavorito(idUsuario: Int, idProducto: Int) {
        viewModelScope.launch {
            try {
                Log.d("FavoritoViewModel", "Intentando agregar - Usuario: $idUsuario, Producto: $idProducto")

                val response = RetrofitClient.apiService.agregarFavorito(
                    mapOf("idUsuario" to idUsuario, "idProducto" to idProducto)
                )

                Log.d("FavoritoViewModel", "Response code: ${response.code()}")
                Log.d("FavoritoViewModel", "Response body: ${response.body()}")

                if (response.isSuccessful) {
                    Log.d("FavoritoViewModel", "✅ Favorito agregado exitosamente")
                    _accionState.value = "Agregado a favoritos"
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("FavoritoViewModel", "❌ Error HTTP: ${response.code()} - $errorBody")
                    _accionState.value = "Error al agregar"
                }
            } catch (e: Exception) {
                Log.e("FavoritoViewModel", "❌ Excepción: ${e.message}", e)
                _accionState.value = "Error: ${e.message}"
            }
        }
    }

    fun eliminarFavorito(idUsuario: Int, idProducto: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.eliminarFavorito(idUsuario, idProducto)
                if (response.isSuccessful) {
                    _accionState.value = "Eliminado de favoritos"
                    obtenerFavoritos(idUsuario) // Recargar lista
                } else {
                    _accionState.value = "Error al eliminar"
                }
            } catch (e: Exception) {
                _accionState.value = "Error: ${e.message}"
            }
        }
    }

    fun obtenerFavoritos(idUsuario: Int) {
        viewModelScope.launch {
            _favoritosState.value = FavoritosState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerFavoritosUsuario(idUsuario)
                if (response.isSuccessful && response.body() != null) {
                    _favoritosState.value = FavoritosState.Success(response.body()!!)
                } else {
                    _favoritosState.value = FavoritosState.Error("Error al cargar favoritos")
                }
            } catch (e: Exception) {
                _favoritosState.value = FavoritosState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun resetAccionState() {
        _accionState.value = null
    }
}