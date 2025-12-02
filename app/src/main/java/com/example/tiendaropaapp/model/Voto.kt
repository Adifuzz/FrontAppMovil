package com.example.tiendaropaapp.model

data class Voto(
    val idVoto: Int,
    val idEncuesta: Int,
    val idOpcion: Int,
    val idUsuario: Int,
    val fechaVoto: String
)