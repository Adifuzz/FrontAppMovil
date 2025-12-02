package com.example.tiendaropaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tiendaropaapp.api.RetrofitClient
import com.example.tiendaropaapp.model.Producto
import com.example.tiendaropaapp.model.Categoria
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProductoViewModel : ViewModel() {

    private val _productosState = MutableStateFlow<ProductosState>(ProductosState.Loading)
    val productosState: StateFlow<ProductosState> = _productosState

    private val _categoriasState = MutableStateFlow<CategoriasState>(CategoriasState.Loading)
    val categoriasState: StateFlow<CategoriasState> = _categoriasState

    init {
        cargarProductos()
        cargarCategorias()
    }

    fun cargarProductos() {
        viewModelScope.launch {
            _productosState.value = ProductosState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerProductos()
                if (response.isSuccessful && response.body() != null) {
                    val productos = response.body()!!
                    if (productos.isEmpty()) {
                        _productosState.value = ProductosState.Empty
                    } else {
                        _productosState.value = ProductosState.Success(productos)
                    }
                } else {
                    _productosState.value = ProductosState.Error("Error al cargar productos")
                }
            } catch (e: Exception) {
                _productosState.value = ProductosState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun cargarCategorias() {
        viewModelScope.launch {
            _categoriasState.value = CategoriasState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerCategorias()
                if (response.isSuccessful && response.body() != null) {
                    _categoriasState.value = CategoriasState.Success(response.body()!!)
                } else {
                    _categoriasState.value = CategoriasState.Error("Error al cargar categorías")
                }
            } catch (e: Exception) {
                _categoriasState.value = CategoriasState.Error("Error de conexión: ${e.message}")
            }
        }
    }

    fun cargarProductosPorCategoria(idCategoria: Int) {
        viewModelScope.launch {
            _productosState.value = ProductosState.Loading
            try {
                val response = RetrofitClient.apiService.obtenerProductosPorCategoria(idCategoria)
                if (response.isSuccessful && response.body() != null) {
                    val productos = response.body()!!
                    if (productos.isEmpty()) {
                        _productosState.value = ProductosState.Empty
                    } else {
                        _productosState.value = ProductosState.Success(productos)
                    }
                } else {
                    _productosState.value = ProductosState.Error("Error al cargar productos")
                }
            } catch (e: Exception) {
                _productosState.value = ProductosState.Error("Error de conexión: ${e.message}")
            }
        }
    }
}

sealed class ProductosState {
    object Loading : ProductosState()
    object Empty : ProductosState()
    data class Success(val productos: List<Producto>) : ProductosState()
    data class Error(val message: String) : ProductosState()
}

sealed class CategoriasState {
    object Loading : CategoriasState()
    data class Success(val categorias: List<Categoria>) : CategoriasState()
    data class Error(val message: String) : CategoriasState()
}