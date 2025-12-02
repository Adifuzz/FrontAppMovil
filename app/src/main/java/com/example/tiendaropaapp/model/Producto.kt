package com.example.tiendaropaapp.model

data class Producto(
    val idProducto: Int? = null,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    val stock: Int,
    val talla: String? = null,
    val color: String? = null,
    val imagenUrl: String? = null,
    val categoria: Categoria? = null
)