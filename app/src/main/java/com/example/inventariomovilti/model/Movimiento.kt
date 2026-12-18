package com.example.inventariomovilti.model

// Clase abstracta: Entrada y Salida heredan de ella
// y cada una calcula el stock a su manera (polimorfismo)
abstract class Movimiento(
    val productoId: Long,
    val producto: String,
    val cantidad: Int,
    val observacion: String,
    val id: Long? = null
) {

    init {
        if (cantidad <= 0) {
            throw DatosInvalidosException("La cantidad debe ser mayor a 0")
        }
    }

    abstract val tipo: String

    // Stock que queda despues de hacer el movimiento
    abstract fun aplicar(stock: Int): Int

    // Stock que queda si se deshace el movimiento
    abstract fun revertir(stock: Int): Int

    abstract fun copiar(
        cantidad: Int = this.cantidad,
        observacion: String = this.observacion,
        id: Long? = this.id
    ): Movimiento

    companion object {
        fun crear(
            tipo: String,
            productoId: Long,
            producto: String,
            cantidad: Int,
            observacion: String,
            id: Long? = null
        ): Movimiento {
            return when (tipo) {
                "Entrada" -> Entrada(productoId, producto, cantidad, observacion, id)
                "Salida" -> Salida(productoId, producto, cantidad, observacion, id)
                else -> throw DatosInvalidosException("Tipo de movimiento no valido")
            }
        }
    }
}

class Entrada(
    productoId: Long,
    producto: String,
    cantidad: Int,
    observacion: String,
    id: Long? = null
) : Movimiento(productoId, producto, cantidad, observacion, id) {

    override val tipo = "Entrada"

    override fun aplicar(stock: Int): Int {
        return stock + cantidad
    }

    override fun revertir(stock: Int): Int {
        if (cantidad > stock) {
            throw StockInsuficienteException(stock)
        }
        return stock - cantidad
    }

    override fun copiar(cantidad: Int, observacion: String, id: Long?): Movimiento {
        return Entrada(productoId, producto, cantidad, observacion, id)
    }
}

class Salida(
    productoId: Long,
    producto: String,
    cantidad: Int,
    observacion: String,
    id: Long? = null
) : Movimiento(productoId, producto, cantidad, observacion, id) {

    override val tipo = "Salida"

    override fun aplicar(stock: Int): Int {
        if (cantidad > stock) {
            throw StockInsuficienteException(stock)
        }
        return stock - cantidad
    }

    override fun revertir(stock: Int): Int {
        return stock + cantidad
    }

    override fun copiar(cantidad: Int, observacion: String, id: Long?): Movimiento {
        return Salida(productoId, producto, cantidad, observacion, id)
    }
}
