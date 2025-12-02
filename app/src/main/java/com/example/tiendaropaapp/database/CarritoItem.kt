package com.example.tiendaropaapp.database

data class CarritoItem(
    val id: Int = 0,
    val idProducto: Int,
    val nombreProducto: String,
    val precio: Double,
    val cantidad: Int,
    val talla: String?,
    val color: String?,
    val imagenUrl: String?
)