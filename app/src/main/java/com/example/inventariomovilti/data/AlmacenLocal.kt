package com.example.inventariomovilti.data

import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto

// Almacenamiento local del telefono (copia de los datos para verlos sin conexion)
interface AlmacenLocal {
    fun guardarProductos(productos: List<Producto>)
    fun cargarProductos(): List<Producto>
    fun guardarMovimientos(movimientos: List<Movimiento>)
    fun cargarMovimientos(): List<Movimiento>
}
