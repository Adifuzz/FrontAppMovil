package com.example.tiendaropaapp.viewmodel


import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.database.CarritoDatabaseHelper
import com.example.tiendaropaapp.database.CarritoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val dbHelper = CarritoDatabaseHelper(application)
    private val context = application.applicationContext


    private val _carritoItems = MutableStateFlow<List<CarritoItem>>(emptyList())
    val carritoItems = _carritoItems.asStateFlow()

    private val _puntosDisponibles = MutableStateFlow(0)
    val puntosDisponibles = _puntosDisponibles.asStateFlow()


    private val _usarPuntos = MutableStateFlow(false)
    val usarPuntos = _usarPuntos.asStateFlow()


    private val _isLoading = MutableStateFlow(true)
    val isLoading = _isLoading.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError = _mensajeError.asStateFlow()

    // 5. Cálculos finales (Totales)
    private val _resumenCompra = MutableStateFlow(ResumenCompra())
    val resumenCompra = _resumenCompra.asStateFlow()

    init {
        cargarCarrito()
    }



    fun cargarDatosUsuario(idUsuario: Int) {
        viewModelScope.launch {
            if (idUsuario != 0) {
                try {
                    val response = RetrofitClient.apiService.obtenerPuntosUsuario(idUsuario)
                    if (response.isSuccessful && response.body() != null) {
                        _puntosDisponibles.value = response.body()!!.puntosTotales
                        recalcularTotales() // Recalcular por si cambiaron los puntos
                    }
                } catch (e: Exception) {
                    Log.e("CarritoVM", "Error cargando puntos", e)
                }
            }
        }
    }

    private fun cargarCarrito() {
        viewModelScope.launch {
            _isLoading.value = true
            _carritoItems.value = dbHelper.obtenerCarrito()
            recalcularTotales()
            _isLoading.value = false
        }
    }



    private fun recalcularTotales() {
        val items = _carritoItems.value
        val puntos = _puntosDisponibles.value
        val usar = _usarPuntos.value

        val subtotal = items.sumOf { it.precio * it.cantidad }


        val bloquesCanje = puntos / 40
        val porcentajeDescuento = minOf(bloquesCanje * 5, 100) // Máximo 100%

        var descuentoDinero = 0.0
        var puntosAGastar = 0

        if (usar && porcentajeDescuento > 0) {
            descuentoDinero = subtotal * (porcentajeDescuento / 100.0)

            puntosAGastar = (porcentajeDescuento / 5) * 40
        }

        val totalFinal = subtotal - descuentoDinero

        _resumenCompra.value = ResumenCompra(
            subtotal = subtotal,
            descuentoDinero = descuentoDinero,
            porcentajeDescuento = porcentajeDescuento,
            puntosAGastar = puntosAGastar,
            totalFinal = totalFinal
        )
    }



    fun toggleUsarPuntos(activo: Boolean) {
        _usarPuntos.value = activo
        recalcularTotales()
    }

    fun actualizarCantidad(idProducto: Int, nuevaCantidad: Int) {
        viewModelScope.launch {
            dbHelper.actualizarCantidad(idProducto, nuevaCantidad)
            cargarCarrito() // Recarga y recalcula
        }
    }

    fun eliminarItem(idProducto: Int) {
        viewModelScope.launch {
            dbHelper.eliminarItem(idProducto)
            cargarCarrito()
        }
    }

    fun vaciarCarrito() {
        viewModelScope.launch {
            dbHelper.vaciarCarrito()
            cargarCarrito()
            _usarPuntos.value = false // Resetear switch
        }
    }

    fun procesarCanjeYCompra(idUsuario: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val resumen = _resumenCompra.value

            // 1. Si usa puntos, consumirlos en el servidor
            if (_usarPuntos.value && resumen.puntosAGastar > 0) {
                try {
                    val datosCanje = mapOf(
                        "idUsuario" to idUsuario,
                        "puntos" to resumen.puntosAGastar,
                        "descuento" to resumen.descuentoDinero
                    )
                    val response = RetrofitClient.apiService.canjearPuntos(datosCanje)
                    if (!response.isSuccessful) {
                        _mensajeError.value = "Error al canjear puntos"
                        return@launch
                    }
                    // Restar puntos localmente para reflejarlo inmediato
                    _puntosDisponibles.value -= resumen.puntosAGastar
                } catch (e: Exception) {
                    _mensajeError.value = "Fallo de conexión al canjear"
                    return@launch
                }
            }


            dbHelper.vaciarCarrito()
            _carritoItems.value = emptyList()
            _usarPuntos.value = false
            recalcularTotales()

            onSuccess()
        }
    }

    fun limpiarError() {
        _mensajeError.value = null
    }
}


data class ResumenCompra(
    val subtotal: Double = 0.0,
    val descuentoDinero: Double = 0.0,
    val porcentajeDescuento: Int = 0,
    val puntosAGastar: Int = 0,
    val totalFinal: Double = 0.0
)
