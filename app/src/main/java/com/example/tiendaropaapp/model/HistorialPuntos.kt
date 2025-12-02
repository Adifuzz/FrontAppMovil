package com.example.tiendaropaapp.model

data class HistorialPuntos(
    val idHistorial: Int,
    val idUsuario: Int,
    val puntos: Int,
    val accion: String,
    val fecha: String
)