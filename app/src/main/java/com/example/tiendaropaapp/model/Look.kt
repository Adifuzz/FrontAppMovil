package com.example.tiendaropaapp.model

data class Look(
    val idLook: Int = 0,
    val idUsuario: Int,
    val nombreUsuario: String? = "Anónimo",
    val descripcion: String,
    val imagenUrl: String,
    val totalVotos: Int = 0,
    val idProducto: Int? = null,
    val nombreProducto: String? = null,
    val yaVotado: Boolean = false
)