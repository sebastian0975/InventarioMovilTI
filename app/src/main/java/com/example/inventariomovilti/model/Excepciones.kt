package com.example.inventariomovilti.model

// Clase base de los errores propios de la app
open class InventarioException(mensaje: String) : Exception(mensaje)

class StockInsuficienteException(val disponible: Int) :
    InventarioException("Stock insuficiente. Disponible: $disponible")

class DatosInvalidosException(mensaje: String) : InventarioException(mensaje)
