package com.example.inventariomovilti.model

data class Movimiento(
    val producto: String,
    val tipo: String,
    val cantidad: Int,
    val observacion: String
)