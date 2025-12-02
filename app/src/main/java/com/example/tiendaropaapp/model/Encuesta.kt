package com.example.tiendaropaapp.model

data class Encuesta(
    val idEncuesta: Int,
    val titulo: String,
    val descripcion: String?,
    val fechaCreacion: String,
    val activa: Boolean
)