package com.example.tiendaropaapp.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.Look
import com.example.tiendaropaapp.model.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Estados para la lista principal de looks
sealed class CommunityState {
    object Loading : CommunityState()
    data class Success(val looks: List<Look>) : CommunityState()
    data class Error(val message: String) : CommunityState()
}

class CommunityViewModel : ViewModel() {

    // 1. Estado de la lista de Looks (Muro)
    private val _state = MutableStateFlow<CommunityState>(CommunityState.Loading)
    val state: StateFlow<CommunityState> = _state

    // 2. Estado de la lista de Productos (Para el selector desplegable)
    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos

    // 3. Estado para mensajes de acción (Subida o errores)
    private val _mensajeUpload = MutableStateFlow<String?>(null)
    val mensajeUpload: StateFlow<String?> = _mensajeUpload

    // Función para limpiar el mensaje después de mostrar el Toast
    fun limpiarMensaje() {
        _mensajeUpload.value = null
    }

    // =========================================================
    // CARGAR DATOS (Looks + Productos)
    // Recibe idUsuarioActual para saber qué looks ya votó
    // =========================================================
    fun cargarDatos(idUsuarioActual: Int) {
        viewModelScope.launch {
            _state.value = CommunityState.Loading
            try {
                // A. Traer los looks (enviamos ID para verificar 'yaVotado')
                // Nota: Asegúrate de que en ApiService obtenerLooks acepte el parámetro @Query("idUsuarioVisita")
                val responseLooks = RetrofitClient.apiService.obtenerLooks(idUsuarioActual)

                // B. Traer los productos disponibles para etiquetar
                val responseProductos = RetrofitClient.apiService.obtenerProductos()

                // Procesar Looks
                if (responseLooks.isSuccessful) {
                    val listaLooks = responseLooks.body() ?: emptyList()
                    _state.value = CommunityState.Success(listaLooks)
                } else {
                    _state.value = CommunityState.Error("Error al cargar looks: ${responseLooks.code()}")
                }

                // Procesar Productos
                if (responseProductos.isSuccessful) {
                    _productos.value = responseProductos.body() ?: emptyList()
                }

            } catch (e: Exception) {
                Log.e("CommunityVM", "Error cargando datos", e)
                _state.value = CommunityState.Error("Fallo de conexión: ${e.message}")
            }
        }
    }

    // =========================================================
    // SUBIR NUEVO LOOK (Con validaciones y mensajes)
    // =========================================================
    fun subirLook(idUsuario: Int, descripcion: String, urlImagen: String, idProducto: Int) {
        viewModelScope.launch {
            try {
                Log.d("CommunityVM", "Subiendo look... User:$idUsuario Prod:$idProducto")

                val nuevoLook = Look(
                    idUsuario = idUsuario,
                    descripcion = descripcion,
                    imagenUrl = urlImagen,
                    idProducto = idProducto
                )

                val response = RetrofitClient.apiService.publicarLook(nuevoLook)

                if (response.isSuccessful) {
                    _mensajeUpload.value = "✅ Look publicado con éxito"
                    // Recargamos la lista para ver el nuevo look arriba
                    cargarDatos(idUsuario)
                } else {
                    val errorMsg = response.errorBody()?.string() ?: "Error desconocido"
                    Log.e("CommunityVM", "Error Backend: $errorMsg")
                    _mensajeUpload.value = "❌ No se pudo publicar. Revisa los datos."
                }
            } catch (e: Exception) {
                Log.e("CommunityVM", "Excepción al subir", e)
                _mensajeUpload.value = "❌ Error de conexión al subir."
            }
        }
    }

    // =========================================================
    // VOTAR POR UN LOOK (Actualización Optimista)
    // =========================================================
    fun votarLook(idLook: Int, idUsuario: Int) {
        viewModelScope.launch {
            try {
                val response = RetrofitClient.apiService.votarLook(
                    idLook,
                    mapOf("idUsuario" to idUsuario)
                )

                if (response.isSuccessful) {
                    // El backend nos devuelve el nuevo total
                    val body = response.body()
                    val nuevoTotal = (body?.get("nuevoTotalVotos") as? Number)?.toInt()

                    // ACTUALIZACIÓN LOCAL:
                    // Buscamos el look en la lista actual y lo modificamos
                    // para que el botón se bloquee (yaVotado=true) y suba el contador.
                    val currentState = _state.value
                    if (currentState is CommunityState.Success && nuevoTotal != null) {
                        val listaActualizada = currentState.looks.map { look ->
                            if (look.idLook == idLook) {
                                look.copy(
                                    totalVotos = nuevoTotal,
                                    yaVotado = true // <--- Marcamos que YA votó para bloquear el botón
                                )
                            } else {
                                look
                            }
                        }
                        _state.value = CommunityState.Success(listaActualizada)
                    }
                } else {
                    val errorMsg = response.errorBody()?.string()
                    Log.e("CommunityVM", "Error al votar: $errorMsg")
                    // Opcional: mostrar mensaje de error si ya había votado (aunque el botón debería prevenirlo)
                }
            } catch (e: Exception) {
                Log.e("CommunityVM", "Excepción al votar", e)
            }
        }
    }
}