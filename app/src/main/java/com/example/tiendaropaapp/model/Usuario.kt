package com.example.tiendaropaapp.model

data class Usuario(
    val idUsuario: Int? = null,
    val nombreCompleto: String,
    val email: String,
    val password: String,
    val telefono: String? = null,
    val direccion: String? = null,
    val fechaRegistro: String? = null,
    val activo: Boolean? = true
)