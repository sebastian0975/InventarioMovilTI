package com.example.inventariomovilti.model

data class Producto(
    val nombre: String,
    val stock: Int,
    val minimo: Int,
    val foto: String = "",
    val id: Long? = null
)