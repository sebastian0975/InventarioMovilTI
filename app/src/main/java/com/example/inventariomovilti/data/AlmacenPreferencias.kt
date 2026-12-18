package com.example.inventariomovilti.data

import android.content.Context
import com.example.inventariomovilti.model.Movimiento
import com.example.inventariomovilti.model.Producto
import org.json.JSONArray
import org.json.JSONObject

// Guarda los datos en SharedPreferences como texto JSON
class AlmacenPreferencias(context: Context) : AlmacenLocal {

    private val preferencias = context.getSharedPreferences(
        "inventario", Context.MODE_PRIVATE
    )

    override fun guardarProductos(productos: List<Producto>) {
        val lista = JSONArray()

        productos.forEach {
            val objeto = JSONObject()
            objeto.put("id", it.id ?: -1L)
            objeto.put("nombre", it.nombre)
            objeto.put("stock", it.stock)
            objeto.put("minimo", it.minimo)
            objeto.put("foto", it.foto)
            lista.put(objeto)
        }

        preferencias.edit().putString("productos", lista.toString()).apply()
    }

    override fun cargarProductos(): List<Producto> {
        val datos = preferencias.getString("productos", null) ?: return emptyList()

        return try {
            val lista = JSONArray(datos)
            val productos = mutableListOf<Producto>()

            for (i in 0 until lista.length()) {
                val objeto = lista.getJSONObject(i)
                val id = objeto.optLong("id", -1L)

                productos.add(
                    Producto(
                        nombre = objeto.getString("nombre"),
                        stock = objeto.getInt("stock"),
                        minimo = objeto.getInt("minimo"),
                        foto = objeto.optString("foto", ""),
                        id = if (id == -1L) null else id
                    )
                )
            }

            productos
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun guardarMovimientos(movimientos: List<Movimiento>) {
        val lista = JSONArray()

        movimientos.forEach {
            val objeto = JSONObject()
            objeto.put("id", it.id ?: -1L)
            objeto.put("productoId", it.productoId)
            objeto.put("producto", it.producto)
            objeto.put("tipo", it.tipo)
            objeto.put("cantidad", it.cantidad)
            objeto.put("observacion", it.observacion)
            lista.put(objeto)
        }

        preferencias.edit().putString("movimientos", lista.toString()).apply()
    }

    override fun cargarMovimientos(): List<Movimiento> {
        val datos = preferencias.getString("movimientos", null) ?: return emptyList()

        return try {
            val lista = JSONArray(datos)
            val movimientos = mutableListOf<Movimiento>()

            for (i in 0 until lista.length()) {
                val objeto = lista.getJSONObject(i)
                val id = objeto.optLong("id", -1L)

                movimientos.add(
                    Movimiento.crear(
                        tipo = objeto.getString("tipo"),
                        productoId = objeto.getLong("productoId"),
                        producto = objeto.getString("producto"),
                        cantidad = objeto.getInt("cantidad"),
                        observacion = objeto.getString("observacion"),
                        id = if (id == -1L) null else id
                    )
                )
            }

            movimientos
        } catch (e: Exception) {
            emptyList()
        }
    }
}
